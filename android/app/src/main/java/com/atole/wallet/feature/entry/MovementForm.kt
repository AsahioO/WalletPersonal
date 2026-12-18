package com.atole.wallet.feature.entry

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.format.Money
import com.atole.wallet.core.ui.Segmented
import com.atole.wallet.data.db.Account
import com.atole.wallet.data.seed.Categories
import com.atole.wallet.feature.home.EntryInput
import com.atole.wallet.feature.home.EntryResult
import com.atole.wallet.feature.home.EntryType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CONCEPT_MAX = 40
private const val SAVED_HOLD_MS = 1300L

@Composable
fun MovementForm(
    accounts: List<Account>,
    categories: Categories,
    defaults: EntryDefaults,
    onSave: suspend (EntryInput) -> EntryResult,
    onDone: () -> Unit,
) {
    var type by rememberSaveable { mutableStateOf(defaults.type) }
    var amount by rememberSaveable { mutableStateOf("") }
    var concept by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableIntStateOf(-1) }
    var accountIndex by rememberSaveable { mutableIntStateOf(defaults.accountIndex) }
    var error by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf<EntryResult.Saved?>(null) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val focus = LocalFocusManager.current

    val expense = type == EntryType.EXPENSE
    val accent = if (expense) WalletColors.Ink else WalletColors.Green
    val chips = if (expense) categories.expense else categories.income
    val cents = Money.parse(amount)
    val account = accounts.getOrNull(accountIndex)
    val fallback = stringResource(if (expense) R.string.concept_fallback_expense else R.string.concept_fallback_income)
    val balance = account?.let { Money.format(it.balance) }.orEmpty()
    val hint = stringResource(
        when {
            error -> R.string.msg_insufficient; expense -> R.string.entry_available; else -> R.string.entry_deposit
        },
        account?.name.orEmpty(), balance,
    )

    fun reject() = scope.launch {
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        shake.snapTo(-12f)
        shake.animateTo(0f, spring(dampingRatio = 0.2f, stiffness = Spring.StiffnessHigh))
    }

    val submit: () -> Unit = submit@{
        if (saved != null) return@submit
        if (cents == null) {
            reject(); return@submit
        }
        focus.clearFocus()
        scope.launch {
            when (val result = onSave(
                EntryInput(
                    type,
                    amount,
                    concept.ifBlank { fallback },
                    accountIndex,
                    chips.getOrNull(category)?.icon
                )
            )) {
                is EntryResult.Saved -> {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    saved = result
                    delay(SAVED_HOLD_MS)
                    onDone()
                }

                is EntryResult.Insufficient -> {
                    error = true; reject()
                }

                EntryResult.Invalid -> reject()
            }
        }
    }

    val formAlpha by animateFloatAsState(if (saved != null) 0f else 1f, tween(200), label = "form")
    Box {
        Column(Modifier.graphicsLayer { alpha = formAlpha }, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Segmented(
                listOf(stringResource(R.string.type_expense), stringResource(R.string.type_income)), type.ordinal,
                {
                    type = EntryType.entries[it]; category = -1; error = false; haptics.performHapticFeedback(
                    HapticFeedbackType.SegmentTick
                )
                },
                Modifier.align(Alignment.CenterHorizontally).width(232.dp),
            )
            AmountDisplay(amount, accent, hint, error, Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) })
            ConceptField(concept, onChange = { text ->
                concept = text.take(CONCEPT_MAX)
                category = chips.indexOfFirst { it.label == concept }
            }, onDone = { focus.clearFocus() })
            CategoryChips(chips, category, accent) { i ->
                category = i
                concept = chips[i].label
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
            AccountCards(accounts, accountIndex) { accountIndex = it; error = false }
            Keypad(
                onKey = { key ->
                    focus.clearFocus()
                    val next = amount.press(key)
                    if (next == null) reject() else {
                        amount = next; error = false; haptics.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                    }
                },
                onClear = { amount = ""; error = false; haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
            )
            SaveButton(
                cents?.let {
                    stringResource(
                        if (expense) R.string.save_expense else R.string.save_income,
                        Money.format(it)
                    )
                }
                    ?: stringResource(R.string.save_empty),
                accent, enabled = cents != null, onClick = submit,
            )
        }
        AnimatedVisibility(saved != null, Modifier.matchParentSize(), enter = fadeIn(tween(180))) {
            saved?.let {
                SavedBadge(
                    stringResource(if (it.type == EntryType.INCOME) R.string.saved_income else R.string.saved_expense),
                    stringResource(R.string.saved_subtitle, Money.format(it.amount), concept.ifBlank { fallback }),
                    accent,
                )
            }
        }
    }
}
