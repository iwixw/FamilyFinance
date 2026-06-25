package com.familyfinance.app.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Форматирование денежных сумм и дат в едином стиле приложения. */
object Formatters {

    private val ruLocale = Locale("ru", "RU")
    private val dayMonth = DateTimeFormatter.ofPattern("d MMMM yyyy", ruLocale)
    private val dayMonthShort = DateTimeFormatter.ofPattern("d MMM", ruLocale)

    /** «12 345 ₽» — с разделением разрядов и знаком рубля. */
    fun money(amount: Double): String {
        val rounded = Math.round(amount).toString()
        val grouped = rounded.reversed().chunked(3).joinToString(" ").reversed()
        return "$grouped ₽"
    }

    /** Сумма со знаком: «+12 345 ₽» / «−12 345 ₽». */
    fun signedMoney(amount: Double, income: Boolean): String {
        val sign = if (income) "+" else "−"
        return "$sign${money(amount)}"
    }

    fun date(date: LocalDate): String = date.format(dayMonth)

    fun dateShort(date: LocalDate): String = date.format(dayMonthShort)
}
