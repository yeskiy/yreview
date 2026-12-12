package com.yeskiy.yreview.demo

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteRecursively
import kotlin.io.path.writeText

/** Writes the demo git repository with fixed authors and dates. It holds the same files as the VS Code demo. */
object DemoRepo {
    private val ORDERS = """
        |import { formatMoney } from './money'
        |
        |export interface OrderLine {
        |  readonly sku: string
        |  readonly quantity: number
        |  readonly unitPrice: number
        |}
        |
        |export interface Order {
        |  readonly id: string
        |  readonly customerId: string
        |  readonly lines: readonly OrderLine[]
        |  readonly placedAt: Date
        |}
        |
        |export interface OrderSummary {
        |  readonly count: number
        |  readonly total: number
        |  readonly average: number
        |  readonly largest?: Order
        |}
        |
        |const orderTotal = (order: Order): number =>
        |  order.lines.reduce((sum, line) => sum + line.quantity * line.unitPrice, 0)
        |
        |export function summarizeOrders(orders: readonly Order[]): OrderSummary {
        |  let total = 0
        |  let largest: Order | undefined
        |  for (const order of orders) {
        |    const value = orderTotal(order)
        |    total += value
        |    if (!largest || value > orderTotal(largest)) {
        |      largest = order
        |    }
        |  }
        |  return {
        |    count: orders.length,
        |    total,
        |    average: total / orders.length,
        |    largest,
        |  }
        |}
        |
        |export const describeSummary = (summary: OrderSummary): string =>
        |  `${'$'}{summary.count} orders, ${'$'}{formatMoney(summary.total)} in total`
        |""".trimMargin()

    private val MONEY = """
        |const euro = new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' })
        |
        |export const formatMoney = (cents: number): string => euro.format(cents / 100)
        |""".trimMargin()

    private val RETRY = """
        |export interface RetryOptions {
        |  readonly attempts: number
        |  readonly delayMs: number
        |}
        |
        |const sleep = (ms: number): Promise<void> =>
        |  new Promise((done) => setTimeout(done, ms))
        |
        |export async function withRetry<T>(
        |  call: () => Promise<T>,
        |  { attempts, delayMs }: RetryOptions,
        |): Promise<T> {
        |  // TODO: Stop on a 4xx response.
        |  const run = async (n: number): Promise<T> => {
        |    try {
        |      return await call()
        |    } catch (error) {
        |      if (n + 1 >= attempts) throw error
        |      // TODO: Cap the delay at 30 seconds.
        |      const delay = delayMs * 2 ** n
        |      await sleep(delay)
        |      return run(n + 1)
        |    }
        |  }
        |  return run(0)
        |}
        |""".trimMargin()

    private val RETRY_CHANGED = RETRY.replace(
        "      await sleep(delay)\n",
        "      const jitter = Math.random() * delayMs\n      await sleep(delay + jitter)\n",
    )

    private val RELEASE = """
        |# Release process
        |
        |The service ships from `main` every Tuesday. Each release goes through the same steps.
        |
        |## Before the release
        |
        |- Merge the open pull requests that have two approvals.
        |- Run the load test against the staging cluster.
        |- Add the changes that users see to `CHANGELOG.md`.
        |
        |## Tag and deploy
        |
        |Create the tag on the release commit:
        |
        |```bash
        |git tag -a v2.4.0 -m "Release 2.4.0"
        |git push origin v2.4.0
        |```
        |
        |The pipeline builds the image and deploys it to staging first. After 30 minutes without errors, it deploys to production.
        |
        |## Roll back
        |
        |Deploy the previous tag again. Do not revert commits on `main` during an incident.
        |""".trimMargin()

    private val README = "# orders-service\n\nOrder summaries and retry helpers for the checkout API.\n"

    private val PACKAGE = """
        |{
        |  "name": "orders-service",
        |  "version": "2.3.1",
        |  "private": true,
        |  "type": "module",
        |  "scripts": {
        |    "test": "vitest run"
        |  }
        |}
        |""".trimMargin()

    /** Sets the git identity of [repo], so the next review comment carries this author. */
    fun author(repo: Path, name: String, email: String) = listOf("user.name" to name, "user.email" to email).forEach { (key, value) ->
        ProcessBuilder("git", "config", key, value).directory(repo.toFile()).inheritIO().start().waitFor()
    }

    /** Deletes [root], writes the repository into it, and returns the repository folder. */
    @OptIn(kotlin.io.path.ExperimentalPathApi::class)
    fun write(root: Path): Path {
        root.deleteRecursively()
        val repo = root.resolve("orders-service").createDirectories()
        val identity = root.resolve("identity.gitconfig").apply {
            writeText("[user]\n\tname = Yreview Demo\n\temail = demo@example.com\n[init]\n\tdefaultBranch = main\n[commit]\n\tgpgsign = false\n")
        }
        val git = { date: String?, args: List<String> ->
            ProcessBuilder(listOf("git") + args).directory(repo.toFile()).inheritIO().apply {
                environment()["GIT_CONFIG_GLOBAL"] = identity.toString()
                environment()["GIT_CONFIG_NOSYSTEM"] = "1"
                date?.let { environment()["GIT_AUTHOR_DATE"] = it; environment()["GIT_COMMITTER_DATE"] = it }
            }.start().waitFor().also { check(it == 0) { "git ${args.joinToString(" ")} failed with $it" } }
        }
        val put = { file: String, text: String ->
            repo.resolve(file).apply { parent.createDirectories() }.writeText(text)
        }
        val commit = { message: String, files: Map<String, String>, date: String ->
            files.forEach { (file, text) -> put(file, text) }
            git(null, listOf("add", "."))
            git(date, listOf("commit", "-q", "-m", message))
        }
        git(null, listOf("init", "-q", "-b", "main"))
        commit(
            "feat: add the order summary",
            mapOf("README.md" to README, "package.json" to PACKAGE, "src/orders.ts" to ORDERS, "src/money.ts" to MONEY),
            "2026-11-02T10:15:00Z",
        )
        commit("feat: retry failed calls to the payment API", mapOf("src/retry.ts" to RETRY), "2026-11-05T14:40:00Z")
        commit("docs: describe the release process", mapOf("docs/release-process.md" to RELEASE), "2026-11-09T09:05:00Z")
        put("src/retry.ts", RETRY_CHANGED)
        // The IDE writes .idea into the project, and git must not offer to add it.
        repo.resolve(".git/info").createDirectories().resolve("exclude").writeText(".idea/\n")
        check(Files.exists(repo.resolve(".git")))
        return repo
    }
}
