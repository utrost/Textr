package de.utrost.textr.webviewprobe

import android.content.Intent
import android.app.UiAutomation
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import android.webkit.WebView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Configurator
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Every sample is an independent transition; any missing node fails the complete probe. */
@RunWith(AndroidJUnit4::class)
class BridgeProbeTest {
    @Test fun sourceTableAndRecreationExposeCurrentDocument() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val arguments = InstrumentationRegistry.getArguments()
        val talkBack = arguments.getString("talkback") == "true"
        val flags = if (talkBack) UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES else 0
        Configurator.getInstance().uiAutomationFlags = flags
        val device = UiDevice.getInstance(instrumentation)
        val automation = instrumentation.getUiAutomation(flags)
        val manager = context.getSystemService(android.view.accessibility.AccessibilityManager::class.java)
        fun serviceReady() = manager.isEnabled && (!talkBack || manager.isTouchExplorationEnabled &&
            manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_SPOKEN)
                .any { it.resolveInfo.serviceInfo.packageName == "com.google.android.marvin.talkback" })
        val enabledDeadline = System.nanoTime() + 10_000_000_000L
        while (!serviceReady() && System.nanoTime() < enabledDeadline) Thread.sleep(50)
        assertTrue("Accessibility and any requested TalkBack service must be active", serviceReady())
        instrumentation.waitForIdleSync()
        val iterations = arguments.getString("iterations")?.toInt() ?: 30
        require(iterations in 1..100)
        val failures = mutableListOf<String>()
        var observations = 0
        android.util.Log.i("WebViewProbe", "provider=${WebView.getCurrentWebViewPackage()?.versionName}; api=${Build.VERSION.SDK_INT}; iterations=$iterations; talkback=$talkBack")
        for (sample in 0 until iterations) {
            val intent = Intent(context, ProbeActivity::class.java).putExtra("sample", sample).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ActivityScenario.launch<ProbeActivity>(intent).use { scenario ->
                fun check(phase: String) {
                    val readyDeadline = System.nanoTime() + 30_000_000_000L
                    var expected = ""
                    while (System.nanoTime() < readyDeadline) {
                        var ready = false
                        scenario.onActivity { expected = it.marker; ready = it.reader.tag == true; assertFalse(it.reader.settings.javaScriptEnabled) }
                        if (ready) break
                        Thread.sleep(50)
                    }
                    var ready = false
                    scenario.onActivity { ready = it.reader.tag == true }
                    assertTrue("Page ready: $sample/$phase", ready)
                    var visited = 0
                    fun exposed(node: AccessibilityNodeInfo?): Boolean {
                        if (node == null) return false
                        try {
                            if (++visited > 2000 || !node.refresh()) return false
                            if (node.isVisibleToUser && node.text?.toString() == expected) return true
                            for (index in 0 until node.childCount) if (exposed(node.getChild(index))) return true
                            return false
                        } finally { @Suppress("DEPRECATION") node.recycle() }
                    }
                    var found = false
                    val deadline = System.nanoTime() + 5_000_000_000L
                    while (!found && System.nanoTime() < deadline) {
                        if (Build.VERSION.SDK_INT >= 33) automation.clearCache()
                        visited = 0; found = exposed(automation.rootInActiveWindow)
                        if (!found) Thread.sleep(100)
                    }
                    observations++
                    android.util.Log.i("WebViewProbe", "$sample/$phase expected=$expected exposed=$found")
                    if (!found) {
                        failures.add("$sample/$phase:$expected")
                        if (failures.size <= 5) {
                            val prefix = "probe-$sample-$phase"
                            device.dumpWindowHierarchy(java.io.File(context.cacheDir, "$prefix.xml"))
                            device.takeScreenshot(java.io.File(context.cacheDir, "$prefix.png"))
                        }
                    }
                }
                check("source")
                scenario.onActivity { it.showTable(true) }; check("table")
                scenario.recreate(); check("recreated-table")
                scenario.onActivity { it.showTable(false) }; check("returned-source")
            }
        }
        android.util.Log.i("WebViewProbe", "observations=$observations missing=${failures.size}")
        assertTrue("Accessibility and any requested TalkBack service must stay active", serviceReady())
        assertTrue("Missing nodes in $observations independent observations: $failures", failures.isEmpty())
    }
}
