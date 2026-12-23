package com.atole.wallet.feature.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atole.wallet.R
import com.atole.wallet.core.designsystem.Motion
import com.atole.wallet.core.designsystem.WalletColors
import com.atole.wallet.core.format.Money
import com.atole.wallet.data.AccountKind
import com.atole.wallet.feature.customize.CustomizeSheet
import com.atole.wallet.feature.detail.AccountDetail
import com.atole.wallet.feature.detail.DetailActions
import com.atole.wallet.feature.entry.EntryDefaults
import com.atole.wallet.feature.entry.EntrySheet
import com.atole.wallet.feature.home.carousel.VerticalCarousel
import com.atole.wallet.feature.home.carousel.rememberCarouselState
import com.atole.wallet.feature.summary.SummarySheet
import com.atole.wallet.feature.update.UpdateSheet
import kotlinx.coroutines.launch

private enum class Sheet { ENTRY, SUMMARY, CUSTOMIZE }

@Composable
fun HomeScreen(vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory)) {
    val state by vm.state.collectAsStateWithLifecycle()
    val carousel = rememberCarouselState()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    var sheet by remember { mutableStateOf<Sheet?>(null) }
    var entryDefaults by remember { mutableStateOf(EntryDefaults(EntryType.EXPENSE, 0)) }
    var lastVisited by remember { mutableStateOf<String?>(null) }
    val accounts = state.accounts.map { it.account }

    LaunchedEffect(carousel) {
        var previous: Int? = null
        snapshotFlow { carousel.active }.collect { active ->
            previous?.let { lastVisited = accounts.getOrNull(it)?.id }
            previous = active
        }
    }

    fun toast(message: String, undo: (() -> Unit)? = null) = scope.launch {
        snackbar.currentSnackbarData?.dismiss()
        snackbar.show(message, resources.getString(if (undo != null) R.string.undo else R.string.ok), undo)
    }

    fun toggleDetail(i: Int) = scope.launch {
        if (carousel.isOpen) carousel.collapse() else if (accounts.isNotEmpty()) carousel.expand(i)
    }

    fun openEntry(type: EntryType, index: Int, newAccount: Boolean = false) {
        entryDefaults = EntryDefaults(type, index, newAccount)
        sheet = Sheet.ENTRY
    }

    LaunchedEffect(state.loaded) {
        if (state.loaded && accounts.isEmpty()) openEntry(EntryType.EXPENSE, 0, newAccount = true)
    }

    fun goHome() {
        val main = accounts.indexOfFirst { it.kind == AccountKind.ACCOUNT }.coerceAtLeast(0)
        val back = accounts.indexOfFirst { it.id == lastVisited }
        when {
            carousel.active != main -> scope.launch { carousel.animateToIndex(main, 700) }
            back >= 0 && back != main -> scope.launch { carousel.animateToIndex(back, 700) }
            else -> toast(resources.getString(R.string.msg_already_home))
        }
    }

    BackHandler(carousel.isOpen) { scope.launch { carousel.collapse() } }

    Box(Modifier.fillMaxSize().background(WalletColors.App)) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            TopBar(state.netWorth, carousel.isOpen, onNetWorth = { sheet = Sheet.SUMMARY }, onToggle = { toggleDetail(carousel.active) })
            Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                if (state.loaded) VerticalCarousel(accounts, carousel, onSelect = ::toggleDetail, modifier = Modifier.fillMaxSize())
                if (state.loaded && accounts.isEmpty()) EmptyState(Modifier.align(Alignment.Center)) {
                    openEntry(EntryType.EXPENSE, 0, newAccount = true)
                }
                AccountDetail(
                    visible = carousel.isOpen,
                    data = carousel.expanded?.let(state.accounts::getOrNull),
                    actions = DetailActions(
                        onExpense = { openEntry(EntryType.EXPENSE, carousel.expanded ?: carousel.active) },
                        onIncome = { openEntry(EntryType.INCOME, carousel.expanded ?: carousel.active) },
                        onSummary = { sheet = Sheet.SUMMARY },
                        onCustomize = { sheet = Sheet.CUSTOMIZE },
                    ),
                )
            }
            val hidden by animateFloatAsState(if (carousel.isOpen) 1f else 0f, Motion.decelerate(), label = "dock")
            Dock(
                onSummary = { sheet = Sheet.SUMMARY },
                onAdd = { openEntry(EntryType.EXPENSE, carousel.active) },
                onHome = ::goHome,
                modifier = Modifier.graphicsLayer {
                    translationY = hidden * 90.dp.toPx()
                    alpha = 1 - hidden
                },
            )
        }
        WalletSnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).systemBarsPadding().padding(bottom = 100.dp))
    }

    when (sheet) {
        Sheet.ENTRY -> EntrySheet(
            accounts, vm.categories, vm.presets, entryDefaults,
            onSave = { input ->
                vm.saveMovement(input).also { result ->
                    if (result !is EntryResult.Saved) return@also
                    if (!carousel.isOpen) scope.launch { carousel.animateToIndex(result.accountIndex, 600) }
                    val message = result.goalReached?.let { resources.getString(R.string.msg_goal_reached, it) }
                        ?: resources.getString(if (result.type == EntryType.INCOME) R.string.msg_income_saved else R.string.msg_expense_saved, Money.format(result.amount))
                    toast(message) { vm.undoMovement(result.movementId) }
                }
            },
            onCreate = { new ->
                sheet = null
                scope.launch {
                    carousel.collapseNow()
                    val at = carousel.active
                    val id = vm.addAccount(new, at)
                    toast(resources.getString(R.string.msg_account_created, new.name)) { vm.removeAccount(id) }
                    carousel.snapTo(at - 1.2f)
                    carousel.animateTo(at.toFloat(), 700)
                }
            },
            onDismiss = { sheet = null },
        )
        Sheet.SUMMARY -> SummarySheet(
            state.accounts, state.flow, vm.categories.expense,
            onReset = {
                vm.reset()
                scope.launch {
                    carousel.collapseNow()
                    carousel.snapTo(-3.2f)
                    carousel.animateTo(0f, 1100)
                }
            },
            onDismiss = { sheet = null },
        )
        Sheet.CUSTOMIZE -> accounts.getOrNull(carousel.expanded ?: carousel.active)?.let { account ->
            CustomizeSheet(account, onSave = { style, bank -> vm.saveCard(account.id, style, bank) }, onDismiss = { sheet = null })
        }
        null -> UpdateSheet()
    }
}
