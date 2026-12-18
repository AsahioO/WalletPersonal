package com.atole.wallet.feature.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.designsystem.numeric
import com.atole.wallet.core.designsystem.toColor
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.Dot
import com.atole.wallet.core.ui.Meter
import com.atole.wallet.core.ui.animatedFraction
import com.atole.wallet.data.db.Account

@Composable
internal fun Goals(goals: List<Account>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { goals.forEach { GoalRow(it) } }
}

@Composable
private fun GoalRow(account: Account) {
    val progress = Money.percentOf(account.balance, account.target)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            Dot(account.style.color.toColor())
            Text(account.name, Modifier.weight(1f), style = WalletType.Label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                buildAnnotatedString {
                    append(Money.format(account.balance, decimals = false))
                    withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = WalletColors.Muted)) {
                        append(" ${stringResource(R.string.goal_of, Money.format(account.target, decimals = false))}")
                    }
                },
                style = WalletType.Label.numeric(),
            )
        }
        Meter(animatedFraction(progress / 100f), track = WalletColors.Segment, height = 4.dp)
    }
}
