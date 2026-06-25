package com.familyfinance.app.util

import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Утилиты для вычисления типовых периодов (месяц, неделя и т.д.). */
object DateRanges {

    /** Первый и последний день текущего месяца. */
    fun currentMonth(today: LocalDate = LocalDate.now()): Pair<LocalDate, LocalDate> {
        val start = today.with(TemporalAdjusters.firstDayOfMonth())
        val end = today.with(TemporalAdjusters.lastDayOfMonth())
        return start to end
    }

    /** Первый и последний день указанного месяца. */
    fun month(year: Int, month: Int): Pair<LocalDate, LocalDate> {
        val start = LocalDate.of(year, month, 1)
        val end = start.with(TemporalAdjusters.lastDayOfMonth())
        return start to end
    }

    /** Последние [days] дней включая сегодня. */
    fun lastDays(days: Long, today: LocalDate = LocalDate.now()): Pair<LocalDate, LocalDate> {
        return today.minusDays(days - 1) to today
    }
}
