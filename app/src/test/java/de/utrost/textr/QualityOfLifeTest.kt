package de.utrost.textr

import org.junit.Assert.*
import org.junit.Test

class QualityOfLifeTest {
    @Test fun navigationIsBoundedIndependentAndInvalidatedByContentChanges() {
        val history = ReadingNavigation()
        history.bind("a", "original"); history.bind("b", "original")
        for (i in 0..25) history.push("a", NavigationPosition(DisplayMode.PLAIN, i))
        val search = NavigationPosition(DisplayMode.PREVIEW, 50, "Grüße", true, SourceSearchOptions("needle", true, true))
        history.push("b", search); history.push("b", search)
        history.bind("b", "original")
        assertEquals(search, history.pop("b")); assertNull(history.pop("b"))
        assertEquals((25 downTo 6).toList(), generateSequence { history.pop("a") }.map { it.scroll }.toList())
        history.push("a", search); history.bind("a", "edited")
        assertFalse(history.hasPrevious("a"))
        history.push("a", search); history.clear("a"); assertNull(history.pop("a"))
        for (i in 0..5) { history.bind("$i", "same"); history.push("$i", search) }
        assertNull(history.pop("0")); assertEquals(search, history.pop("5"))
        history.bind("1", "same") // Reopening an existing document refreshes recency.
        history.bind("6", "same")
        assertEquals(search, history.pop("1")); assertNull(history.pop("2"))
    }
    @Test fun recentFiltersCombineUnicodeNameAndKnownFormatWithoutChangingPinnedOrder() {
        val files = listOf(
            RecentFile("1", "GRÜSSE.md", 3),
            RecentFile("2", "Grüsse.txt", 5),
            RecentFile("3", "Grüsse.data", 1, pinned = true, knownFormat = FileKind.MARKDOWN),
            RecentFile("4", "other.md", 4))
        assertEquals(listOf("3", "1"), RecentFiltering.filter(files, "grüsse", FileKind.MARKDOWN).map { it.uri })
        assertEquals(listOf("3", "2", "4", "1"), RecentFiltering.filter(files, "", null).map { it.uri })
        assertTrue(RecentFiltering.filter(files, "absent", null).isEmpty())
        assertEquals(4, files.size)
        assertEquals(listOf("3"), RecentFiltering.filter(listOf(files[2].copy(reading = ReadingState(format = FileKind.JSON))), "", FileKind.JSON).map { it.uri })
    }
    @Test fun navigationForwardRestoresSearchAndIsReplacedByNewJump() {
        val history = ReadingNavigation()
        val start = NavigationPosition(DisplayMode.PLAIN, 10, "first", true)
        val destination = NavigationPosition(DisplayMode.PREVIEW, 80, "second", true, SourceSearchOptions("match", true, false))
        history.bind("document", "same")
        history.push("document", start)
        assertEquals(start, history.back("document", destination))
        assertTrue(history.hasNext("document"))
        assertEquals(destination, history.next("document", start))
        assertFalse(history.hasNext("document"))
        assertEquals(start, history.back("document", destination))
        history.push("document", NavigationPosition(DisplayMode.PLAIN, 20))
        assertFalse(history.hasNext("document"))
        history.bind("document", "changed")
        assertFalse(history.hasPrevious("document"))
        assertFalse(history.hasNext("document"))
    }
    @Test fun suggestedNamesAreReadableBoundedAndHaveTheRequestedExtensions() {
        assertEquals("notes-copy.md", SuggestedFilename.copy("folder/notes.markdown"))
        assertEquals("config-copy.txt", SuggestedFilename.copy("config.conf"))
        assertEquals("env.local-copy.txt", SuggestedFilename.copy(".env.local"))
        assertEquals("page.md", SuggestedFilename.markdown("dir/page.html"))
        assertEquals("old-to-new.patch", SuggestedFilename.patch("old.txt", "new.txt"))
        assertEquals("changes.patch", SuggestedFilename.patch(null, null))
        assertEquals("document-copy.txt", SuggestedFilename.copy("../.."))
        assertTrue(SuggestedFilename.copy("a".repeat(200) + ".txt").length <= 120)
        val longPatch = SuggestedFilename.patch("a".repeat(200), "b".repeat(200))
        assertTrue(longPatch.length <= 120)
        assertTrue(longPatch.contains("-to-b"))
        assertFalse(SuggestedFilename.markdown("bad/na\u0000me.html").contains('\u0000'))
    }
}
