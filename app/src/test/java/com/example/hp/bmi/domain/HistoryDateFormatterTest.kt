package com.example.hp.bmi.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import java.util.TimeZone

class HistoryDateFormatterTest {
    @Test
    fun `formats database UTC timestamp in the requested local time zone`() {
        val formatted = HistoryDateFormatter.format(
            createdAt = "2026-12-31 19:28:00",
            locale = Locale.US,
            timeZone = TimeZone.getTimeZone("UTC"),
        )

        assertTrue(formatted.contains("Dec 31, 2026"))
        assertTrue(formatted.contains("7:28"))
    }

    @Test
    fun `converts UTC to a different local time zone`() {
        val formatted = HistoryDateFormatter.format(
            createdAt = "2026-12-31 23:30:00",
            locale = Locale.US,
            timeZone = TimeZone.getTimeZone("GMT+05:30"),
        )

        assertTrue(formatted.contains("Jan 1, 2027"))
        assertTrue(formatted.contains("5:00"))
    }

    @Test
    fun `returns legacy unparseable values unchanged`() {
        assertEquals("yesterday", HistoryDateFormatter.format("yesterday"))
    }

    @Test
    fun `returns blank string for missing timestamp`() {
        assertEquals("", HistoryDateFormatter.format("  "))
    }
}
