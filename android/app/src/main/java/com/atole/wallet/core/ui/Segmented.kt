package com.atole.wallet.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType

data class SegmentedStyle(
    val track: Color,
    val inset: Dp,
    val radius: Dp,
    val height: Dp,
    val indicator: (Int) -> Color,
    val selectedText: Color,
    val text: Color,
) {
    companion object {
        val Type = SegmentedStyle(
            WalletColors.Segment, 3.dp, 17.dp, 40.dp,
            { if (it == 0) WalletColors.Ink else WalletColors.Green },
            WalletColors.Surface, WalletColors.Text2,
        )
        val Ink = Type.copy(indicator = { WalletColors.Ink })
    }
}

@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: SegmentedStyle = SegmentedStyle.Type,
) {
    val outer = RoundedCornerShape(style.radius + style.inset)
    BoxWithConstraints(modifier.fillMaxWidth().height(style.height).background(style.track, outer).padding(style.inset)) {
        val segment = maxWidth / options.size
        val offset by animateDpAsState(segment * selected, Motion.emphasized(400), label = "segment")
        val color by animateColorAsState(style.indicator(selected), label = "indicator")
        Box(Modifier.offset(x = offset).width(segment).fillMaxHeight().raised(RoundedCornerShape(style.radius), color, elevation = 0.dp))
        Row {
            options.forEachIndexed { i, label ->
                val textColor by animateColorAsState(if (i == selected) style.selectedText else style.text, label = "text")
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .selectable(i == selected, role = Role.Tab, onClick = { onSelect(i) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = WalletType.Label, color = textColor, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
