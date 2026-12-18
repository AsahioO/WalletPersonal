package com.atole.wallet.feature.entry

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll

/** Confirmación: el círculo rebota, una onda se expande, la palomita se dibuja y el texto sube. */
@Composable
fun SavedBadge(title: String, subtitle: String, color: Color, modifier: Modifier = Modifier) {
    val pop = remember { Animatable(0f) }
    val ripple = remember { Animatable(0f) }
    val check = remember { Animatable(0f) }
    val text = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        listOf(
            async { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 300f)) },
            async { ripple.animateTo(1f, tween(700, 60, Motion.Decelerate)) },
            async { check.animateTo(1f, tween(380, 180, Motion.Emphasized)) },
            async { text.animateTo(1f, Motion.decelerate(450, 220)) },
        ).awaitAll()
    }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)) {
        Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.matchParentSize().graphicsLayer {
                scaleX = 1f + ripple.value * 0.9f
                scaleY = scaleX
                alpha = (1f - ripple.value) * 0.35f
            }.background(color, CircleShape))
            Canvas(Modifier.matchParentSize().graphicsLayer { scaleX = pop.value; scaleY = pop.value }.background(color, CircleShape)) {
                val path = Path().apply {
                    moveTo(size.width * 0.3f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.66f)
                    lineTo(size.width * 0.71f, size.height * 0.38f)
                }
                val measure = PathMeasure().apply { setPath(path, false) }
                val drawn = Path().also { measure.getSegment(0f, measure.length * check.value, it, true) }
                drawPath(drawn, WalletColors.Surface, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        Column(
            Modifier.graphicsLayer { alpha = text.value; translationY = (1 - text.value) * 12.dp.toPx() },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, style = WalletType.SheetTitle.copy(fontSize = 22.sp))
            Text(subtitle, style = WalletType.Body.copy(fontWeight = FontWeight.SemiBold), color = WalletColors.Text2)
        }
    }
}
