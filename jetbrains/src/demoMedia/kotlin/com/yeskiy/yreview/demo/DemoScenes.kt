package com.yeskiy.yreview.demo

import com.intellij.driver.client.Driver
import com.intellij.driver.client.Remote
import com.intellij.driver.client.service
import com.intellij.driver.model.OnDispatcher
import com.intellij.driver.sdk.invokeAction
import com.intellij.driver.sdk.openFile
import com.intellij.driver.sdk.ui.components.UiComponent.Companion.waitFound
import com.intellij.driver.sdk.ui.components.common.IdeaFrameUI
import com.intellij.driver.sdk.ui.components.common.codeEditorForFile
import com.intellij.driver.sdk.ui.components.common.gutter
import com.intellij.driver.sdk.ui.components.common.ideFrame
import com.intellij.driver.sdk.ui.components.common.jcef
import com.intellij.driver.sdk.ui.components.elements.button
import com.intellij.driver.sdk.ui.components.elements.contentTabLabel
import com.intellij.driver.sdk.ui.components.elements.popupMenu
import com.intellij.driver.sdk.ui.components.elements.tree
import com.intellij.driver.sdk.ui.ui
import com.intellij.driver.sdk.waitForIndicators
import com.intellij.ide.starter.driver.engine.runIdeWithDriver
import com.intellij.ide.starter.ide.IDETestContext
import com.intellij.ide.starter.models.IdeInfo
import com.intellij.ide.starter.models.TestCase
import com.intellij.ide.starter.plugins.PluginConfigurator
import com.intellij.ide.starter.project.ReusableLocalProjectInfo
import com.intellij.ide.starter.runner.Starter
import com.intellij.tools.ide.starter.product.idea.ultimate.IdeaUltimate
import org.junit.jupiter.api.Test
import java.awt.Point
import java.awt.event.KeyEvent
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

// --- Names in the plugin and the demo project ---

private const val ORDERS = "src/orders.ts"
private const val RELEASE = "docs/release-process.md"
private const val TOOL_WINDOW = "Yreview"

// The driver cannot read the row renderer of the task tree. Row 0 is src/orders.ts, row 1 the first comment.
private const val FIRST_COMMENT_ROW = 1
private const val FIRST = "An empty list gives NaN here, because the average divides by zero. Return 0 when there is no order."
private const val REPLY = "Agreed. Also add a test for an empty list, so that this cannot come back."
private const val PREVIEW_NOTE = "Name the owner of the load test, so that a release never waits on it."

// --- Remote IDE classes ---

@Remote("com.intellij.codeInsight.hints.InlayHintsSettings")
interface HintSettings {
    fun setEnabledGlobally(enabled: Boolean)
}

@Remote("com.intellij.codeInsight.codeVision.settings.CodeVisionSettings")
interface VisionSettings {
    fun setCodeVisionEnabled(enabled: Boolean)
}

@Remote("com.intellij.openapi.options.advanced.AdvancedSettings")
interface AdvancedSettingsRef {
    fun setBoolean(id: String, value: Boolean)
}

@Remote("com.intellij.openapi.actionSystem.AnAction")
interface ActionRef

@Remote("com.intellij.openapi.actionSystem.ActionManager")
interface Actions {
    fun getInstance(): Actions

    fun getAction(id: String): ActionRef?
}

@Remote("com.intellij.openapi.actionSystem.DefaultActionGroup")
interface GroupRef {
    fun remove(action: ActionRef, manager: Actions)
}

@Remote("com.intellij.openapi.editor.Editor")
interface EditorRef {
    fun getScrollingModel(): ScrollRef

    fun visualLineToY(line: Int): Int
}

@Remote("com.intellij.openapi.editor.ScrollingModel")
interface ScrollRef {
    fun scrollVertically(y: Int)
}

