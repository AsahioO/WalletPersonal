package com.atole.wallet.feature.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.designsystem.WalletDimens
import com.atole.wallet.core.designsystem.WalletType
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.Segmented
import com.atole.wallet.core.ui.SegmentedStyle
import com.atole.wallet.data.AccountKind
import com.atole.wallet.data.NewAccount
import com.atole.wallet.data.seed.Category
import com.atole.wallet.data.seed.Preset
import com.atole.wallet.feature.customize.Action
import com.atole.wallet.feature.customize.cardPalettes
import com.atole.wallet.feature.customize.newSeed
import com.atole.wallet.feature.home.carousel.WalletCard
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Shuffle

private const val NAME_MAX = 24

/** Crea una cuenta desde una plantilla; las metas piden cuánto ya tienes y cuánto quieres juntar. */
@Composable
fun AccountForm(presets: List<Preset>, onCreate: (NewAccount) -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val preset = presets[index]
    var name by rememberSaveable { mutableStateOf(preset.name) }
    var amounts by rememberSaveable { mutableStateOf(listOf("", "")) }
    var field by rememberSaveable { mutableIntStateOf(0) }
    var style by remember { mutableStateOf(preset.style) }
    val palettes = cardPalettes()
    val haptics = LocalHapticFeedback.current
    val focus = LocalFocusManager.current

    val goal = preset.kind.isGoal
    val budget = preset.kind == AccountKind.BUDGET
    val first = Money.parse(amounts[0]) ?: 0
    val target = when {
        budget -> first
        goal -> Money.parse(amounts[1]) ?: 0
        else -> 0
    }
    val draft = NewAccount(name.trim(), preset.kind, first, target, style)
    val missing = when {
        draft.name.isEmpty() -> R.string.create_need_name
        budget && first == 0L -> R.string.create_need_limit
        else -> null
    }
    val hint = when {
        budget -> R.string.field_limit
        goal && field == 1 -> R.string.field_target
        goal -> R.string.field_have
        else -> R.string.field_balance
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.fillMaxWidth(), Alignment.Center) {
            WalletCard(
                draft.toAccount("", 0), parallax = 0f,
                Modifier.widthIn(max = WalletDimens.CardMaxWidth).fillMaxWidth().height(WalletDimens.CardHeight),
            )
        }
        CategoryChips(presets.map { Category(it.name, it.icon) }, index, WalletColors.Ink) { i ->
            index = i
            name = presets[i].name
            style = presets[i].style
            amounts = listOf("", "")
            field = 0
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
        Text(preset.description, style = WalletType.Caption, color = WalletColors.Muted)
        ConceptField(name, { name = it.take(NAME_MAX) }, { focus.clearFocus() }, stringResource(R.string.account_name_hint))
        if (goal) Segmented(
            listOf(stringResource(R.string.field_have), stringResource(R.string.field_target)), field,
            { field = it; haptics.performHapticFeedback(HapticFeedbackType.SegmentTick) },
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 260.dp), style = SegmentedStyle.Ink,
        )
        AmountDisplay(amounts[field], WalletColors.Ink, stringResource(hint), error = false)
        Keypad(
            onKey = { key ->
                focus.clearFocus()
                val next = amounts[field].press(key)
                if (next == null) haptics.performHapticFeedback(HapticFeedbackType.Reject)
                else {
                    amounts = amounts.toMutableList().also { it[field] = next }
                    haptics.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                }
            },
            onClear = { amounts = amounts.toMutableList().also { it[field] = "" } },
        )
        Action(Lucide.Shuffle, stringResource(R.string.customize_surprise)) {
            val palette = palettes.random()
            style = style.copy(color = palette.color, accent = palette.accent, seed = newSeed())
        }
        SaveButton(stringResource(missing ?: R.string.create_account), WalletColors.Ink, enabled = missing == null) {
            if (missing != null) return@SaveButton
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            onCreate(draft)
        }
    }
}
