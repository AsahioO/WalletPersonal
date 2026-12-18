package com.atole.wallet.feature.entry

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import com.composables.icons.lucide.Delete
import com.composables.icons.lucide.Lucide
import kotlinx.coroutines.launch

private val KeyShape = RoundedCornerShape(18.dp)

@Composable
fun Keypad(onKey: (Key) -> Unit, onClear: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Key.entries.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { key ->
                    KeyButton(key, { onKey(key) }, if (key == Key.BACK) onClear else null, Modifier.weight(1f))
                }
            }
        }
    }
}

/** Tecla con "pulso": se encoge y destella al tocarla, y rebota con resorte al soltar. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KeyButton(key: Key, onClick: () -> Unit, onLongClick: (() -> Unit)?, modifier: Modifier) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val hold by animateFloatAsState(if (pressed) 1f else 0f, tween(90), label = "hold")
    val pulse = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val description = key.char?.toString() ?: stringResource(R.string.key_delete)

    Box(
        modifier.height(56.dp)
            .graphicsLayer {
                val squeeze = maxOf(hold, pulse.value)
                scaleX = 1f - 0.1f * squeeze
                scaleY = scaleX
            }
            .background(WalletColors.Surface3.copy(alpha = maxOf(hold, pulse.value).coerceIn(0f, 1f)), KeyShape)
            .combinedClickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onClickLabel = description,
                onLongClick = onLongClick,
            ) {
                scope.launch {
                    pulse.snapTo(1f)
                    pulse.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = 380f))
                }
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (key.char != null) Text(key.char.toString(), style = WalletType.Display.copy(fontSize = 28.sp, lineHeight = 28.sp))
        else Icon(Lucide.Delete, description, tint = WalletColors.Ink)
    }
}
