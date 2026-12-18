package com.atole.wallet.feature.entry

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.ui.WalletSheet
import com.atole.wallet.core.ui.pressable
import com.atole.wallet.data.NewAccount
import com.atole.wallet.data.db.Account
import com.atole.wallet.data.seed.Categories
import com.atole.wallet.data.seed.Preset
import com.atole.wallet.feature.home.EntryInput
import com.atole.wallet.feature.home.EntryResult
import com.atole.wallet.feature.home.EntryType
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X

data class EntryDefaults(val type: EntryType, val accountIndex: Int, val newAccount: Boolean = false)

@Composable
fun EntrySheet(
    accounts: List<Account>,
    categories: Categories,
    presets: List<Preset>,
    defaults: EntryDefaults,
    onSave: suspend (EntryInput) -> EntryResult,
    onCreate: (NewAccount) -> Unit,
    onDismiss: () -> Unit,
) = WalletSheet(onDismiss) { close ->
    var tab by rememberSaveable { mutableIntStateOf(if (defaults.newAccount || accounts.isEmpty()) 1 else 0) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            if (accounts.isEmpty()) SheetTab(stringResource(R.string.empty_title), true) {}
            else listOf(R.string.tab_movement, R.string.tab_new_account).forEachIndexed { i, label ->
                SheetTab(stringResource(label), i == tab) { tab = i }
            }
        }
        Box(Modifier.size(38.dp).pressable(close, CircleShape).background(WalletColors.Segment, CircleShape), Alignment.Center) {
            Icon(Lucide.X, stringResource(R.string.close), Modifier.size(18.dp), tint = WalletColors.Text2)
        }
    }
    AnimatedContent(tab, transitionSpec = { fadeIn(Motion.decelerate(350)) togetherWith fadeOut(Motion.decelerate(150)) }, label = "entryTab") {
        if (it == 0) MovementForm(accounts, categories, defaults, onSave, onDone = close)
        else AccountForm(presets, onCreate)
    }
}

@Composable
private fun SheetTab(text: String, selected: Boolean, onClick: () -> Unit) {
    val color by animateColorAsState(if (selected) WalletColors.Ink else WalletColors.Muted, label = "tabText")
    val line by animateFloatAsState(if (selected) 1f else 0f, Motion.emphasized(400), label = "tabLine")
    Text(
        text,
        Modifier.selectable(selected, role = Role.Tab, onClick = onClick).padding(vertical = 8.dp).drawBehind {
            val width = size.width * line
            drawRoundRect(color, Offset((size.width - width) / 2, size.height + 2.dp.toPx()), Size(width, 2.5.dp.toPx()), CornerRadius(2.dp.toPx()))
        },
        style = WalletType.CardTitle.copy(fontSize = 18.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold),
        color = color,
    )
}
