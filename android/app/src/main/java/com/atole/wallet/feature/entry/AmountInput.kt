package com.atole.wallet.feature.entry

enum class Key(val char: Char?) {
    ONE('1'), TWO('2'), THREE('3'), FOUR('4'), FIVE('5'), SIX('6'),
    SEVEN('7'), EIGHT('8'), NINE('9'), DOT('.'), ZERO('0'), BACK(null),
}

private const val MAX_INT_DIGITS = 7
private const val MAX_DECIMALS = 2

/** Aplica una tecla al monto tecleado ("1250.5"); devuelve null si la tecla no cambia nada. */
fun String.press(key: Key): String? {
    val dot = indexOf('.')
    val next = when {
        key == Key.BACK -> dropLast(1)
        key == Key.DOT -> if (dot >= 0) return null else ifEmpty { "0" } + "."
        dot >= 0 && length - dot > MAX_DECIMALS -> return null
        dot < 0 && length >= MAX_INT_DIGITS -> return null
        this == "0" -> key.char.toString()
        else -> this + key.char
    }
    return next.takeIf { it != this }
}
