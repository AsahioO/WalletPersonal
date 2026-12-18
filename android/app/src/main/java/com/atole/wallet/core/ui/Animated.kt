package com.atole.wallet.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors

/** Interpola montos en centavos sin pasar por Float (pierde precisión arriba de ~$167k). */
@Composable
fun animatedLong(target: Long, from: Long = target, durationMillis: Int = 800, delayMillis: Int = 0): Long {
    var shown by remember { mutableLongStateOf(from) }
    LaunchedEffect(target) {
        val start = shown
        val progress = Animatable(0f)
        progress.animateTo(1f, tween(durationMillis, delayMillis, FastOutSlowInEasing)) {
            shown = start + ((target - start) * value).toLong()
        }
        shown = target
    }
    return shown
}

@Composable
fun animatedFraction(target: Float, spec: AnimationSpec<Float> = Motion.emphasized(800, 180)): Float {
    val value = remember { Animatable(0f) }
    LaunchedEffect(target) { value.animateTo(target.coerceIn(0f, 1f), spec) }
    return value.value
}

@Composable
fun Meter(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = WalletColors.Ink,
    track: Color = WalletColors.Surface3,
    height: Dp = 8.dp,
) {
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(track)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).clip(CircleShape).background(color))
    }
}
