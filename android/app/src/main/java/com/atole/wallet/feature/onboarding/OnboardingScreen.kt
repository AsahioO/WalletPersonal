package com.atole.wallet.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.ui.rememberTickSound
import com.atole.wallet.feature.entry.SaveButton
import kotlinx.coroutines.flow.drop
import kotlin.math.abs

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val pager = rememberPagerState { OnboardingSteps.size }
    val haptics = LocalHapticFeedback.current
    val tick = rememberTickSound(R.raw.card_tick)
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.drop(1).collect {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            tick.play()
        }
    }
    Column(Modifier.fillMaxSize().background(WalletColors.App).safeDrawingPadding()) {
        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            OnboardingPage(OnboardingSteps[page]) { pager.offsetOf(page) }
        }
        Dots(pager, Modifier.align(Alignment.CenterHorizontally))
        StartButton(pager) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            onDone()
        }
    }
}

private fun PagerState.offsetOf(page: Int) = currentPage - page + currentPageOffsetFraction

private fun PagerState.closeness(page: Int) = 1 - abs(offsetOf(page)).coerceAtMost(1f)

/** Puntos que se estiran en pastilla hacia la página activa, siguiendo el dedo. */
@Composable
private fun Dots(pager: PagerState, modifier: Modifier) {
    Row(modifier.padding(vertical = 20.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(pager.pageCount) { page ->
            val t = pager.closeness(page)
            Box(Modifier.size(lerp(8.dp, 24.dp, t), 8.dp).background(lerp(WalletColors.Handle, WalletColors.Ink, t), CircleShape))
        }
    }
}

/** Aparece al acercarse a la última página; no hay "Saltar", solo swipe. */
@Composable
private fun StartButton(pager: PagerState, onClick: () -> Unit) {
    val last = pager.pageCount - 1
    Box(Modifier.padding(horizontal = WalletDimens.ScreenPadding).padding(bottom = 16.dp).height(56.dp)) {
        if (pager.closeness(last) > 0f) {
            Box(Modifier.graphicsLayer {
                val t = pager.closeness(last)
                alpha = t
                translationY = (1 - t) * 24.dp.toPx()
            }) { SaveButton(stringResource(R.string.onb_start), WalletColors.Ink, enabled = true, onClick = onClick) }
        }
    }
}
