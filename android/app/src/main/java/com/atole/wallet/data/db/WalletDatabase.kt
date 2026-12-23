package com.atole.wallet.data.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Account::class, Movement::class], version = 4, autoMigrations = [AutoMigration(3, 4)])
abstract class WalletDatabase : RoomDatabase() {
    abstract fun dao(): WalletDao
}
