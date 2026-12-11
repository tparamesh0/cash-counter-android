package com.parameshwaran.cashcounter

import com.parameshwaran.cashcounter.model.IndianFormat
import org.junit.Assert.assertEquals
import org.junit.Test

class IndianFormatTest {
    @Test fun words() {
        assertEquals("Zero Rupees", IndianFormat.toWords(0))
        assertEquals("One Rupee Only", IndianFormat.toWords(1))
        assertEquals("Three Thousand Rupees Only", IndianFormat.toWords(3000))
        assertEquals("Five Hundred Twenty Rupees Only", IndianFormat.toWords(520))
        assertEquals("One Lakh Twenty Three Thousand Four Hundred Fifty Six Rupees Only", IndianFormat.toWords(123456))
        assertEquals("Two Crore Fifty Lakh Rupees Only", IndianFormat.toWords(25_000_000))
    }

    @Test fun grouping() {
        assertEquals("0", IndianFormat.group(0))
        assertEquals("999", IndianFormat.group(999))
        assertEquals("3,000", IndianFormat.group(3000))
        assertEquals("1,23,456", IndianFormat.group(123456))
        assertEquals("12,34,56,789", IndianFormat.group(123456789))
        assertEquals("₹3,000", IndianFormat.rupees(3000))
    }
}
