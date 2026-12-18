package com.atole.wallet.feature.entry

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.format.Money

private const val SHRINK_AFTER = 8

/** Monto héroe: cada dígito nuevo entra con un pequeño salto desde abajo. */
@Composable
fun AmountDisplay(amount: String, color: Color, hint: String, error: Boolean, modifier: Modifier = Modifier) {
    val tint by animateColorAsState(color, label = "amountTint")
    val size by animateFloatAsState(if (amount.length > SHRINK_AFTER) 46f else 60f, label = "amountSize")
    val digits = WalletType.Display.copy(fontSize = size.sp, lineHeight = size.sp, letterSpacing = (-0.04).em)
    val dot = amount.indexOf('.')
    val intLength = if (dot >= 0) dot else amount.length

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.animateContentSize(spring(stiffness = 700f)), verticalAlignment = Alignment.CenterVertically) {
            Text(Money.symbol, Modifier.padding(end = 2.dp), style = WalletType.SheetTitle.copy(fontSize = 28.sp), color = tint.copy(alpha = 0.45f))
            if (amount.isEmpty()) Text("0", style = digits, color = WalletColors.Muted2.copy(alpha = 0.6f))
            amount.forEachIndexed { i, c ->
                key(i) {
                    val comma = i in 1 until intLength && (intLength - i) % 3 == 0
                    Glyph(c, comma, digits, if (dot in 0 until i) tint.copy(alpha = 0.4f) else tint)
                }
            }
            Caret(tint, size)
        }
        val hintColor by animateColorAsState(if (error) WalletColors.Red else WalletColors.Muted, label = "hint")
        Text(hint, style = WalletType.Body.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = hintColor)
    }
}

@Composable
private fun Glyph(char: Char, comma: Boolean, style: TextStyle, color: Color) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 520f)) }
    Row {
        AnimatedVisibility(comma, enter = fadeIn() + expandHorizontally()) { Text(",", style = style, color = color) }
        Text(
            char.toString(),
            Modifier.graphicsLayer {
                val p = enter.value
                alpha = p.coerceIn(0f, 1f)
                translationY = (1 - p) * 22.dp.toPx()
                scaleX = 0.6f + 0.4f * p
                scaleY = scaleX
                transformOrigin = TransformOrigin(0.5f, 1f)
            },
            style = style,
            color = color,
        )
    }
}

@Composable
private fun Caret(color: Color, height: Float) {
    val blink by rememberInfiniteTransition(label = "caret").animateFloat(
        1f, 0f,
        infiniteRepeatable(keyframes { durationMillis = 1000; 1f at 480; 0f at 520; 0f at 960 }),
        label = "blink",
    )
    Box(Modifier.padding(start = 4.dp).size(3.dp, (height * 0.8f).dp).graphicsLayer { alpha = blink }.background(color, CircleShape))
}
