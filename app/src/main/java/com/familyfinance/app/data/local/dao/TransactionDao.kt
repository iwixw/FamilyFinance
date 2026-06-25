package com.familyfinance.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.familyfinance.app.data.local.entity.TransactionEntity
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.local.query.CategorySpend
import com.familyfinance.app.data.local.query.DailyTotal
import com.familyfinance.app.data.local.query.TransactionWithDetails
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query(
        """
        SELECT t.*,
               c.name AS categoryName, c.colorArgb AS categoryColor, c.iconKey AS categoryIcon,
               m.name AS memberName, m.colorArgb AS memberColor
        FROM transactions t
        JOIN categories c ON t.categoryId = c.id
        JOIN members m ON t.memberId = m.id
        ORDER BY t.date DESC, t.createdAt DESC
        """
    )
    fun observeAllWithDetails(): Flow<List<TransactionWithDetails>>

    @Query(
        """
        SELECT t.*,
               c.name AS categoryName, c.colorArgb AS categoryColor, c.iconKey AS categoryIcon,
               m.name AS memberName, m.colorArgb AS memberColor
        FROM transactions t
        JOIN categories c ON t.categoryId = c.id
        JOIN members m ON t.memberId = m.id
        WHERE (:memberId IS NULL OR t.memberId = :memberId)
          AND (:type IS NULL OR t.type = :type)
        ORDER BY t.date DESC, t.createdAt DESC
        """
    )
    fun observeFiltered(memberId: Long?, type: TransactionType?): Flow<List<TransactionWithDetails>>

    @Query(
        """
        SELECT t.*,
               c.name AS categoryName, c.colorArgb AS categoryColor, c.iconKey AS categoryIcon,
               m.name AS memberName, m.colorArgb AS memberColor
        FROM transactions t
        JOIN categories c ON t.categoryId = c.id
        JOIN members m ON t.memberId = m.id
        ORDER BY t.date DESC, t.createdAt DESC
        LIMIT :limit
        """
    )
    fun observeRecent(limit: Int): Flow<List<TransactionWithDetails>>

    /** Сумма по типу за период (для общего баланса / итогов месяца). */
    @Query(
        """
        SELECT COALESCE(SUM(amount), 0) FROM transactions
        WHERE type = :type AND date BETWEEN :start AND :end
        """
    )
    fun observeTotalByType(type: TransactionType, start: LocalDate, end: LocalDate): Flow<Double>

    /** Общая сумма по типу за всё время (для расчёта итогового баланса). */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = :type")
    fun observeTotalByTypeAllTime(type: TransactionType): Flow<Double>

    /** Расходы/доходы по категориям за период — для круговой диаграммы. */
    @Query(
        """
        SELECT c.id AS categoryId, c.name AS categoryName, c.colorArgb AS colorArgb,
               c.iconKey AS iconKey, SUM(t.amount) AS total
        FROM transactions t
        JOIN categories c ON t.categoryId = c.id
        WHERE t.type = :type AND t.date BETWEEN :start AND :end
        GROUP BY c.id
        ORDER BY total DESC
        """
    )
    fun observeSpendByCategory(
        type: TransactionType,
        start: LocalDate,
        end: LocalDate
    ): Flow<List<CategorySpend>>

    /** Суммы по дням за период — для графика динамики. */
    @Query(
        """
        SELECT t.date AS epochDay, SUM(t.amount) AS total
        FROM transactions t
        WHERE t.type = :type AND t.date BETWEEN :start AND :end
        GROUP BY t.date
        ORDER BY t.date ASC
        """
    )
    fun observeDailyTotals(
        type: TransactionType,
        start: LocalDate,
        end: LocalDate
    ): Flow<List<DailyTotal>>
}
