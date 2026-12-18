package com.atole.wallet.core.format

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

val AppLocale: Locale = Locale.forLanguageTag("es-MX")

object Money {
    private const val MAX_CENTS = 9_999_999_900L
    private val currency = NumberFormat.getCurrencyInstance(AppLocale)
    val symbol: String = Currency.getInstance(AppLocale).getSymbol(AppLocale)
    private val integer = NumberFormat.getIntegerInstance(AppLocale)

    fun format(cents: Long, decimals: Boolean = true): String = currency.apply {
        minimumFractionDigits = if (decimals) 2 else 0
        maximumFractionDigits = if (decimals) 2 else 0
    }.format(BigDecimal.valueOf(cents, 2))

    fun signed(cents: Long, decimals: Boolean = true): String =
        (if (cents >= 0) "+" else "−") + format(abs(cents), decimals)

    /** 7273820 → ("72,738", ".20") */
    fun split(cents: Long): Pair<String, String> {
        val positive = abs(cents)
        return integer.format(positive / 100) to ".%02d".format(positive % 100)
    }

    fun parse(input: String): Long? = input.trim().replace(",", "").toBigDecimalOrNull()
        ?.setScale(2, RoundingMode.HALF_UP)
        ?.movePointRight(2)
        ?.toLong()
        ?.takeIf { it in 1..MAX_CENTS }

    fun percentOf(value: Long, total: Long): Int =
        if (total <= 0) 0 else (value * 100.0 / total).roundToInt().coerceIn(0, 100)
}
