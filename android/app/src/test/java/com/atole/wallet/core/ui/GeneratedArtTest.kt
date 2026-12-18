package com.atole.wallet.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratedArtTest {
    @Test
    fun sameSeedSameArt() = assertEquals(generateFigures(42), generateFigures(42))

    @Test
    fun differentSeedsDiffer() = assertNotEquals(generateFigures(1), generateFigures(2))

    @Test
    fun figuresStayOnTheCard() = (0L..200L).flatMap(::generateFigures).forEach {
        assertTrue(it.x in 0f..340f && it.y in 0f..214f && it.size in 72f..192f && it.tone in 0..2)
    }
}
