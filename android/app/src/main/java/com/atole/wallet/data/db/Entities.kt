package com.atole.wallet.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.atole.wallet.data.AccountKind
import com.atole.wallet.data.CardStyle
import com.atole.wallet.data.MovementIcon

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val id: String,
    val position: Int,
    val title: String,
    val titleLight: String,
    val kind: AccountKind,
    val balance: Long,
    val target: Long,
    @Embedded val style: CardStyle,
    val bank: String? = null,
) {
    val name get() = "$title $titleLight".trim()

    val hasGoal get() = kind.isGoal && target > 0
}

@Entity(
    tableName = "movements",
    foreignKeys = [ForeignKey(Account::class, ["id"], ["accountId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("accountId"), Index("sourceKey", unique = true)],
)
data class Movement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: String,
    val merchant: String,
    val epochMillis: Long,
    val amount: Long,
    val icon: MovementIcon,
    val sourceKey: String? = null,
)

data class MonthlyFlow(
    val income: Long = 0,
    val expense: Long = 0,
)

data class AccountWithMovements(
    @Embedded val account: Account,
    @Relation(parentColumn = "id", entityColumn = "accountId") val movements: List<Movement>,
)
