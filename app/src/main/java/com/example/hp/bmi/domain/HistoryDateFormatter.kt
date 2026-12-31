package com.example.hp.bmi.domain

import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object HistoryDateFormatter {
    private const val DATABASE_PATTERN = "yyyy-MM-dd HH:mm:ss"
    private val databaseTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

    fun format(
        createdAt: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val trimmed = createdAt.trim()
        if (trimmed.isEmpty()) return ""

        val parser = SimpleDateFormat(DATABASE_PATTERN, Locale.US).apply {
            this.timeZone = databaseTimeZone
            isLenient = false
        }
        val date = runCatching { parser.parse(trimmed) }.getOrNull() ?: return trimmed

        val datePart = DateFormat.getDateInstance(DateFormat.MEDIUM, locale).apply {
            this.timeZone = timeZone
        }.format(date)
        val timePart = DateFormat.getTimeInstance(DateFormat.SHORT, locale).apply {
            this.timeZone = timeZone
        }.format(date)

        return "$datePart, $timePart"
    }
}
