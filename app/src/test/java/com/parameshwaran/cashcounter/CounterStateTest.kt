package com.parameshwaran.cashcounter

import com.parameshwaran.cashcounter.model.Denominations
import com.parameshwaran.cashcounter.ui.CounterState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CounterStateTest {
    @Test fun totalsIncludeExtraNotesAndCoins() {
        val s = CounterState(counts = mapOf("n500" to 5, "n2000" to 2, "c10" to 3, "n100" to 0))
        assertEquals(2500L + 4000L + 30L, s.total)
        assertEquals(7, s.noteCount)
        assertEquals(3, s.coinCount)
    }

    @Test fun extraNotesAreSortedAndNotDuplicated() {
        val notes = Denominations.notesWith(setOf(2000, 500, 5))
        assertEquals(listOf(2000, 500, 200, 100, 50, 20, 10, 5), notes.map { it.value })
        assertTrue(notes.first { it.value == 2000 }.custom)
        assertTrue(!notes.first { it.value == 500 }.custom)
    }
}
