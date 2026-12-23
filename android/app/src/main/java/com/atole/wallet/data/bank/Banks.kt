package com.atole.wallet.data.bank

import com.atole.wallet.core.format.Money

/** `amount` en centavos con signo; `merchant` es null en depósitos. */
data class BankMovement(val amount: Long, val merchant: String?)

class Bank(val name: String, val packageName: String, private val formats: List<Pair<Regex, Boolean>>) {
    fun parse(text: String): BankMovement? = formats.firstNotNullOfOrNull { (regex, income) ->
        val match = regex.find(text) ?: return@firstNotNullOfOrNull null
        val cents = Money.parse(match.groups["amount"]!!.value) ?: return@firstNotNullOfOrNull null
        BankMovement(if (income) cents else -cents, match.takeIf { "(?<merchant>" in regex.pattern }?.groups?.get("merchant")?.value?.trim())
    }
}

/** Textos reales de cada banco: un formato nuevo es otra Regex con grupos `amount` y opcional `merchant`. */
val banks = listOf(
    Bank(
        "Nu", "com.nu.production",
        listOf(
            Regex("""Recibiste \$(?<amount>[\d,]+\.\d{2}) en tu Cuenta Nu""") to true,
            Regex("""Compraste en (?<merchant>.+?) con tu tarjeta de Cuenta Nu por \$(?<amount>[\d,]+\.\d{2})""") to false,
        ),
    ),
)
