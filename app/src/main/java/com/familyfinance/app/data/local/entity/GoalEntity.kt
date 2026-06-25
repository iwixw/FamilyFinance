package com.familyfinance.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** Семейная цель накопления (например, «Отпуск», «Новый ноутбук»). */
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val colorArgb: Long,
    val deadline: LocalDate? = null,
    val createdAt: Long = System.currentTimeMillis()
)
