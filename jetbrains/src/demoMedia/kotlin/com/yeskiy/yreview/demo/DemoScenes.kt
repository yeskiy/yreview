package com.yeskiy.yreview.demo

import com.intellij.driver.sdk.openFile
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
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.time.Duration.Companion.minutes

class DemoScenes {
    private fun context(): IDETestContext =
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

    @Test
    fun record() {
        context().runIdeWithDriver().useDriverAndCloseIde {
            waitForIndicators(5.minutes)
            openFile("src/orders.ts")
            Thread.sleep(2000)
            Recorder.still("start-editor")
            openFile("docs/release-process.md")
            Thread.sleep(5000)
            Recorder.still("start-preview")
        }
    }
}
