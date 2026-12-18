package com.atole.wallet.feature.home.carousel

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.rememberTickSound
import com.atole.wallet.data.db.Account
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

@Composable
fun VerticalCarousel(
    accounts: List<Account>,
    state: CarouselState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    state.count = accounts.size

    val tick = rememberTickSound(R.raw.card_tick)
    var introDone by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        state.animateTo(0f, 1100)
        introDone = true
    }
    LaunchedEffect(state) {
        snapshotFlow { state.active }.drop(1).collect {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
            if (introDone) tick.play()
        }
    }

    BoxWithConstraints(modifier.pointerInput(state) { dragToScroll(state, scope, density.density) }) {
        val height = maxHeight.value
        val cardWidth = minOf(maxWidth * WalletDimens.CARD_WIDTH_FRACTION, WalletDimens.CardMaxWidth)
        val heroY = -height / 2 + WalletDimens.CardHeight.value / 2 + WalletDimens.HeroTop.value
        val n = accounts.size
        val e = state.expansion.value

        accounts.forEachIndexed { i, account ->
            key(account.id) {
                val delta = deltaOf(i, state.position.value, n)
                val rest = pose(delta, height, n)
                val hero = i == state.expanded
                val target = if (hero) {
                    Pose(heroY, 1f, 1f, 2000f)
                } else {
                    Pose(sign(delta) * height * CarouselSpec.SCATTER, CarouselSpec.SCATTER_SCALE, 0f, rest.z)
                }
                val alpha = lerp(rest.alpha, target.alpha, e)
                WalletCard(
                    account,
                    parallax = (delta * -4f).coerceIn(-12f, 12f) * (1 - e),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .zIndex(if (hero) target.z else rest.z)
                        .width(cardWidth)
                        .height(WalletDimens.CardHeight)
                        .graphicsLayer {
                            translationY = lerp(rest.y, target.y, e) * this.density
                            scaleX = lerp(rest.scale, target.scale, e)
                            scaleY = scaleX
                            this.alpha = alpha
                            rotationX = state.tilt.value * (1 - e)
                            cameraDistance = 11f * this.density
                        }
                        .shadow(10.dp, WalletDimens.CardShape, ambientColor = WalletColors.Line, spotColor = WalletColors.Ink.copy(alpha = 0.2f))
                        .semantics {
                            contentDescription = "${account.name}: ${Money.format(account.balance)}"
                            onClick { onSelect(i); true }
                        }
                        .then(
                            if (alpha > 0.15f) {
                                Modifier.pointerInput(i, n) {
                                    detectTapGestures {
                                        val near = abs(deltaOf(i, state.position.value, n)) < CarouselSpec.TAP_SELECT_RADIUS
                                        if (state.expanded != null || near) onSelect(i) else scope.launch { state.animateToIndex(i, 560) }
                                    }
                                }
                            } else Modifier,
                        ),
                )
            }
        }
    }
}

private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.dragToScroll(
    state: CarouselState,
    scope: kotlinx.coroutines.CoroutineScope,
    dpToPx: Float,
) {
    val tracker = VelocityTracker()
    val pxPerCard = CarouselSpec.DP_PER_CARD * dpToPx
    detectVerticalDragGestures(
        onDragStart = {
            tracker.resetTracking()
            scope.launch { state.position.stop() }
        },
        onVerticalDrag = { change, dy ->
            if (state.expanded != null) return@detectVerticalDragGestures
            tracker.addPosition(change.uptimeMillis, change.position)
            change.consume()
            scope.launch {
                state.position.snapTo(state.position.value - dy / pxPerCard)
                state.tilt.snapTo((dy / dpToPx * 0.45f).coerceIn(-CarouselSpec.MAX_TILT, CarouselSpec.MAX_TILT))
            }
        },
        onDragEnd = {
            if (state.expanded != null) return@detectVerticalDragGestures
            val velocityDp = tracker.calculateVelocity().y / dpToPx
            val fling = (-velocityDp * CarouselSpec.FLING_CARDS_PER_DP_S)
                .coerceIn(-CarouselSpec.MAX_FLING_CARDS, CarouselSpec.MAX_FLING_CARDS)
            scope.launch { state.tilt.animateTo(0f, Motion.decelerate()) }
            scope.launch { state.animateTo((state.position.value + fling).roundToInt().toFloat()) }
        },
    )
}
