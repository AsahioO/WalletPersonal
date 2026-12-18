package com.atole.wallet.feature.onboarding

import android.provider.Settings
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

data class OnboardingStep(@RawRes val lottie: Int, @StringRes val title: Int, @StringRes val body: Int, @StringRes val description: Int)

val OnboardingSteps = listOf(
    OnboardingStep(R.raw.onboarding_cards, R.string.onb_cards_title, R.string.onb_cards_body, R.string.onb_cards_cd),
    OnboardingStep(R.raw.onboarding_entry, R.string.onb_entry_title, R.string.onb_entry_body, R.string.onb_entry_cd),
    OnboardingStep(R.raw.onboarding_goals, R.string.onb_goals_title, R.string.onb_goals_body, R.string.onb_goals_cd),
)

/** `offset`: distancia con signo a la página centrada; 0 = en pantalla, ±1 = fuera. */
@Composable
fun OnboardingPage(step: OnboardingStep, offset: () -> Float) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = WalletDimens.ScreenPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StepAnimation(step, { abs(offset()).coerceAtMost(1f) }, Modifier.fillMaxWidth(0.86f).aspectRatio(1f))
        val title = rememberEntrance(0)
        val body = rememberEntrance(90)
        Text(
            stringResource(step.title),
            Modifier.padding(top = 28.dp).parallax(offset, title, depth = 0.25f),
            style = WalletType.Display.copy(fontSize = 30.sp, lineHeight = 32.sp),
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(step.body),
            Modifier.padding(top = 10.dp).parallax(offset, body, depth = 0.45f),
            style = WalletType.Body.copy(fontSize = 15.sp),
            color = WalletColors.Text2,
            textAlign = TextAlign.Center,
        )
    }
}

/** El intro sigue al dedo durante el swipe; ya asentada, termina el intro y queda en loop. */
@Composable
private fun StepAnimation(step: OnboardingStep, distance: () -> Float, modifier: Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(step.lottie))
    val anim = rememberLottieAnimatable()
    val still = rememberAnimationsOff()
    LaunchedEffect(composition) {
        val c = composition ?: return@LaunchedEffect
        val intro = c.getMarker("intro") ?: return@LaunchedEffect
        val introEnd = c.getProgressForFrame(intro.startFrame + intro.durationFrames)
        snapshotFlow(distance).collectLatest { d ->
            when {
                still -> anim.snapTo(c, introEnd)
                d > 0.001f -> anim.snapTo(c, introEnd * (1 - d))
                else -> {
                    anim.animate(c, clipSpec = LottieClipSpec.Progress(0f, introEnd), initialProgress = anim.progress)
                    anim.animate(c, clipSpec = LottieClipSpec.Marker("loop"), iterations = LottieConstants.IterateForever)
                }
            }
        }
    }
    val description = stringResource(step.description)
    LottieAnimation(composition, { anim.progress }, modifier.semantics { contentDescription = description })
}

@Composable
private fun rememberEntrance(delay: Int): Animatable<Float, *> {
    val value = remember { Animatable(0f) }
    LaunchedEffect(Unit) { value.animateTo(1f, Motion.emphasized(delay = delay)) }
    return value
}

private fun Modifier.parallax(offset: () -> Float, entrance: Animatable<Float, *>, depth: Float) = graphicsLayer {
    val o = offset()
    alpha = entrance.value * (1 - abs(o) * 1.6f).coerceIn(0f, 1f)
    translationX = o * size.width * depth
    translationY = (1 - entrance.value) * 24.dp.toPx()
}

@Composable
private fun rememberAnimationsOff(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}
