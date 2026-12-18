package com.atole.wallet.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Account::class, Movement::class], version = 3)
abstract class WalletDatabase : RoomDatabase() {
    abstract fun dao(): WalletDao
}
