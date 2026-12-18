package com.atole.wallet.data

import androidx.room.withTransaction
import com.atole.wallet.data.db.AccountWithMovements
import com.atole.wallet.data.db.MonthlyFlow
import com.atole.wallet.data.db.Movement
import com.atole.wallet.data.db.WalletDatabase
import com.atole.wallet.data.db.Account
import com.atole.wallet.data.seed.Categories
import com.atole.wallet.data.seed.Preset
import com.atole.wallet.data.seed.SeedFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId

data class NewAccount(val name: String, val kind: AccountKind, val balance: Long, val target: Long, val style: CardStyle) {
    fun toAccount(id: String, position: Int): Account {
        val words = name.trim().split(' ', limit = 2)
        return Account(id, position, words[0], words.getOrElse(1) { "" }, kind, balance, target, style)
    }
}

class WalletRepository(private val db: WalletDatabase, private val seed: SeedFile) {
    private val dao = db.dao()

    val presets: List<Preset> get() = seed.presets

    val categories: Categories get() = seed.categories

    val accounts: Flow<List<AccountWithMovements>> = dao.observeAccounts().map { list ->
        list.map { it.copy(movements = it.movements.sortedByDescending(Movement::epochMillis)) }
    }

    /** Ingresos y gastos desde el día 1 del mes en que se abrió la app. */
    val flow: Flow<MonthlyFlow> =
        dao.observeFlow(LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli())

    suspend fun reset() = db.withTransaction {
        dao.imagePaths().forEach(::deleteCardImage)
        dao.clearAccounts()
    }

    suspend fun addMovement(accountId: String, merchant: String, amount: Long, icon: MovementIcon): Long =
        db.withTransaction {
            val now = System.currentTimeMillis()
            val id = dao.insertMovement(Movement(accountId = accountId, merchant = merchant, epochMillis = now, amount = amount, icon = icon))
            dao.addToBalance(accountId, amount)
            id
        }

    suspend fun undoMovement(id: Long) = db.withTransaction {
        val movement = dao.movement(id) ?: return@withTransaction
        dao.deleteMovement(id)
        dao.addToBalance(movement.accountId, -movement.amount)
    }

    suspend fun addAccount(new: NewAccount, position: Int): String = db.withTransaction {
        val id = "acc-${System.currentTimeMillis()}"
        dao.shiftPositions(position, 1)
        dao.insertAccount(new.toAccount(id, position))
        id
    }

    suspend fun removeAccount(id: String) = db.withTransaction {
        val account = dao.account(id) ?: return@withTransaction
        dao.deleteAccount(id)
        dao.shiftPositions(account.position + 1, -1)
        deleteCardImage(account.style.imagePath)
    }

    suspend fun updateStyle(id: String, style: CardStyle) = db.withTransaction {
        val account = dao.account(id) ?: return@withTransaction
        dao.updateAccount(account.copy(style = style))
        if (account.style.imagePath != style.imagePath) deleteCardImage(account.style.imagePath)
    }
}
