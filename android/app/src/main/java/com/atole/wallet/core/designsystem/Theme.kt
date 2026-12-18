package com.atole.wallet.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

object WalletDimens {
    val CardHeight = 214.dp
    val CardMaxWidth = 342.dp
    const val CARD_WIDTH_FRACTION = 0.88f
    val HeroTop = 14.dp
    val ScreenPadding = 24.dp
    val PanelShape = RoundedCornerShape(20.dp)
    val TileShape = RoundedCornerShape(16.dp)
    val SwatchShape = RoundedCornerShape(8.dp)
    val CardShape = RoundedCornerShape(22.dp)
    val SheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
}

private val colors = lightColorScheme(
    primary = WalletColors.Ink,
    onPrimary = WalletColors.Surface,
    background = WalletColors.App,
    surface = WalletColors.Surface,
    onSurface = WalletColors.Ink,
    surfaceContainerLow = WalletColors.Surface,
)

private val typography = Typography().run {
    copy(
        bodyLarge = bodyLarge.copy(fontFamily = Jakarta),
        bodyMedium = bodyMedium.copy(fontFamily = Jakarta),
        labelLarge = labelLarge.copy(fontFamily = Jakarta),
    )
}

@Composable
fun WalletTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
