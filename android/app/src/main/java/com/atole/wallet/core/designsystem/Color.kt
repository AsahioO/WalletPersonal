package com.atole.wallet.core.designsystem

import androidx.compose.ui.graphics.Color

object WalletColors {
    val App = Color(0xFFF6F6F7)
    val Surface = Color(0xFFFFFFFF)
    val Surface2 = Color(0xFFF4F5F7)
    val Surface3 = Color(0xFFECEEF2)
    val Field = Color(0xFFF6F6F8)
    val Segment = Color(0xFFF2F3F6)
    val Ink = Color(0xFF111214)
    val CardInk = Color(0xFF141517)
    val Text2 = Color(0xFF525660)
    val Muted = Color(0xFF8E939D)
    val Muted2 = Color(0xFFA1A5AE)
    val Line = Color(0x0F000000)
    val Handle = Color(0xFFD8DCE3)
    val DockBorder = Color(0xFFC7CBD2)
    val Green = Color(0xFF059669)
    val GreenSoft = Color(0xFF10B981)
    val Mint = Color(0xFF6EE7B7)
    val Red = Color(0xFFEB4A24)
    val Scrim = Color(0x66000000)
}

fun String.toColor(): Color = Color(android.graphics.Color.parseColor(this))
