package com.familyfinance.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Категория доходов или расходов (например, «Продукты», «Зарплата»). */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val colorArgb: Long,
    /** Ключ иконки из [com.familyfinance.app.ui.util.CategoryIcons]. */
    val iconKey: String
)
