package com.atole.wallet.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloatAsState
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType

fun Modifier.raised(shape: Shape, color: Color = WalletColors.Surface, elevation: Dp = 1.dp) = this
    .shadow(elevation, shape, ambientColor = WalletColors.Line, spotColor = WalletColors.Line)
    .background(color, shape)
    .border(1.dp, WalletColors.Line, shape)

/** Clic con ripple y encogimiento al presionar, como `:active { scale(.95) }` en la web. */
fun Modifier.pressable(onClick: () -> Unit, shape: Shape? = null, role: Role = Role.Button): Modifier =
    composed {
        val source = remember { MutableInteractionSource() }
        val pressed by source.collectIsPressedAsState()
        val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "press")
        scale(scale).let { if (shape != null) it.clip(shape) else it }
            .clickable(source, ripple(), role = role, onClick = onClick)
    }

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.raised(WalletDimens.PanelShape).padding(14.dp), content = content)
}

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(), modifier, style = WalletType.Eyebrow, color = WalletColors.Muted)
}

@Composable
fun Pill(text: String, modifier: Modifier = Modifier, color: Color = WalletColors.Surface2) {
    Text(
        text,
        modifier.background(color, CircleShape).padding(horizontal = 10.dp, vertical = 2.dp),
        style = WalletType.Caption,
        color = WalletColors.Text2,
    )
}

@Composable
fun Dot(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(8.dp).background(color, CircleShape))
}
