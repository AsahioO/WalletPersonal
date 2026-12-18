package com.atole.wallet.core.designsystem

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.atole.wallet.R

private fun jakarta(weight: Int) = Font(
    R.font.plus_jakarta_sans,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Jakarta = FontFamily((400..800 step 100).map(::jakarta))

val Inter = FontFamily(
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
)

private val base = TextStyle(fontFamily = Jakarta, color = WalletColors.Ink)

private fun style(size: Int, weight: FontWeight, spacing: Double = 0.0) =
    base.copy(fontSize = size.sp, fontWeight = weight, letterSpacing = spacing.em)

object WalletType {
    val Display = style(26, FontWeight.ExtraBold, -0.03).copy(lineHeight = 27.sp)
    val SheetTitle = style(20, FontWeight.ExtraBold, -0.02)
    val CardTitle = style(16, FontWeight.Bold, -0.02)
    val Body = style(14, FontWeight.SemiBold)
    val BodyBold = style(13, FontWeight.Bold)
    val Label = style(12, FontWeight.Bold)
    val Caption = style(11, FontWeight.Medium)
    val Eyebrow = style(12, FontWeight.Bold, 0.08)
    val Micro = style(10, FontWeight.Bold, 0.08)
    val Nano = style(9, FontWeight.Bold, 0.08)
}

fun TextStyle.numeric() = copy(fontFamily = Inter, fontFeatureSettings = "tnum")
