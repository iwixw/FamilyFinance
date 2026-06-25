package com.familyfinance.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Член семьи. Все операции привязаны к конкретному члену семьи. */
@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorArgb: Long
)
