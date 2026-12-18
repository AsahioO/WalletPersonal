package com.atole.wallet

import android.app.Application
import androidx.room.Room
import com.atole.wallet.data.WalletRepository
import com.atole.wallet.data.db.WalletDatabase
import com.atole.wallet.data.seed.parseSeed

class WalletApp : Application() {
    val repository by lazy {
        val db = Room.databaseBuilder(this, WalletDatabase::class.java, "wallet.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
        val seed = parseSeed(assets.open("seed.json").bufferedReader().use { it.readText() })
        WalletRepository(db, seed)
    }
}
