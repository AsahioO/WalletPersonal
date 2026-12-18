package com.atole.wallet.core.format

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class FormatTest {
    @Test fun parsesAmountsToCents() {
        assertEquals(1250L, Money.parse("12.5"))
        assertEquals(1L, Money.parse("0.005"))
        assertEquals(123_456_78L, Money.parse("123,456.78"))
        assertNull(Money.parse("0"))
        assertNull(Money.parse("abc"))
        assertNull(Money.parse("100000000"))
    }

    @Test fun formatsAndSplits() {
        assertEquals("72,738" to ".20", Money.split(7_273_820))
        assertEquals("$72,738.20", Money.format(7_273_820))
        assertEquals("−$145", Money.signed(-14_500, decimals = false))
        assertEquals(73, Money.percentOf(7_273_820, 10_000_000))
        assertEquals(100, Money.percentOf(5, 1))
        assertEquals(0, Money.percentOf(5, 0))
    }

    @Test fun labelsDatesRelativeToNow() {
        val now = ZonedDateTime.of(2026, 12, 17, 12, 0, 0, 0, ZoneId.of("UTC"))
        fun at(t: ZonedDateTime) = dateLabel(t.toInstant().toEpochMilli(), now)
        assertEquals(DateLabel.JustNow, at(now.minusSeconds(10)))
        assert(at(now.withHour(9)) is DateLabel.Today)
        assert(at(now.minusDays(1)) is DateLabel.Yesterday)
        assert(at(now.minusDays(5)) is DateLabel.Day)
    }
}
