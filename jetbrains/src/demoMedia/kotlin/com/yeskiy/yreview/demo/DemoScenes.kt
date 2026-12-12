package com.yeskiy.yreview.demo

import com.intellij.driver.client.Driver
import com.intellij.driver.sdk.invokeAction
import com.intellij.driver.sdk.openFile
import com.intellij.driver.sdk.ui.components.UiComponent.Companion.waitFound
import com.intellij.driver.sdk.ui.components.common.IdeaFrameUI
import com.intellij.driver.sdk.ui.components.common.codeEditorForFile
import com.intellij.driver.sdk.ui.components.common.gutter
import com.intellij.driver.sdk.ui.components.common.ideFrame
import com.intellij.driver.sdk.ui.components.common.jcef
import com.intellij.driver.sdk.ui.components.elements.actionButton
import com.intellij.driver.sdk.ui.components.elements.balloon
import com.intellij.driver.sdk.ui.components.elements.button
import com.intellij.driver.sdk.ui.components.elements.contentTabLabel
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
private const val GUTTER_NAME = "Review comment"
private const val FIRST = "Guard against an empty list. The average divides by orders.length, so no orders give NaN."
private const val REPLY = "Agreed. Return a zero summary for an empty list, and add a test for it."
private const val PREVIEW_NOTE = "Name the owner of the load test, so that a release never waits on it."

/** Starts one IDE with the plugin and records the five demo scenes in order. */
class DemoScenes {
    private val repo: Path = DemoRepo.write(Path(System.getProperty("demo.repo")))

    private fun context(): IDETestContext =
        Starter.newContext(
            "yreview-demo",
            TestCase(IdeInfo.IdeaUltimate, ReusableLocalProjectInfo(repo)).useRelease(System.getProperty("ide.version")),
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

    @Test
    fun record() {
        context().runIdeWithDriver().useDriverAndCloseIde {
            waitForIndicators(5.minutes)
            openFile(ORDERS)
            pause(1500)
            Recorder.still("start-editor")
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

    // --- Scenes ---

    private fun Driver.commentScene() {
        DemoRepo.author(repo, "Alex Morgan", "alex.morgan@example.com")
        Recorder.clip("comment") {
            selectSummary()
            pause(700)
            hotKey(KeyEvent.VK_CONTROL, KeyEvent.VK_SHIFT, KeyEvent.VK_G)
            ui.button("Save").waitFound(20.seconds)
            pause(500)
            type(FIRST)
            pause(800)
            Recorder.still("comment-box")
            ui.button("Save").click()
            commentIcon("empty list")
            pause(1200)
        }
    }

    private fun Driver.threadScene() {
        DemoRepo.author(repo, "Sam Lee", "sam.lee@example.com")
        Recorder.clip("thread") {
            selectSummary()
            pause(500)
            hotKey(KeyEvent.VK_CONTROL, KeyEvent.VK_SHIFT, KeyEvent.VK_G)
            ui.button("Save").waitFound(20.seconds)
            type(REPLY)
            pause(600)
            ui.button("Save").click()
            pause(1000)
            ui.codeEditorForFile("orders.ts").click(Point(400, 40))
            commentIcon("zero summary").click()
            ui.button("Resolve").waitFound(20.seconds)
            pause(1500)
            Recorder.still("thread")
            pause(800)
        }
        ui.button("Close").click()
    }

    private fun Driver.toolWindowScene() {
        Recorder.clip("tool-window") {
            ui.ideFrame { stripe(TOOL_WINDOW) }
            ui.contentTabLabel("Project").waitFound(30.seconds)
            pause(1500)
            ui.contentTabLabel("Current File").click()
            pause(1500)
            ui.contentTabLabel("Project").click()
            pause(1200)
            taskTree().clickRow { it.contains("Guard against") }
            pause(2000)
            Recorder.still("tool-window")
        }
    }

    private fun Driver.sendScene() {
        Recorder.clip("send") {
            toolbarButton("Check All").click()
            pause(1000)
            toolbarButton("Copy").let { copy ->
                copy.moveMouse()
                pause(1500)
                copy.click()
            }
            pause(1000)
            toolbarButton("Send").let { send ->
                send.moveMouse()
                pause(1200)
                send.click()
            }
            ui.balloon().waitFound(30.seconds)
            pause(2500)
            Recorder.still("send")
        }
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

    private fun Driver.selectSummary() {
        val editor = ui.codeEditorForFile("orders.ts")
        val text = editor.text
        val start = text.indexOf("export function summarizeOrders")
        editor.click(Point(400, 40))
        editor.setSelection(start, text.indexOf("\n}\n", start) + 2)
    }

    private fun Driver.commentIcon(word: String) =
        ui.gutter().icon(30.seconds, "No comment icon names '$word'") {
            it.mark.getTooltipText()?.contains(word) == true
        }

    private fun Driver.taskTree() =
        ui.tree("//div[@class='ReviewTreePanel']//div[contains(@classhierarchy, 'com.intellij.ui.treeStructure.Tree ')]")

    private fun Driver.toolbarButton(word: String) =
        ui.actionButton { and(byClass("ActionButton"), contains(byAccessibleName(word))) }.waitFound(20.seconds)

    private fun IdeaFrameUI.stripe(name: String) = leftToolWindowToolbar.stripeButton(name).click()

    private fun Driver.hotKey(vararg keys: Int) = ui.keyboard { hotKey(*keys) }

    private fun Driver.type(text: String) = ui.keyboard { typeText(text, 30) }

    private fun pause(ms: Long) = Thread.sleep(ms)
}
