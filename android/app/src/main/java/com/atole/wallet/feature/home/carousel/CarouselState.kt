package com.atole.wallet.feature.home.carousel

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.atole.wallet.core.designsystem.Motion
import kotlin.math.abs
import kotlin.math.roundToInt

@Stable
class CarouselState(initial: Float) {
    val position = Animatable(initial)
    val tilt = Animatable(0f)
    val expansion = Animatable(0f)
    var count by mutableIntStateOf(0)
    var expanded by mutableStateOf<Int?>(null)
        private set

    val isOpen get() = expansion.targetValue == 1f

    val active by derivedStateOf { activeIndex(position.value, count) }

    suspend fun snapTo(pos: Float) = position.snapTo(pos)

    suspend fun animateTo(target: Float, millis: Int? = null) {
        val duration = millis ?: (420 + abs(target - position.value) * 110).roundToInt().coerceAtMost(920)
        position.animateTo(target, Motion.emphasized(duration))
    }

    suspend fun animateToIndex(i: Int, millis: Int? = null) =
        animateTo((position.value + deltaOf(i, position.value, count)).roundToInt().toFloat(), millis)

    suspend fun expand(i: Int) {
        expanded = i
        expansion.animateTo(1f, Motion.emphasized())
    }

    suspend fun collapseNow() {
        expansion.snapTo(0f)
        expanded = null
    }

    suspend fun collapse() {
        expansion.animateTo(0f, Motion.emphasized())
        expanded = null
    }
}

@Composable
fun rememberCarouselState(initial: Float = -3.2f) = remember { CarouselState(initial) }
