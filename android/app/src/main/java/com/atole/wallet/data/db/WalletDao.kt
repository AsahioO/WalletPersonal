package com.atole.wallet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Transaction
    @Query("SELECT * FROM accounts ORDER BY position")
    fun observeAccounts(): Flow<List<AccountWithMovements>>

    @Query(
        "SELECT COALESCE(SUM(CASE WHEN amount > 0 THEN amount ELSE 0 END), 0) AS income, " +
            "COALESCE(SUM(CASE WHEN amount < 0 THEN -amount ELSE 0 END), 0) AS expense FROM movements WHERE epochMillis >= :since",
    )
    fun observeFlow(since: Long): Flow<MonthlyFlow>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun account(id: String): Account?

    @Query("SELECT * FROM accounts WHERE bank = :bank ORDER BY position LIMIT 1")
    suspend fun accountForBank(bank: String): Account?

    @Query("SELECT imagePath FROM accounts WHERE imagePath IS NOT NULL")
    suspend fun imagePaths(): List<String>

    @Query("SELECT * FROM movements WHERE id = :id")
    suspend fun movement(id: Long): Movement?

    @Insert
    suspend fun insertAccount(account: Account)

    @Insert
    suspend fun insertMovement(movement: Movement): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMovementOnce(movement: Movement): Long

    @Update
    suspend fun updateAccount(account: Account)

    @Query("UPDATE accounts SET balance = balance + :delta WHERE id = :id")
    suspend fun addToBalance(id: String, delta: Long)

    @Query("UPDATE accounts SET position = position + :by WHERE position >= :from")
    suspend fun shiftPositions(from: Int, by: Int)

    @Query("DELETE FROM movements WHERE id = :id")
    suspend fun deleteMovement(id: Long)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteAccount(id: String)

    @Query("DELETE FROM accounts")
    suspend fun clearAccounts()
}
