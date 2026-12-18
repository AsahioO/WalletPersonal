package com.atole.wallet.feature.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.designsystem.numeric
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.Dot
import com.atole.wallet.core.ui.animatedFraction
import com.atole.wallet.core.ui.animatedLong
import com.atole.wallet.data.db.MonthlyFlow

private val SoftInk = WalletColors.Surface.copy(alpha = 0.6f)

@Composable
internal fun SummaryHero(flow: MonthlyFlow) {
    val net = flow.income - flow.expense
    Column(
        Modifier.fillMaxWidth().background(WalletColors.Ink, WalletDimens.PanelShape).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Text(stringResource(R.string.net_savings), style = WalletType.Caption, color = SoftInk)
            Text(
                Money.signed(animatedLong(net, from = 0, delayMillis = ANIMATION_DELAY), decimals = false),
                style = WalletType.Display.numeric().copy(fontSize = 32.sp, lineHeight = 36.sp), color = WalletColors.Surface,
            )
        }
        SplitBar(flow)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Figure(stringResource(R.string.kpi_income), WalletColors.GreenSoft, flow.income, Alignment.Start)
            Figure(stringResource(R.string.kpi_expense), WalletColors.Red, flow.expense, Alignment.End)
        }
    }
}

@Composable
private fun SplitBar(flow: MonthlyFlow) {
    val total = flow.income + flow.expense
    val incomeShare = animatedFraction(if (total > 0) flow.income.toFloat() / total else 0f)
    Row(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(WalletColors.Surface.copy(alpha = 0.12f))) {
        if (total <= 0) return@Row
        Box(Modifier.fillMaxHeight().weight(incomeShare.coerceAtLeast(0.001f)).clip(CircleShape).background(WalletColors.GreenSoft))
        Box(Modifier.width(3.dp))
        Box(Modifier.fillMaxHeight().weight((1 - incomeShare).coerceAtLeast(0.001f)).clip(CircleShape).background(WalletColors.Red))
    }
}

@Composable
private fun Figure(label: String, color: Color, cents: Long, align: Alignment.Horizontal) {
    Column(horizontalAlignment = align) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Dot(color)
            Text(label, style = WalletType.Caption.copy(fontWeight = FontWeight.SemiBold), color = SoftInk)
        }
        Text(
            Money.format(animatedLong(cents, from = 0, delayMillis = ANIMATION_DELAY), decimals = false),
            style = WalletType.CardTitle.numeric(), color = WalletColors.Surface,
        )
    }
}
