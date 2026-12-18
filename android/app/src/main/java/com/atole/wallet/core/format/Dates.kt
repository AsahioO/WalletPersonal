package com.atole.wallet.core.format

import java.time.Duration
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

sealed interface DateLabel {
    data object JustNow : DateLabel
    data class Today(val time: String) : DateLabel
    data class Yesterday(val time: String) : DateLabel
    data class Day(val text: String) : DateLabel
}

private val timeFormat = DateTimeFormatter.ofPattern("h:mm a", AppLocale)
private val dayFormat = DateTimeFormatter.ofPattern("d MMM", AppLocale)
private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy", AppLocale)

fun dateLabel(epochMillis: Long, now: ZonedDateTime = ZonedDateTime.now()): DateLabel {
    val date = Instant.ofEpochMilli(epochMillis).atZone(now.zone)
    val days = ChronoUnit.DAYS.between(date.toLocalDate(), now.toLocalDate())
    return when {
        days == 0L && !date.isAfter(now) && Duration.between(date, now) < Duration.ofMinutes(1) -> DateLabel.JustNow
        days == 0L -> DateLabel.Today(timeFormat.format(date))
        days == 1L -> DateLabel.Yesterday(timeFormat.format(date))
        else -> DateLabel.Day(dayFormat.format(date))
    }
}

fun monthLabel(now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())): String =
    monthFormat.format(now).replaceFirstChar { it.titlecase(AppLocale) }

fun isThisMonth(epochMillis: Long, now: ZonedDateTime = ZonedDateTime.now()): Boolean =
    YearMonth.from(Instant.ofEpochMilli(epochMillis).atZone(now.zone)) == YearMonth.from(now)
