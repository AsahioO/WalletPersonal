package com.atole.wallet.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.atole.wallet.R
import com.atole.wallet.core.format.Money
import com.atole.wallet.data.AccountKind
import com.atole.wallet.data.db.Account

private val Account.isBudget get() = kind == AccountKind.BUDGET && target > 0

val Account.tracksTarget get() = hasGoal || isBudget

@Composable
fun Account.badgeText(): String? {
    val pct = Money.percentOf(balance, target)
    return when {
        hasGoal -> stringResource(R.string.badge_goal, pct)
        isBudget -> stringResource(R.string.badge_budget, pct)
        else -> null
    }
}

@Composable
fun Account.progressText(): String? = when {
    hasGoal && balance >= target -> stringResource(R.string.goal_done)
    hasGoal -> stringResource(R.string.goal_left, Money.format(target - balance, decimals = false))
    isBudget -> stringResource(R.string.budget_limit, Money.format(target, decimals = false))
    else -> null
}
