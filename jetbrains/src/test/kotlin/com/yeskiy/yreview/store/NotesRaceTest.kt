package com.yeskiy.yreview.store

import com.yeskiy.yreview.TempRepo
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Runs [between] one time, right after the first `git notes show` of the wrapped runner. */
private class WriterBetween(private val real: GitRunner, private val between: () -> Unit) : GitRunner {

    private val done = AtomicBoolean(false)

    override fun run(vararg args: String): GitResult {
        val result = real.run(*args)
        if (args.firstOrNull() == "notes" && args.contains("show") && done.compareAndSet(false, true)) between()
        return result
    }
}

/** Two writers of one note ref. No writer may drop a record that another writer added. */
class NotesRaceTest {

    private fun book(git: GitRunner) = CommentBook(NotesGateway(git), author = "reviewer@example.com")

    private fun range(line: Int) = Range(startLine = line, endLine = line)

    @Test
    fun `a delete keeps a comment that another writer added after the read`() {
        TempRepo().use { repo ->
            val head = repo.commit("a.kt", "one")
            val gone = book(repo.git).add(NoteRefs.LOCAL, head, "a.kt", range(1), "delete this one")
            val kept = book(repo.git).add(NoteRefs.LOCAL, head, "a.kt", range(2), "keep this one")
            lateinit var late: StoredComment
            val racing = WriterBetween(repo.git) {
                late = book(repo.git).add(NoteRefs.LOCAL, head, "a.kt", range(3), "the agent wrote this one")
            }
            book(racing).remove(listOf(gone))

            assertEquals(setOf(kept.id, late.id), book(repo.git).list(head).map { it.id }.toSet())
        }
    }

    @Test
    fun `a write that meets the ref lock of another program waits, and both writes land`() {
        TempRepo().use { repo ->
            val head = repo.commit("a.kt", "one")
            val ref = "${NoteRefs.LOCAL}-locked"
            val other = "$ref-other"
            NotesGateway(repo.git).append(ref, head, "{\"n\":\"first\"}")
            val loose = repo.dir.toPath().resolve(repo.git.run("rev-parse", "--git-path", ref).stdout.trim())
            val lock = Path.of("$loose.lock")
            check(repo.git.run("update-ref", other, ref).ok)
            val text = Files.createTempFile("y-review-other", ".json").apply { Files.writeString(this, "{\"n\":\"other\"}") }
            check(repo.git.run("notes", "--ref", other, "append", "-F", text.toString(), head).ok)
            Files.delete(text)
            val otherTip = repo.git.run("rev-parse", other).stdout.trim()
            check(repo.git.run("update-ref", "-d", other).ok)
            val pool = Executors.newSingleThreadExecutor()
            val held = AtomicBoolean(false)
            // The other program holds the lock as git does, then renames the lock file over the ref.
            val holder = object : GitRunner {
                override fun run(vararg args: String): GitResult {
                    if ("update-ref" in args && ref in args && "-d" !in args && held.compareAndSet(false, true)) {
                        Files.writeString(lock, "$otherTip\n")
                        pool.submit {
                            Thread.sleep(300)
                            Files.move(lock, loose, StandardCopyOption.REPLACE_EXISTING)
                        }
                    }
                    return repo.git.run(*args)
                }
            }
            try {
                NotesGateway(holder).append(ref, head, "{\"n\":\"mine\"}")
            } finally {
                pool.shutdown()
                pool.awaitTermination(10, TimeUnit.SECONDS)
            }

            assertEquals(
                setOf("{\"n\":\"first\"}", "{\"n\":\"mine\"}", "{\"n\":\"other\"}"),
                NotesGateway(repo.git).readLines(ref, head).toSet(),
            )
        }
    }

    @Test
    fun `writers on several threads lose no comment`() {
        TempRepo().use { repo ->
            val head = repo.commit("a.kt", "one")
            val doomed = (1..WRITERS).map { book(repo.git).add(NoteRefs.LOCAL, head, "a.kt", range(it), "delete $it") }
            val pool = Executors.newFixedThreadPool(WRITERS * 2)
            val start = CountDownLatch(1)
            val adds = (1..WRITERS).map { index ->
                pool.submit<StoredComment> {
                    start.await()
                    book(repo.git).add(NoteRefs.LOCAL, head, "a.kt", range(100 + index), "add $index")
                }
            }
            val deletes = doomed.map { record ->
                pool.submit<Int> {
                    start.await()
                    book(repo.git).remove(listOf(record))
                }
            }
            start.countDown()
            val added = adds.map { it.get(WAIT_SECONDS, TimeUnit.SECONDS).id }.toSet()
            deletes.forEach { it.get(WAIT_SECONDS, TimeUnit.SECONDS) }
            pool.shutdown()

            assertEquals(added, book(repo.git).list(head).map { it.id }.toSet())
            assertTrue(added.size == WRITERS)
        }
    }

    private companion object {
        const val WRITERS = 4
        const val WAIT_SECONDS = 120L
    }
}
