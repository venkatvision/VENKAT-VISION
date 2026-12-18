package com.venkatvision.panels

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class ClockFormatterTest {
    private val ist = ZonedDateTime.of(2026, 12, 16, 14, 5, 9, 0, ZoneId.of("Asia/Kolkata"))

    @Test fun format12h() {
        val d = ClockFormatter.format(ist, Locale.US, use24h = false)
        assertEquals("2:05", d.time)
        assertEquals("09", d.seconds)
        assertEquals("Wednesday, 16 December 2026", d.date)
        assertEquals("UTC+05:30 · Asia/Kolkata", d.zone)
        assertEquals("Week 51 · Day 350", d.weekDay)
    }

    @Test fun format24h() {
        val d = ClockFormatter.format(ist, Locale.US, use24h = true)
        assertEquals("14:05", d.time)
        assertEquals("", d.period)
    }

    @Test fun utcLabel() {
        val d = ClockFormatter.format(ZonedDateTime.of(2026, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), Locale.US)
        assertEquals("UTC · UTC", d.zone)
    }
}
