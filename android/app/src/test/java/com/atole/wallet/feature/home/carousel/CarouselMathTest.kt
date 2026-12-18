package com.atole.wallet.feature.home.carousel

import org.junit.Assert.assertEquals
import org.junit.Test

class CarouselMathTest {
    @Test fun deltaTakesShortestWrappedPath() {
        assertEquals(1f, deltaOf(1, 0f, 10), 1e-4f)
        assertEquals(-1f, deltaOf(9, 0f, 10), 1e-4f)
        assertEquals(-0.5f, deltaOf(0, 10.5f, 10), 1e-4f)
        assertEquals(5f, deltaOf(5, 0f, 10), 1e-4f)
    }

    @Test fun activeIndexWraps() {
        assertEquals(9, activeIndex(-1f, 10))
        assertEquals(3, activeIndex(23.4f, 10))
        assertEquals(0, activeIndex(0f, 0))
    }

    @Test fun poseShrinksAndFadesWithDistance() {
        val front = pose(0f, 520f, 10)
        val far = pose(4.9f, 520f, 10)
        assertEquals(0f, front.y, 1e-4f)
        assertEquals(1f, front.scale, 1e-4f)
        assert(far.scale < front.scale && far.alpha < 1f && far.z < front.z)
        assertEquals(-pose(2f, 520f, 10).y, pose(-2f, 520f, 10).y, 1e-4f)
    }
}
