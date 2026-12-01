package com.aido.app.ui

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object Fmt {
    private val time = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
    private val dayMonthTime = DateTimeFormatter.ofPattern("d MMM \u00B7 hh:mm a", Locale.US)
    private val dayMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)
    private val weekdayLong = DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.US)

    fun time(t: LocalTime): String = time.format(t)
    fun time(t: LocalDateTime): String = time.format(t)
    fun dayMonthTime(t: LocalDateTime): String = dayMonthTime.format(t)
    fun dayMonthYear(d: LocalDate): String = dayMonthYear.format(d)
    fun weekdayLong(d: LocalDate): String = weekdayLong.format(d)
    fun weekdayShort(d: LocalDate): String = d.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.US)
    fun tablets(n: Int) = if (n == 1) "1 tablet" else "$n tablets"
    fun days(n: Int) = if (n == 1) "1 day" else "$n days"
}
