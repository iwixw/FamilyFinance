package com.familyfinance.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.familyfinance.app.data.local.dao.BudgetDao
import com.familyfinance.app.data.local.dao.CategoryDao
import com.familyfinance.app.data.local.dao.GoalDao
import com.familyfinance.app.data.local.dao.MemberDao
import com.familyfinance.app.data.local.dao.TransactionDao
import com.familyfinance.app.data.local.entity.BudgetEntity
import com.familyfinance.app.data.local.entity.CategoryEntity
import com.familyfinance.app.data.local.entity.GoalEntity
import com.familyfinance.app.data.local.entity.MemberEntity
import com.familyfinance.app.data.local.entity.TransactionEntity

@Database(
    entities = [
        MemberEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        GoalEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun goalDao(): GoalDao

    companion object {
        const val NAME = "family_finance.db"
    }
}
