package com.atole.wallet.feature.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.designsystem.numeric
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.Eyebrow
import com.atole.wallet.core.ui.Meter
import com.atole.wallet.core.ui.MovementRow
import com.atole.wallet.core.ui.Panel
import com.atole.wallet.core.ui.Pill
import com.atole.wallet.core.ui.animatedFraction
import com.atole.wallet.core.ui.pressable
import com.atole.wallet.core.ui.progressText
import com.atole.wallet.core.ui.tracksTarget
import com.atole.wallet.core.ui.raised
import com.atole.wallet.data.AccountKind
import com.atole.wallet.data.db.Account
import com.atole.wallet.data.db.AccountWithMovements
import com.composables.icons.lucide.ArrowDown
import com.composables.icons.lucide.ArrowUp
import com.composables.icons.lucide.ChartPie
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette

data class DetailActions(val onExpense: () -> Unit, val onIncome: () -> Unit, val onSummary: () -> Unit, val onCustomize: () -> Unit)

@Composable
fun AccountDetail(visible: Boolean, data: AccountWithMovements?, actions: DetailActions, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible && data != null,
        modifier = modifier,
        enter = fadeIn(Motion.decelerate(500, 80)) + slideInVertically(Motion.decelerate(500, 80)) { it / 12 },
        exit = fadeOut(Motion.decelerate(240)) + slideOutVertically(Motion.decelerate(240)) { it / 16 },
    ) {
        data ?: return@AnimatedVisibility
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = WalletDimens.ScreenPadding, end = WalletDimens.ScreenPadding, top = WalletDimens.CardHeight + 30.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (data.account.tracksTarget) ProgressPanel(data.account)
            QuickActions(actions)
            Panel {
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Eyebrow(stringResource(R.string.recent_movements))
                    Pill(pluralStringResource(R.plurals.tx_count, data.movements.size, data.movements.size))
                }
                if (data.movements.isEmpty()) {
                    Text(stringResource(R.string.tx_empty), Modifier.fillMaxWidth().padding(vertical = 8.dp), style = WalletType.Label, color = WalletColors.Muted, textAlign = TextAlign.Center)
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    data.movements.forEach { MovementRow(it) }
                }
            }
        }
    }
}

@Composable
private fun ProgressPanel(account: Account) {
    val pct = Money.percentOf(account.balance, account.target)
    val budget = account.kind == AccountKind.BUDGET
    Panel {
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), Arrangement.SpaceBetween) {
            val label = if (budget) stringResource(R.string.progress_budget)
            else stringResource(R.string.progress_of, stringResource(account.kind.label).lowercase())
            Text(label, style = WalletType.Label)
            Text("$pct%", style = WalletType.Label.numeric().copy(fontWeight = FontWeight.ExtraBold))
        }
        Meter(animatedFraction(pct / 100f))
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), Arrangement.SpaceBetween) {
            val current = account.progressText().takeIf { account.hasGoal } ?: stringResource(R.string.progress_current, Money.format(account.balance, false))
            Text(current, style = WalletType.Caption, color = WalletColors.Muted)
            val limit = Money.format(account.target, false)
            Text(
                stringResource(if (budget) R.string.progress_limit else R.string.progress_goal, limit),
                style = WalletType.Caption.copy(fontWeight = FontWeight.SemiBold), color = WalletColors.Text2,
            )
        }
    }
}

@Composable
private fun QuickActions(actions: DetailActions) {
    Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        QuickButton(Lucide.ArrowDown, stringResource(R.string.quick_expense), actions.onExpense, dark = true)
        QuickButton(Lucide.ArrowUp, stringResource(R.string.quick_income), actions.onIncome, tint = WalletColors.Green)
        QuickButton(Lucide.ChartPie, stringResource(R.string.quick_summary), actions.onSummary)
        QuickButton(Lucide.Palette, stringResource(R.string.quick_customize), actions.onCustomize)
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.QuickButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    dark: Boolean = false,
    tint: Color = if (dark) WalletColors.Surface else WalletColors.Ink,
) {
    val shape = WalletDimens.TileShape
    Column(
        Modifier.weight(1f).pressable(onClick, shape)
            .then(if (dark) Modifier.background(WalletColors.Ink, shape) else Modifier.raised(shape))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = tint)
        Text(label, style = WalletType.Label.copy(fontWeight = FontWeight.SemiBold), color = if (dark) WalletColors.Surface else WalletColors.Ink)
    }
}
