package com.atole.wallet.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.designsystem.numeric
import com.atole.wallet.core.format.DateLabel
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.format.dateLabel
import com.atole.wallet.data.MovementIcon
import com.atole.wallet.data.db.Movement
import com.composables.icons.lucide.CreditCard
import com.composables.icons.lucide.Lucide

@Composable
fun MovementRow(movement: Movement, modifier: Modifier = Modifier) {
    val income = movement.amount >= 0
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(movement.icon)
        Column(Modifier.weight(1f)) {
            Text(movement.merchant, style = WalletType.BodyBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (movement.sourceKey != null) Icon(Lucide.CreditCard, stringResource(R.string.cd_auto_movement), Modifier.size(11.dp), tint = WalletColors.Muted)
                Text(dateText(movement.epochMillis), style = WalletType.Caption, color = WalletColors.Muted)
            }
        }
        Text(
            Money.signed(movement.amount),
            style = WalletType.BodyBold.numeric(),
            color = if (income) WalletColors.Green else WalletColors.Ink,
        )
    }
}

@Composable
fun IconTile(icon: MovementIcon) {
    Box(Modifier.size(36.dp).background(WalletColors.Surface2, RoundedCornerShape(12.dp)), Alignment.Center) {
        Icon(icon.vector, null, Modifier.size(18.dp), tint = WalletColors.Ink)
    }
}

@Composable
private fun dateText(epochMillis: Long): String = when (val label = dateLabel(epochMillis)) {
    DateLabel.JustNow -> stringResource(R.string.date_now)
    is DateLabel.Today -> stringResource(R.string.date_today, label.time)
    is DateLabel.Yesterday -> stringResource(R.string.date_yesterday, label.time)
    is DateLabel.Day -> label.text
}
