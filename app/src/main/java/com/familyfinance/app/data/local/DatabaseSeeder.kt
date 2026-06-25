package com.familyfinance.app.data.local

import com.familyfinance.app.data.local.entity.CategoryEntity
import com.familyfinance.app.data.local.entity.MemberEntity
import com.familyfinance.app.data.local.entity.TransactionType

/** Стартовые данные, которыми наполняется база при первом запуске. */
object DatabaseSeeder {

    private val members = listOf(
        MemberEntity(name = "Папа", colorArgb = 0xFF1565C0),
        MemberEntity(name = "Мама", colorArgb = 0xFFC2185B)
    )

    private val categories = listOf(
        // Расходы
        CategoryEntity(name = "Продукты", type = TransactionType.EXPENSE, colorArgb = 0xFF43A047, iconKey = "groceries"),
        CategoryEntity(name = "Транспорт", type = TransactionType.EXPENSE, colorArgb = 0xFFFB8C00, iconKey = "transport"),
        CategoryEntity(name = "Жильё и ЖКХ", type = TransactionType.EXPENSE, colorArgb = 0xFF6D4C41, iconKey = "home"),
        CategoryEntity(name = "Кафе и рестораны", type = TransactionType.EXPENSE, colorArgb = 0xFFE53935, iconKey = "restaurant"),
        CategoryEntity(name = "Здоровье", type = TransactionType.EXPENSE, colorArgb = 0xFF00ACC1, iconKey = "health"),
        CategoryEntity(name = "Развлечения", type = TransactionType.EXPENSE, colorArgb = 0xFF8E24AA, iconKey = "entertainment"),
        CategoryEntity(name = "Одежда", type = TransactionType.EXPENSE, colorArgb = 0xFF3949AB, iconKey = "clothing"),
        CategoryEntity(name = "Связь и интернет", type = TransactionType.EXPENSE, colorArgb = 0xFF00897B, iconKey = "phone"),
        CategoryEntity(name = "Дети", type = TransactionType.EXPENSE, colorArgb = 0xFFF06292, iconKey = "child"),
        CategoryEntity(name = "Прочие расходы", type = TransactionType.EXPENSE, colorArgb = 0xFF757575, iconKey = "other"),
        // Доходы
        CategoryEntity(name = "Зарплата", type = TransactionType.INCOME, colorArgb = 0xFF2E7D32, iconKey = "salary"),
        CategoryEntity(name = "Подработка", type = TransactionType.INCOME, colorArgb = 0xFF1E88E5, iconKey = "freelance"),
        CategoryEntity(name = "Подарки", type = TransactionType.INCOME, colorArgb = 0xFFD81B60, iconKey = "gift"),
        CategoryEntity(name = "Прочие доходы", type = TransactionType.INCOME, colorArgb = 0xFF546E7A, iconKey = "other")
    )

    suspend fun seed(database: AppDatabase) {
        if (database.memberDao().count() == 0) {
            members.forEach { database.memberDao().insert(it) }
        }
        if (database.categoryDao().count() == 0) {
            database.categoryDao().insertAll(categories)
        }
    }
}
