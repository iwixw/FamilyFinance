package com.familyfinance.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.familyfinance.app.data.local.entity.BudgetEntity
import com.familyfinance.app.data.local.query.BudgetStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long

    @Update
    suspend fun update(budget: BudgetEntity)

    @Delete
    suspend fun delete(budget: BudgetEntity)

    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getByCategory(categoryId: Long): BudgetEntity?

    /**
     * Все лимиты вместе с категорией и фактически потраченной за период суммой.
     * Период задаётся границами текущего месяца [start]..[end].
     */
    @Query(
        """
        SELECT b.*,
               c.name AS categoryName, c.colorArgb AS categoryColor, c.iconKey AS categoryIcon,
               COALESCE((
                   SELECT SUM(t.amount) FROM transactions t
                   WHERE t.categoryId = b.categoryId
                     AND t.type = 'EXPENSE'
                     AND t.date BETWEEN :start AND :end
               ), 0) AS spent
        FROM budgets b
        JOIN categories c ON b.categoryId = c.id
        ORDER BY c.name ASC
        """
    )
    fun observeStatuses(start: LocalDate, end: LocalDate): Flow<List<BudgetStatus>>
}
