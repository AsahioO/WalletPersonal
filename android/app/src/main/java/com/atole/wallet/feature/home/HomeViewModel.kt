package com.atole.wallet.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atole.wallet.WalletApp
import com.atole.wallet.core.format.Money
import com.atole.wallet.data.CardStyle
import com.atole.wallet.data.MovementIcon
import com.atole.wallet.data.NewAccount
import com.atole.wallet.data.WalletRepository
import com.atole.wallet.data.db.AccountWithMovements
import com.atole.wallet.data.db.MonthlyFlow
import com.atole.wallet.data.seed.Categories
import com.atole.wallet.data.seed.Preset
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WalletState(
    val accounts: List<AccountWithMovements> = emptyList(),
    val flow: MonthlyFlow = MonthlyFlow(),
    val loaded: Boolean = false,
) {
    val netWorth = accounts.sumOf { it.account.balance }
}

enum class EntryType { EXPENSE, INCOME }

sealed interface EntryResult {
    data object Invalid : EntryResult
    data class Insufficient(val accountName: String, val balance: Long) : EntryResult
    data class Saved(val movementId: Long, val accountIndex: Int, val amount: Long, val type: EntryType, val goalReached: String? = null) : EntryResult
}

data class EntryInput(val type: EntryType, val amountText: String, val concept: String, val accountIndex: Int, val icon: MovementIcon? = null)

class HomeViewModel(private val repository: WalletRepository) : ViewModel() {

    val state: StateFlow<WalletState> = combine(repository.accounts, repository.flow) { accounts, flow ->
        WalletState(accounts, flow, loaded = true)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WalletState())

    val presets: List<Preset> get() = repository.presets

    val categories: Categories get() = repository.categories

    suspend fun saveMovement(input: EntryInput): EntryResult {
        val account = state.value.accounts.getOrNull(input.accountIndex)?.account ?: return EntryResult.Invalid
        val amount = Money.parse(input.amountText)
        val concept = input.concept.trim()
        if (amount == null || concept.isEmpty()) return EntryResult.Invalid
        val income = input.type == EntryType.INCOME
        if (!income && amount > account.balance) return EntryResult.Insufficient(account.name, account.balance)

        val signed = if (income) amount else -amount
        val icon = input.icon ?: if (income) MovementIcon.WALLET else MovementIcon.RECEIPT
        val id = repository.addMovement(account.id, concept, signed, icon)
        val reached = account.hasGoal && account.balance < account.target && account.balance + signed >= account.target
        return EntryResult.Saved(id, input.accountIndex, amount, input.type, account.name.takeIf { reached })
    }

    fun undoMovement(id: Long) = viewModelScope.launch { repository.undoMovement(id) }

    suspend fun addAccount(account: NewAccount, position: Int): String = repository.addAccount(account, position)

    fun removeAccount(id: String) = viewModelScope.launch { repository.removeAccount(id) }

    fun saveCard(accountId: String, style: CardStyle, bank: String?) = viewModelScope.launch { repository.updateCard(accountId, style, bank) }

    fun reset() = viewModelScope.launch { repository.reset() }

    companion object {
        val Factory = viewModelFactory {
            initializer { HomeViewModel((this[APPLICATION_KEY] as WalletApp).repository) }
        }
    }
}