/** Starts one IDE with the plugin and records the five demo scenes in order. */
class DemoScenes {
    private val context: IDETestContext =
        Starter.newContext(
            "yreview-demo",
            TestCase(IdeInfo.IdeaUltimate, ReusableLocalProjectInfo(DemoRepo.write(Path(System.getProperty("demo.repo")))))
                .useRelease(System.getProperty("ide.version")),
        )
            .apply { PluginConfigurator(this).installPluginFromPath(Path(System.getProperty("path.to.build.plugin"))) }
            .prepareProjectCleanImport()
            .applyVMOptionsPatch {
                addSystemProperty("ide.show.tips.on.startup.default.value", false)
                addSystemProperty("jb.consents.confirmation.enabled", false)
                addSystemProperty("jb.privacy.policy.text", "<!--999.999-->")
                addSystemProperty("shared.indexes.download.auto.consent", true)
                addSystemProperty("ide.browser.jcef.sandbox.enable", false)
            }
            .addProjectToTrustedLocations()
            .apply {
                // The trial marker stops the free trial that a new config folder starts.
                val options = paths.configDir.resolve("options").createDirectories()
                paths.configDir.resolve(".ce_migration_attempted").writeText("")
                options.resolve("laf.xml").writeText(
                    "<application>\n  <component name=\"LafManager\" autodetect=\"false\">\n" +
                        "    <laf themeId=\"Islands Dark\" />\n  </component>\n</application>\n",
                )
            }

    // The IDE opens a copy of the demo repository, so the git identity changes there.
    private val project: Path get() = context.resolvedProjectHome

    @Test
    fun record() {
        context.runIdeWithDriver().useDriverAndCloseIde {
            waitForIndicators(5.minutes)
            tidy()
            val failed = listOf(
                "comment" to { commentScene() },
                "thread" to { threadScene() },
                "tool-window" to { toolWindowScene() },
                "send" to { sendScene() },
                "preview" to { previewScene() },
            ).mapNotNull { (name, scene) -> attempt(name, scene) }
            check(failed.isEmpty()) { "These scenes failed: ${failed.joinToString()}" }
        }
    }

    /** Runs one scene. A failure keeps a still of the screen and lets the next scene run. */
    private fun Driver.attempt(name: String, scene: () -> Unit): String? =
        runCatching(scene).exceptionOrNull()?.let { error ->
            System.err.println("Scene $name failed: $error")
            error.printStackTrace()
            Recorder.still("fail-$name")
            hotKey(KeyEvent.VK_ESCAPE)
            name
        }

    /** Hides what a user of a licensed IDE does not see, and opens the first file alone. */
    private fun Driver.tidy() {
        withContext(OnDispatcher.EDT) {
            listOf(
                { service<HintSettings>().setEnabledGlobally(false) },
                { service<VisionSettings>().setCodeVisionEnabled(false) },
                { utility(AdvancedSettingsRef::class).setBoolean("floating.codeToolbar.hide", true) },
            ).forEach { call -> runCatching(call).onFailure { System.err.println("A view setting stays: $it") } }
            // A static call answers a real reference, and only such a reference can travel as an argument.
            runCatching {
                val actions = utility(Actions::class).getInstance()
                actions.getAction("TrialStateWidget")?.let { widget ->
                    actions.getAction("MainToolbarRight")?.let { cast(it, GroupRef::class).remove(widget, actions) }
                }
            }.onFailure { System.err.println("The trial widget stays: $it") }
        }
        invokeAction("CloseAllEditors", now = false)
        invokeAction("HideAllWindows", now = false)
        openFile(ORDERS)
        pause(2000)
    }

    // --- Scenes ---

    private fun Driver.commentScene() {
        DemoRepo.author(project, "Alex Morgan", "alex.morgan@example.com")
        showFromLine(25)
        Recorder.clip("comment") {
            selectAverage()
            pause(700)
            hotKey(KeyEvent.VK_CONTROL, KeyEvent.VK_SHIFT, KeyEvent.VK_G)
            ui.button("Save").waitFound(20.seconds)
            pause(500)
            type(FIRST)
            pause(800)
            Recorder.still("comment-box")
            ui.button("Save").click()
            commentIcon("divides by zero")
            pause(1500)
        }
    }

    private fun Driver.threadScene() {
        DemoRepo.author(project, "Sam Lee", "sam.lee@example.com")
        Recorder.clip("thread") {
            selectAverage()
            pause(500)
            hotKey(KeyEvent.VK_CONTROL, KeyEvent.VK_SHIFT, KeyEvent.VK_G)
            ui.button("Save").waitFound(20.seconds)
            type(REPLY)
            pause(600)
            ui.button("Save").click()
            ordersEditor().removeSelection()
            pause(400)
            commentIcon("cannot come back").click()
            ui.button("Close").waitFound(20.seconds)
            pause(800)
            showFromLine(31)
            pause(1000)
            Recorder.still("thread")
            pause(1000)
        }
        ui.button("Close").click()
        pause(500)
    }

