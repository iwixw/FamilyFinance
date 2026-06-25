package com.familyfinance.app.data.local.query

import androidx.room.Embedded
import com.familyfinance.app.data.local.entity.BudgetEntity
import com.familyfinance.app.data.local.entity.TransactionEntity

/** Транзакция вместе с данными категории и члена семьи (результат JOIN). */
data class TransactionWithDetails(
    @Embedded val transaction: TransactionEntity,
    val categoryName: String,
    val categoryColor: Long,
    val categoryIcon: String,
    val memberName: String,
    val memberColor: Long
)

/** Сумма по категории за период — для диаграмм и статистики. */
data class CategorySpend(
    val categoryId: Long,
    val categoryName: String,
    val colorArgb: Long,
    val iconKey: String,
    val total: Double
)

/** Бюджет по категории с уже потраченной за месяц суммой. */
data class BudgetStatus(
    @Embedded val budget: BudgetEntity,
    val categoryName: String,
    val categoryColor: Long,
    val categoryIcon: String,
    val spent: Double
)

/** Сумма дохода/расхода за день — для линейного графика динамики. */
data class DailyTotal(
    val epochDay: Long,
    val total: Double
)
