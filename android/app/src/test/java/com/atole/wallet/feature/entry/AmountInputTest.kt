package com.atole.wallet.feature.entry

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AmountInputTest {
    private fun type(vararg keys: Key) = keys.fold("") { acc, k -> acc.press(k) ?: acc }

    @Test
    fun digitsDotAndBack() {
        assertEquals("12.5", type(Key.ONE, Key.TWO, Key.DOT, Key.FIVE))
        assertEquals("0.", type(Key.DOT))
        assertEquals("7", type(Key.ZERO, Key.SEVEN))
        assertEquals("1", type(Key.ONE, Key.TWO, Key.BACK))
    }

    @Test
    fun limits() {
        assertNull("1.25".press(Key.NINE))
        assertNull("1.2".press(Key.DOT))
        assertNull("1234567".press(Key.ONE))
        assertNull("".press(Key.BACK))
        assertEquals("1234567.", "1234567".press(Key.DOT))
    }
}
