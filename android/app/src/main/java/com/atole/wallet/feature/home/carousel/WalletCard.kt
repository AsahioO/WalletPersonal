package com.atole.wallet.feature.home.carousel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.designsystem.numeric
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.CardBackground
import com.atole.wallet.core.ui.badgeText
import com.atole.wallet.core.ui.progressText
import com.atole.wallet.core.ui.tracksTarget
import com.atole.wallet.core.ui.isDark
import com.atole.wallet.core.ui.animatedLong
import com.atole.wallet.data.db.Account

private data class CardInk(val ink: Color, val muted: Color, val badge: Color, val chip: Color)

private val LightInk = CardInk(WalletColors.CardInk, WalletColors.CardInk.copy(alpha = 0.56f), Color(0x17000000), Color(0x5CFFFFFF))
private val DarkInk = CardInk(Color.White, Color.White.copy(alpha = 0.72f), Color(0x29FFFFFF), Color(0x24FFFFFF))

@Composable
fun WalletCard(account: Account, parallax: Float, modifier: Modifier = Modifier) {
    val ink = if (account.style.isDark) DarkInk else LightInk
    Box(modifier.clip(WalletDimens.CardShape)) {
        CardBackground(account.style, Modifier.fillMaxSize(), parallax)
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(
                    buildAnnotatedString {
                        append(account.title)
                        withStyle(SpanStyle(color = ink.muted, fontWeight = FontWeight.Medium)) { append(" ${account.titleLight}") }
                    },
                    Modifier.weight(1f, fill = false), style = WalletType.CardTitle, color = ink.ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                account.badgeText()?.let { CardTag(it, ink.badge, ink.ink) }
            }
            KindChip(account, ink, Modifier.align(Alignment.End).offset(y = 14.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Bottom) {
                CardAmount(account.balance, ink)
                account.progressText()?.let {
                    Text(
                        it, Modifier.widthIn(max = 122.dp).padding(bottom = 2.dp),
                        style = WalletType.Caption.copy(fontWeight = FontWeight.SemiBold), color = ink.muted,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CardTag(text: String, background: Color, color: Color) {
    Text(
        text,
        Modifier.background(background, CircleShape).padding(horizontal = 8.dp, vertical = 2.dp),
        style = WalletType.Micro.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.01).sp), color = color,
    )
}

@Composable
private fun KindChip(account: Account, ink: CardInk, modifier: Modifier) {
    Row(
        modifier.background(ink.chip, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(stringResource(account.kind.label).uppercase(), style = WalletType.Micro.copy(letterSpacing = 0.6.sp), color = ink.ink)
        if (account.tracksTarget) Text(
            "${Money.percentOf(account.balance, account.target)}%",
            style = WalletType.Micro.numeric().copy(fontWeight = FontWeight.ExtraBold), color = ink.ink,
        )
    }
}

@Composable
private fun CardAmount(balance: Long, ink: CardInk) {
    val (int, dec) = Money.split(animatedLong(balance, durationMillis = 700))
    val number = WalletType.CardTitle.numeric().copy(letterSpacing = (-0.03).sp)
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium, color = ink.muted)) { append(Money.symbol) }
            withStyle(SpanStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold)) { append(int) }
            withStyle(SpanStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ink.muted)) { append(dec) }
        },
        style = number, color = ink.ink,
    )
}
