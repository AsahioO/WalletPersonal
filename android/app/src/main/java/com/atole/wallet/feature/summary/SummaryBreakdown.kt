package com.atole.wallet.feature.summary

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.designsystem.numeric
import com.atole.wallet.core.designsystem.toColor
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.format.isThisMonth
import com.atole.wallet.core.ui.Dot
import com.atole.wallet.core.ui.IconTile
import com.atole.wallet.core.ui.animatedFraction
import com.atole.wallet.core.ui.pressable
import com.atole.wallet.data.db.Account
import com.atole.wallet.data.db.Movement
import com.atole.wallet.data.seed.Category

private const val TOP_ACCOUNTS = 5
private const val TOP_SPENDING = 3
private const val COMPACT_LEGEND = 3

private data class Slice(val name: String, val color: Color, val cents: Long)

@Composable
internal fun Distribution(accounts: List<Account>) {
    val positive = accounts.filter { it.balance > 0 }.sortedByDescending { it.balance }
    val total = positive.sumOf { it.balance }.coerceAtLeast(1)
    val slices = positive.take(TOP_ACCOUNTS).map { Slice(it.name, it.style.color.toColor(), it.balance) } +
        listOfNotNull(positive.drop(TOP_ACCOUNTS).sumOf { it.balance }.takeIf { it > 0 }
            ?.let { Slice(stringResource(R.string.distribution_others), WalletColors.Muted2, it) })
    var selected by remember { mutableStateOf<String?>(null) }
    Row(Modifier.fillMaxWidth(animatedFraction(1f)).height(14.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        slices.forEach { slice ->
            val alpha by animateFloatAsState(if (selected == null || selected == slice.name) 1f else 0.25f, label = "slice")
            Box(Modifier.weight(slice.cents.toFloat()).fillMaxHeight().alpha(alpha).clip(CircleShape).background(slice.color))
        }
    }
    val columns = if (slices.size <= COMPACT_LEGEND) 1 else 2
    Column {
        slices.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { slice ->
                    val faded = selected != null && selected != slice.name
                    LegendItem(slice, Money.percentOf(slice.cents, total), faded) { selected = slice.name.takeIf { it != selected } }
                }
                if (row.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RowScope.LegendItem(slice: Slice, share: Int, faded: Boolean, onClick: () -> Unit) {
    val alpha by animateFloatAsState(if (faded) 0.35f else 1f, label = "legend")
    Row(
        Modifier.weight(1f).alpha(alpha).pressable(onClick).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Dot(slice.color)
        Text(slice.name, Modifier.weight(1f), style = WalletType.Label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("$share%", style = WalletType.Label.numeric(), color = WalletColors.Muted)
    }
}

@Composable
internal fun TopSpending(movements: List<Movement>, categories: List<Category>) {
    val groups = movements.filter { it.amount < 0 && isThisMonth(it.epochMillis) }.groupBy { it.icon }
    val total = groups.values.sumOf { group -> -group.sumOf { it.amount } }
    if (total == 0L) {
        Text(stringResource(R.string.spending_empty), style = WalletType.Body, color = WalletColors.Muted)
        return
    }
    groups.entries.map { (icon, group) -> Triple(icon, group, -group.sumOf { it.amount }) }
        .sortedByDescending { it.third }.take(TOP_SPENDING).forEach { (icon, group, cents) ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconTile(icon)
                Column(Modifier.weight(1f)) {
                    Text(categories.find { it.icon == icon }?.label ?: group.first().merchant, style = WalletType.BodyBold)
                    Text(stringResource(R.string.spending_share, Money.percentOf(cents, total)), style = WalletType.Caption, color = WalletColors.Muted)
                }
                Text(Money.format(cents, decimals = false), style = WalletType.BodyBold.numeric())
            }
        }
}
