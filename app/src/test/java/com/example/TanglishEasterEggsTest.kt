package com.example

import com.example.ui.components.TanglishEasterEggs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TanglishEasterEggsTest {

    @Test
    fun easterEggsHaveMoreThanThirtyUniqueEntries() {
        assertTrue(
            "Expected > 30 Tanglish Easter eggs, found ${TanglishEasterEggs.lines.size}",
            TanglishEasterEggs.lines.size > 30
        )
        assertEquals(
            "Easter egg entries should be unique",
            TanglishEasterEggs.lines.size,
            TanglishEasterEggs.lines.toSet().size
        )
        assertTrue(TanglishEasterEggs.lines.all { it.isNotBlank() })
    }

    @Test
    fun pickNextNeverRepeatsConsecutiveIndex() {
        var last = -1
        repeat(50) {
            val (next, line) = TanglishEasterEggs.pickNext(last)
            assertNotEquals(last, next)
            assertEquals(TanglishEasterEggs.lines[next], line)
            last = next
        }
    }
}
