package de.utrost.textr

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.view.KeyEvent
import android.view.View
import android.webkit.WebView
import android.widget.EditText
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReadingExtrasDeviceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val device get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private fun uri(name: String) = Uri.parse("content://de.utrost.textr.test.documents/$name")
    private fun intent(name: String) = Intent(Intent.ACTION_VIEW, uri(name), context, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
    private fun replace(name: String, text: String) = context.contentResolver.call(uri(name), "replace", uri(name).toString(), Bundle().apply { putString("text", text) })
    private fun provider(method: String, name: String) = context.contentResolver.call(uri(name), method, uri(name).toString(), null)

    @Before @After fun reset() {
        Bookmarks(context).clear()
        context.getSharedPreferences("open_documents", 0).edit().clear().commit()
        DocumentRepository(context).setSessionReferences(emptySet()); DocumentRepository(context).clear()
        context.getSharedPreferences("reading", 0).edit().clear().commit()
    }

    @Test fun csvOptionsPersistAndOriginalBytesAreShared() {
        val name = "options.csv"
        val source = "\uFEFFName;Value\r\nTextr;\"one;two\"\r\n<script>literal</script>;3"
        replace(name, source)
        ActivityScenario.launch<MainActivity>(intent(name)).use { scenario ->
            ready(scenario)
            scenario.onActivity { assertEquals("Plain text", it.findViewById<TextView>(R.id.display_mode).text.toString()) }
            menu("CSV table options…")
            click(By.res(context.packageName, "csv_delimiter")); click("Semicolon (;)")
            click(By.res(context.packageName, "csv_header")); click("Preview")
            assertTrue(device.wait(Until.gone(By.text("CSV table options…")), 5000)); ready(scenario)
            assertRenderedText(scenario, "one;two")
            assertRenderedText(scenario, "<script>literal</script>")
            scenario.onActivity {
                val prepared = ViewModelProvider(it)[ReaderSession::class.java].document!!
                assertTrue(prepared.preview!!.contains("<th scope=\"col\">Name</th>"))
                assertFalse(it.findViewById<WebView>(R.id.reader).settings.javaScriptEnabled)
            }
            val state = DocumentRepository(context).readingState(uri(name))
            assertEquals(CsvOptions(';', true), state.csv)
            assertEquals(DisplayMode.PREVIEW, state.mode)
            scenario.onActivity { it.viewModelStore.clear() }; scenario.recreate(); ready(scenario)
            scenario.onActivity { assertEquals("Preview", it.findViewById<TextView>(R.id.display_mode).text.toString()) }
            assertRenderedText(scenario, "one;two")
            val repo = DocumentRepository(context)
            val original = repo.read(uri(name), null, CancellationSignal())
            val shared = ShareFiles(context).prepare(uri(name), original, CancellationSignal())
            assertArrayEquals(source.toByteArray(), context.contentResolver.openInputStream(shared.clipData!!.getItemAt(0).uri)!!.use { it.readBytes() })
            click(By.res(context.packageName, "display_mode")); click("Plain text"); ready(scenario)
            scenario.onActivity { assertEquals(source.removePrefix("\uFEFF"), ViewModelProvider(it)[ReaderSession::class.java].document!!.source.text) }
        }
    }

    @Test fun csvCellsSupportNativeSelectionAndCopy() {
        replace("selection.csv", "Copyable,Value\nTextr,42")
        ActivityScenario.launch<MainActivity>(intent("selection.csv")).use { scenario ->
            ready(scenario); menu("CSV table options…"); click("Preview"); ready(scenario)
            scenario.onActivity { (it.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).clearPrimaryClip() }
            // Exercise touch selection independently of the separate accessibility
            // assertions. In this fixed 16px fixture the first data word is at
            // CSS (70, 78), beneath the generated header and 20px page padding.
            val point = android.graphics.Point()
            scenario.onActivity {
                val view = it.findViewById<WebView>(R.id.reader)
                val bounds = android.graphics.Rect()
                assertTrue(view.getGlobalVisibleRect(bounds))
                @Suppress("DEPRECATION") val scale = view.scale
                point.set(bounds.left + (70 * scale).toInt(), bounds.top + (78 * scale).toInt())
            }
            device.swipe(point.x, point.y, point.x, point.y, 150)
            click("Copy")
            await {
                var copied = false
                scenario.onActivity { copied = (it.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                    .primaryClip?.getItemAt(0)?.text?.toString()?.contains("Copyable") == true }; copied
            }
        }
    }

    @Test fun csvHeadersStayVisibleDuringVerticalAndHorizontalScrolling() {
        val source = (listOf((1..10).joinToString(",") { "Heading $it" }) +
            (1..60).map { row -> (1..10).joinToString(",") { col -> "Row $row cell $col" } }).joinToString("\n")
        replace("scrolling.csv", source)
        ActivityScenario.launch<MainActivity>(intent("scrolling.csv")).use { scenario ->
            ready(scenario); menu("CSV table options…")
            click(By.res(context.packageName, "csv_header")); click("Preview"); ready(scenario)
            val headerBounds = android.graphics.Rect()
            val web = android.graphics.Rect()
            scenario.onActivity {
                val view = it.findViewById<WebView>(R.id.reader)
                assertTrue(view.getGlobalVisibleRect(web))
                // This case checks painted stickiness. Derive a region inside the
                // first heading from the fixed fixture/CSS so WebView's intermittent
                // missing accessibility nodes (#59) cannot stop the visual check.
                @Suppress("DEPRECATION") val scale = view.scale
                headerBounds.set(web.left + (32 * scale).toInt(), web.top + (27 * scale).toInt(),
                    web.left + (120 * scale).toInt(), web.top + (52 * scale).toInt())
            }
            val top = headerBounds.top
            fun ink(pixel: Int): Boolean = android.graphics.Color.red(pixel) < 120 &&
                android.graphics.Color.green(pixel) < 120 && android.graphics.Color.blue(pixel) < 120
            val insetY = maxOf(2, headerBounds.height() / 8)
            val insetX = maxOf(2, headerBounds.width() / 10)
            fun headerInk(image: android.graphics.Bitmap): Int {
                var count = 0
                for (y in headerBounds.top + insetY until headerBounds.bottom - insetY)
                    for (x in headerBounds.left + insetX until headerBounds.right - insetX)
                        if (ink(image.getPixel(x, y))) count++
                return count
            }
            // API 29 can report the WebView ready before its first painted frame.
            val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
            var before = automation.takeScreenshot()!!
            val paintDeadline = System.nanoTime() + 5_000_000_000L
            while (headerInk(before) <= 100 && System.nanoTime() < paintDeadline) {
                before.recycle(); Thread.sleep(100); before = automation.takeScreenshot()!!
            }
            assertTrue("Header must paint before scrolling: ${headerInk(before)}", headerInk(before) > 100)
            repeat(2) { device.swipe(web.centerX(), web.bottom - 120, web.centerX(), top + 160, 35) }
            device.waitForIdle()
            // Chromium reports the original (offscreen) AX bounds for sticky cells.
            // Compare the painted header after a real swipe instead of those stale bounds.
            val after = automation.takeScreenshot()!!
            var matched = 0; var expected = 0; var actual = 0
            for (y in headerBounds.top + insetY until headerBounds.bottom - insetY) {
                for (x in headerBounds.left + insetX until headerBounds.right - insetX) {
                    if (ink(after.getPixel(x, y))) actual++
                    if (ink(before.getPixel(x, y))) {
                        expected++
                        // Sticky positioning can shift rasterization by a subpixel.
                        if ((-2..2).any { dy -> (-2..2).any { dx -> ink(after.getPixel(x + dx, y + dy)) } }) matched++
                    }
                }
            }

            assertTrue("Header strokes moved: $matched/$expected, after=$actual", expected > 100 &&
                matched.toDouble() / expected > 0.95 && actual.toDouble() / expected in 0.75..1.25)
            fun changedBody(a: android.graphics.Bitmap, b: android.graphics.Bitmap): Int {
                var changed = 0
                for (y in headerBounds.bottom + 20 until web.bottom - 20 step 4) {
                    for (x in web.left + 20 until web.right - 20 step 4) {
                        if (a.getPixel(x, y) != b.getPixel(x, y)) changed++
                    }
                }
                return changed
            }
            assertTrue("Vertical swipe must move the rows", changedBody(before, after) > 100)
            repeat(3) { device.swipe(web.right - 100, web.centerY(), web.left + 100, web.centerY(), 35) }
            device.waitForIdle()
            val horizontal = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()!!
            assertTrue("Horizontal swipe must move the columns", changedBody(after, horizontal) > 100)
            before.recycle(); after.recycle(); horizontal.recycle()
        }
    }

    @Test fun bookmarksOwnGrantsIndependentlyAndHaveBoundedMetadata() {
        val repo = DocumentRepository(context)
        val store = Bookmarks(context)
        val name = "bookmark-grant.txt"
        provider("grant", name)
        repo.retainReadAccess(uri(name), Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        repo.remember(uri(name), name); repo.setSessionReferences(setOf(uri(name).toString()))
        val state = ReadingState(DisplayMode.PLAIN, 900, FileKind.CSV, TextEncoding.LATIN1, CsvOptions(';', true))
        repeat(Bookmarks.LIMIT) { assertTrue(store.add(uri(name).toString(), name, "Point $it", 0.5, "digest", state)) }
        assertFalse(store.add(uri(name).toString(), name, "Overflow", 0.5, "digest", state))
        repo.clear(); repo.setSessionReferences(emptySet())
        assertTrue(context.contentResolver.persistedUriPermissions.any { it.uri == uri(name) })
        assertEquals(100, Bookmarks(context).entries().size)
        assertEquals(state.copy(scroll = 0), Bookmarks(context).entries().first().reading)
        val first = store.entries().first()
        store.rename(first.id, "Renamed"); assertEquals("Renamed", Bookmarks(context).entries().first().label)
        store.remove(first.id)
        assertTrue(context.contentResolver.persistedUriPermissions.any { it.uri == uri(name) })
        store.clear()
        assertFalse(context.contentResolver.persistedUriPermissions.any { it.uri == uri(name) })
        assertEquals("[]", context.getSharedPreferences("bookmarks", 0).getString("entries", null))
    }

    @Test fun bookmarksNavigatePersistAndRecoverAfterChangedOrUnavailableFiles() {
        val name = "bookmark-reading.txt"
        val original = (1..400).joinToString("\n") { "PRIVATE CONTENT line $it" }
        replace(name, original)
        ActivityScenario.launch<MainActivity>(intent(name)).use { scenario ->
            ready(scenario)
            scenario.onActivity { it.findViewById<WebView>(R.id.reader).scrollTo(0, 2000) }
            menu("Add bookmark…")
            device.findObject(By.res(context.packageName, "bookmark_name")).text = "Middle"
            click("Save")
            await { Bookmarks(context).entries().size == 1 }
            val bookmark = Bookmarks(context).entries().single()
            assertTrue(bookmark.fraction > 0)
            assertFalse(context.getSharedPreferences("bookmarks", 0).getString("entries", "")!!.contains("PRIVATE CONTENT"))
            click(By.desc("Back to files"))
            DocumentRepository(context).clear()
            menu("Bookmarks"); click(By.desc("Bookmark: Middle, in $name")); click("Open file"); ready(scenario)
            scenario.onActivity { assertTrue(it.findViewById<WebView>(R.id.reader).scrollY > 1500) }
            scenario.onActivity { it.viewModelStore.clear() }; scenario.recreate(); ready(scenario)
            click(By.desc("Back to files"))
            replace(name, "Changed short file")
            menu("Bookmarks"); click(By.desc("Bookmark: Middle, in $name")); click("Open file"); ready(scenario)
            scenario.onActivity {
                assertEquals("Changed short file", ViewModelProvider(it)[ReaderSession::class.java].document!!.source.text)
                assertEquals(0, it.findViewById<WebView>(R.id.reader).scrollY)

            }
            await {
                var complete = false
                scenario.onActivity { complete = it.findViewById<TextView>(R.id.reading_progress).text.contains("100%") }; complete
            }
            click(By.desc("Back to files")); provider("missing", name)
            menu("Bookmarks"); click(By.desc("Bookmark: Middle, in $name")); click("Open file")
            assertTrue(device.wait(Until.hasObject(By.textContains("Your bookmark is kept")), 5000))
            assertEquals(1, Bookmarks(context).entries().size)
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            val canceled = monitorPicker(null)
            try {
                click("Open file again"); await { canceled.hits > 0 }
                assertEquals(bookmark.uri, Bookmarks(context).entries().single().uri)
            } finally { instrumentation.removeMonitor(canceled) }
            val failed = monitorPicker(Intent().setData(uri("missing.txt")))
            try {
                click("Open file again"); await { failed.hits > 0 }; click("Reconnect bookmark")
                assertTrue(device.wait(Until.hasObject(By.textContains("Your bookmark is kept")), 5000))
                assertEquals(bookmark.uri, Bookmarks(context).entries().single().uri)
            } finally { instrumentation.removeMonitor(failed) }
            replace("reconnected.txt", original); provider("grant", "reconnected.txt")
            val selected = monitorPicker(Intent().setData(uri("reconnected.txt"))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION))
            try {
                click("Open file again"); await { selected.hits > 0 }; click("Reconnect bookmark"); awaitDocument(scenario, "reconnected.txt")
                assertEquals(uri("reconnected.txt").toString(), Bookmarks(context).entries().single().uri)
                scenario.onActivity { assertTrue(it.findViewById<WebView>(R.id.reader).scrollY > 1500) }
            } finally { instrumentation.removeMonitor(selected) }
        }
    }

    @Test fun keyboardShortcutsDispatchAndRespectInputDialogsAndUnavailableActions() {
        DocumentRepository(context).remember(uri("sample.json"), "sample.json")
        ActivityScenario.launch<MainActivity>(intent("long.ini")).use { scenario ->
            ready(scenario)
            device.pressKeyCode(KeyEvent.KEYCODE_F, KeyEvent.META_CTRL_ON)
            assertTrue(device.wait(Until.hasObject(By.res(context.packageName, "search_query")), 5000))
            scenario.onActivity { it.findViewById<EditText>(R.id.search_query).setText("kept") }
            device.pressKeyCode(KeyEvent.KEYCODE_G, KeyEvent.META_CTRL_ON)
            assertFalse(device.hasObject(By.text("Go to line…")))
            scenario.onActivity { assertEquals("kept", it.findViewById<EditText>(R.id.search_query).text.toString()) }
            click(By.desc("Close search"))
            scenario.onActivity { it.findViewById<WebView>(R.id.reader).requestFocus() }
            device.pressKeyCode(KeyEvent.KEYCODE_G, KeyEvent.META_CTRL_ON)
            assertVisible(scenario, "Go to line…")
            device.pressKeyCode(KeyEvent.KEYCODE_O, KeyEvent.META_CTRL_ON)
            assertTrue(device.hasObject(By.text("Go to line…"))); click("Cancel")
            click(By.desc("Back to files")); click("sample.json"); awaitDocument(scenario, "sample.json")
            scenario.onActivity { it.findViewById<WebView>(R.id.reader).requestFocus() }
            device.pressKeyCode(KeyEvent.KEYCODE_G, KeyEvent.META_CTRL_ON)
            assertFalse(device.hasObject(By.text("Go to line…")))
            device.pressKeyCode(KeyEvent.KEYCODE_TAB, KeyEvent.META_CTRL_ON)
            awaitDocument(scenario, "long.ini")
            device.pressKeyCode(KeyEvent.KEYCODE_TAB, KeyEvent.META_CTRL_ON or KeyEvent.META_SHIFT_ON)
            awaitDocument(scenario, "sample.json")
            scenario.onActivity {
                val groups = mutableListOf<android.view.KeyboardShortcutGroup>()
                it.onProvideKeyboardShortcuts(groups, null, -1)
                assertEquals(5, groups.last().items.size)
            }
            menu("About Textr"); click("Keyboard shortcuts")
            assertTrue(device.wait(Until.hasObject(By.textContains("Ctrl+Shift+Tab")), 5000))
            click("Done"); click("Done")
            scenario.onActivity { it.findViewById<WebView>(R.id.reader).requestFocus() }
            val picker = monitorPicker(null)
            try {
                device.pressKeyCode(KeyEvent.KEYCODE_O, KeyEvent.META_CTRL_ON)
                await { picker.hits > 0 }
            } finally { InstrumentationRegistry.getInstrumentation().removeMonitor(picker) }
        }
    }

    @Test fun changingProgressDoesNotResizeTheReaderAtAWrappingBoundary() {
        ActivityScenario.launch<MainActivity>(intent("long.ini")).use { scenario ->
            ready(scenario)
            var height = 0
            scenario.onActivity {
                val status = it.findViewById<TextView>(R.id.reading_progress)
                status.layoutParams = status.layoutParams.apply {
                    width = kotlin.math.ceil(status.paint.measureText(it.getString(R.string.reading_progress, 0))).toInt() +
                        status.paddingLeft + status.paddingRight + 1
                }
            }
            device.waitForIdle()
            scenario.onActivity {
                height = it.findViewById<TextView>(R.id.reading_progress).height
                it.findViewById<WebView>(R.id.reader).scrollTo(0, 1_000_000)
            }
            await {
                var bottom = false
                scenario.onActivity { bottom = it.findViewById<TextView>(R.id.reading_progress).text.contains("100%") }; bottom
            }
            device.waitForIdle()
            scenario.onActivity {
                assertEquals(height, it.findViewById<TextView>(R.id.reading_progress).height)
                assertTrue(it.findViewById<TextView>(R.id.reading_progress).text.contains("100%"))
                assertTrue(it.findViewById<WebView>(R.id.reader).scrollY > 0)
            }
        }
    }

    @Test fun bookmarksAndCsvControlsRemainReachableAtLargeFonts() {
        val old = device.executeShellCommand("settings get system font_scale").trim()
        try {
            device.executeShellCommand("settings put system font_scale 2.0")
            replace("large-font.csv", "a,b\n1,2")
            ActivityScenario.launch<MainActivity>(intent("large-font.csv")).use { scenario ->
                scenario.onActivity { it.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
                await {
                    var configured = false
                    scenario.onActivity { configured = it.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE && it.resources.configuration.fontScale >= 1.99f }; configured
                }
                ready(scenario); menu("CSV table options…"); click("Preview"); ready(scenario)
                scenario.onActivity { assertTrue(it.findViewById<WebView>(R.id.reader).height > 0) }
                click(By.res(context.packageName, "display_mode")); click("Plain text"); ready(scenario)
                menu("Add bookmark…"); click("Save")
                await { Bookmarks(context).entries().isNotEmpty() }
                menu("Bookmarks")
                click(By.descContains("Bookmark:")); click("Rename bookmark")
                assertTrue(device.wait(Until.hasObject(By.res(context.packageName, "bookmark_name")), 5000))
                click("Cancel")
            }
        } finally {
            device.executeShellCommand("settings put system font_scale ${old.takeUnless { it == "null" } ?: "1.0"}")
            device.setOrientationNatural(); device.unfreezeRotation(); device.waitForIdle()
        }
    }

    private fun monitorPicker(result: Intent?): android.app.Instrumentation.ActivityMonitor {
        val filter = android.content.IntentFilter(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); addDataType("*/*")
        }
        return InstrumentationRegistry.getInstrumentation().addMonitor(filter,
            android.app.Instrumentation.ActivityResult(if (result == null) android.app.Activity.RESULT_CANCELED else android.app.Activity.RESULT_OK, result), true)
    }

    private fun capture(scenario: ActivityScenario<MainActivity>, label: String) {
        val prefix = "extras-${label.replace(Regex("[^a-zA-Z]"), "")}" 
        device.dumpWindowHierarchy(java.io.File(context.cacheDir, "$prefix.xml"))
        device.takeScreenshot(java.io.File(context.cacheDir, "$prefix.png"))
        scenario.onActivity {
            val view = it.findViewById<WebView>(R.id.reader)
            android.util.Log.e("TextrExtrasTest", "$label mode=${it.findViewById<TextView>(R.id.display_mode)?.text} document=${ViewModelProvider(it)[ReaderSession::class.java].document?.source?.name} height=${view?.height} content=${view?.contentHeight}")
        }
    }
    private fun assertRenderedText(scenario: ActivityScenario<MainActivity>, text: String) {
        val matches = java.util.concurrent.atomic.AtomicInteger(-1)
        scenario.onActivity {
            val view = it.findViewById<WebView>(R.id.reader)
            view.setFindListener { _, count, done -> if (done) matches.set(count) }
            view.findAllAsync(text)
        }
        await { matches.get() >= 0 }
        assertEquals("Rendered matches for $text", 1, matches.get())
        scenario.onActivity { it.findViewById<WebView>(R.id.reader).clearMatches() }
    }

    private fun assertVisible(scenario: ActivityScenario<MainActivity>, label: String) {
        val found = visibleTextNode(label) != null
        if (!found) capture(scenario, label)
        assertTrue("Missing $label", found)
    }

    private fun visibleTextNode(label: String): android.view.accessibility.AccessibilityNodeInfo? {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val deadline = System.nanoTime() + 10_000_000_000L
        var labels = emptyList<String>()
        while (System.nanoTime() < deadline) {
            if (android.os.Build.VERSION.SDK_INT >= 33) automation.clearCache()
            val pending = ArrayDeque<android.view.accessibility.AccessibilityNodeInfo>()
            automation.rootInActiveWindow?.let(pending::add)
            val current = mutableListOf<String>()
            while (pending.isNotEmpty()) {
                val node = pending.removeFirst()
                // WebView adds virtual descendants asynchronously; refresh parents
                // before traversing so a cached empty subtree cannot hide the page.
                if (!node.refresh()) continue
                if (node.isVisibleToUser && node.text?.toString() == label) return node
                if (node.isVisibleToUser && node.text != null) current.add(node.text.toString())
                for (index in 0 until node.childCount) node.getChild(index)?.let(pending::add)
            }
            labels = current
            Thread.sleep(100)
        }
        android.util.Log.e("TextrExtrasTest", "Missing $label; visible labels: $labels")
        return null
    }

    private fun awaitDocument(scenario: ActivityScenario<MainActivity>, name: String) = await {
        var match = false
        scenario.onActivity { match = ViewModelProvider(it)[ReaderSession::class.java].document?.source?.name == name && it.findViewById<WebView>(R.id.reader)?.tag == true }; match
    }
    private fun ready(scenario: ActivityScenario<MainActivity>) = await {
        var value = false; scenario.onActivity { value = it.findViewById<WebView>(R.id.reader)?.tag == true }; value
    }
    private fun menu(text: String) {
        click(By.desc("More options"))
        if (!device.wait(Until.hasObject(By.text(text)), 1_000)) {
            val popup = androidx.test.uiautomator.UiScrollable(androidx.test.uiautomator.UiSelector()
                .className("android.widget.ListView").scrollable(true))
            assertTrue("Menu action reachable by scrolling: $text", popup.scrollTextIntoView(text))
        }
        click(text)
    }
    private fun click(text: String) = click(By.text(java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(text), 2)))
    private fun click(selector: BySelector) {
        repeat(3) { attempt ->
            try {
                var node = device.wait(Until.findObject(selector), 3000)
                if (node == null) {
                    // Prefer the dialog's native scroll container to the reader
                    // behind it. A single scroll can report its end before the
                    // next accessibility snapshot includes the newly visible row.
                    for (step in 0 until 4) {
                        val scroller = device.findObject(By.clazz("android.widget.ScrollView").scrollable(true))
                            ?: device.findObject(By.scrollable(true)) ?: break
                        scroller.scroll(Direction.DOWN, 0.8f)
                        node = device.wait(Until.findObject(selector), 1000)
                        if (node != null) break
                    }
                }
                if (node == null) {
                    device.dumpWindowHierarchy(java.io.File(context.cacheDir, "extras-control.xml"))
                    device.takeScreenshot(java.io.File(context.cacheDir, "extras-control.png"))
                }
                assertNotNull("Missing $selector", node)
                node!!.click(); device.waitForIdle(); return
            } catch (error: StaleObjectException) { if (attempt == 2) throw error; device.waitForIdle() }
        }
    }
    private fun await(condition: () -> Boolean) {
        val until = System.nanoTime() + 30_000_000_000L
        while (System.nanoTime() < until) { if (condition()) return; Thread.sleep(100) }
        fail("Reader condition timed out")
    }
}
