package de.utrost.textr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibleSourcePagesTest {
    @Test fun longLinesPreserveSupplementaryCharactersAndCrLfAcrossPageBoundaries() {
        val prefix = "x".repeat(AccessibleSourcePages.PAGE_SIZE - 1)
        for (pair in listOf("🚀", "\r\n")) {
            val original = prefix + pair + "y".repeat(AccessibleSourcePages.PAGE_SIZE * 2) + "\rlast line\n"
            val pages = AccessibleSourcePages(original)
            val pieces = (0 until pages.count).map { pages[it] }
            assertEquals(original, pieces.joinToString(""))
            assertEquals(prefix, pieces.first())
            assertTrue(pieces[1].startsWith(pair))
            assertTrue(pieces.all { it.length in 1..AccessibleSourcePages.PAGE_SIZE })
            assertFalse(pieces.any { Character.isLowSurrogate(it.first()) })
        }
    }

    @Test fun pagesPreferCompleteLinesAndEmptySourceRemainsEmpty() {
        val completeLine = "x".repeat(AccessibleSourcePages.PAGE_SIZE - 50) + "\r\n"
        val pages = AccessibleSourcePages(completeLine + "y".repeat(100))
        assertEquals(2, pages.count)
        assertEquals(completeLine, pages[0])
        assertEquals("y".repeat(100), pages[1])
        assertEquals("", AccessibleSourcePages("")[0])
    }
}
