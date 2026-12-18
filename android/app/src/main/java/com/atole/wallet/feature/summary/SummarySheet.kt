package com.atole.wallet.feature.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.format.monthLabel
import com.atole.wallet.core.ui.Eyebrow
import com.atole.wallet.core.ui.WalletSheet
import com.atole.wallet.core.ui.pressable
import com.atole.wallet.data.db.AccountWithMovements
import com.atole.wallet.data.db.MonthlyFlow
import com.atole.wallet.data.seed.Category
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X

internal const val ANIMATION_DELAY = 150

@Composable
fun SummarySheet(
    data: List<AccountWithMovements>,
    flow: MonthlyFlow,
    expenseCategories: List<Category>,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) = WalletSheet(onDismiss) { close ->
    var confirmReset by remember { mutableStateOf(false) }
    val accounts = data.map { it.account }
    Header(close)
    SummaryHero(flow)
    Section(R.string.distribution) { Distribution(accounts) }
    Section(R.string.top_spending) { TopSpending(data.flatMap { it.movements }, expenseCategories) }
    val goals = accounts.filter { it.hasGoal }
    if (goals.isNotEmpty()) Section(R.string.goals) { Goals(goals) }
    Text(
        stringResource(R.string.reset_data),
        Modifier.align(Alignment.CenterHorizontally).pressable({ confirmReset = true }).padding(horizontal = 10.dp, vertical = 6.dp),
        style = WalletType.Caption.copy(fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline),
        color = WalletColors.Muted,
    )
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            text = { Text(stringResource(R.string.reset_confirm), style = WalletType.Body) },
            confirmButton = { TextButton({ confirmReset = false; onReset(); close() }) { Text(stringResource(R.string.reset), color = WalletColors.Red) } },
            dismissButton = { TextButton({ confirmReset = false }) { Text(stringResource(R.string.cancel)) } },
            containerColor = WalletColors.Surface,
        )
    }
}

@Composable
private fun Section(title: Int, content: @Composable () -> Unit) {
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Eyebrow(stringResource(title))
        content()
    }
}

@Composable
private fun Header(onClose: () -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Column {
            Text(stringResource(R.string.cd_summary), style = WalletType.SheetTitle)
            Text(stringResource(R.string.summary_subtitle, monthLabel()), style = WalletType.Label.copy(fontWeight = FontWeight.Normal), color = WalletColors.Muted)
        }
        val description = stringResource(R.string.close)
        Box(
            Modifier.size(32.dp).pressable(onClose, CircleShape).background(WalletColors.Segment, CircleShape).semantics { contentDescription = description },
            Alignment.Center,
        ) { Icon(Lucide.X, null, Modifier.size(16.dp), tint = WalletColors.Text2) }
    }
}