    private fun Driver.toolWindowScene() {
        Recorder.clip("tool-window") {
            ui.ideFrame { leftToolWindowToolbar.stripeButton(TOOL_WINDOW).click() }
            ui.contentTabLabel("Project").waitFound(30.seconds)
            pause(1500)
            ui.contentTabLabel("Current File").click()
            pause(1500)
            ui.contentTabLabel("Project").click()
            pause(800)
            taskTree().expandAll()
            pause(1000)
            taskTree().clickRow(FIRST_COMMENT_ROW)
            pause(2000)
            Recorder.still("tool-window")
        }
    }

    private fun Driver.sendScene() {
        Recorder.clip("send") {
            val tree = taskTree()
            tree.clickRow(FIRST_COMMENT_ROW)
            ui.keyboard { hotKey(KeyEvent.VK_CONTROL, KeyEvent.VK_A) }
            pause(800)
            tree.rightClickRow(FIRST_COMMENT_ROW)
            ui.popupMenu().waitFound(10.seconds)
            pause(1200)
            ui.popupMenu().selectContains("Copy Selected")
            pause(1000)
            tree.rightClickRow(FIRST_COMMENT_ROW)
            ui.popupMenu().waitFound(10.seconds)
            pause(1200)
            ui.popupMenu().selectContains("Send Selected")
            // Copy and Send each show a balloon, so a wait for one balloon finds two and retries.
            pause(3000)
            Recorder.still("send")
        }
        hotKey(KeyEvent.VK_ESCAPE)
        invokeAction("ClearAllNotifications", now = false)
        invokeAction("HideAllWindows", now = false)
        pause(800)
    }

    private fun Driver.previewScene() {
        openFile(RELEASE)
        val preview = ui.ideFrame().jcef()
        preview.waitFound(60.seconds)
        pause(3000)
        Recorder.clip("preview") {
            val items = preview.findElements("//li")
            val first = items.first().getBounds()
            val last = items.last().getBounds()
            preview.click(Point(first.x.toInt() + 4, (first.y + first.height / 2).toInt()))
            pause(400)
            preview.mousePressMoveRelease(
                Point(first.x.toInt() + 2, (first.y + first.height / 2).toInt()),
                Point((last.x + last.width).toInt() - 2, (last.y + last.height / 2).toInt()),
            )
            pause(900)
            hotKey(KeyEvent.VK_CONTROL, KeyEvent.VK_SHIFT, KeyEvent.VK_G)
            ui.button("Save").waitFound(20.seconds)
            pause(400)
            type(PREVIEW_NOTE)
            pause(800)
            Recorder.still("preview")
            ui.button("Save").click()
            pause(2000)
        }
    }

    // --- Helpers ---

    private fun Driver.ordersEditor() = ui.codeEditorForFile("orders.ts")

    /** Scrolls the editor so that [line] is the first line, and the box under the selection stays in view. */
    private fun Driver.showFromLine(line: Int) {
        val editor = cast(ordersEditor().editor, EditorRef::class)
        withContext(OnDispatcher.EDT) { editor.getScrollingModel().scrollVertically(editor.visualLineToY(line - 1)) }
        pause(500)
    }

    private fun Driver.selectAverage() {
        val editor = ordersEditor()
        val text = editor.text
        val start = text.indexOf("    average: total / orders.length,")
        editor.setFocus()
        editor.setSelection(start + 4, text.indexOf('\n', start))
    }

    private fun Driver.commentIcon(word: String) =
        ui.gutter().icon(30.seconds, "No comment icon names '$word'") {
            it.mark.getTooltipText()?.contains(word) == true
        }

    private fun Driver.taskTree() =
        ui.tree("//div[@class='ReviewTreePanel']//div[contains(@classhierarchy, 'com.intellij.ui.treeStructure.Tree ')]")

    private fun Driver.hotKey(vararg keys: Int) = ui.keyboard { hotKey(*keys) }

    private fun Driver.type(text: String) = ui.keyboard { typeText(text, 30) }

    private fun pause(ms: Long) = Thread.sleep(ms)
}
