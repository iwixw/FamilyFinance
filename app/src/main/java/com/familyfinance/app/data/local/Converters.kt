package com.familyfinance.app.data.local

import androidx.room.TypeConverter
import com.familyfinance.app.data.local.entity.TransactionType
import java.time.LocalDate

/** Конвертеры для типов, которые Room не умеет хранить напрямую. */
class Converters {

    @TypeConverter
    fun fromTransactionType(type: TransactionType?): String? = type?.name

    @TypeConverter
    fun toTransactionType(value: String?): TransactionType? = value?.let { TransactionType.valueOf(it) }

    /** LocalDate хранится как число дней от эпохи (epochDay). */
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun toLocalDate(epochDay: Long?): LocalDate? = epochDay?.let { LocalDate.ofEpochDay(it) }
}
