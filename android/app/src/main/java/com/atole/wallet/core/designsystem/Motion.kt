package com.atole.wallet.core.designsystem

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

object Motion {
    val Emphasized = CubicBezierEasing(0.12f, 0.8f, 0.22f, 1f)
    val Decelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    fun <T> emphasized(millis: Int = 560, delay: Int = 0) = tween<T>(millis, delay, Emphasized)
    fun <T> decelerate(millis: Int = 450, delay: Int = 0) = tween<T>(millis, delay, Decelerate)
    fun <T> bouncy() = spring<T>(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)
}
