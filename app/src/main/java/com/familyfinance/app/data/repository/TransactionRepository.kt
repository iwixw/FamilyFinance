package com.familyfinance.app.data.repository

import com.familyfinance.app.data.local.dao.TransactionDao
import com.familyfinance.app.data.local.entity.TransactionEntity
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.local.query.CategorySpend
import com.familyfinance.app.data.local.query.DailyTotal
import com.familyfinance.app.data.local.query.TransactionWithDetails
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun observeAll(): Flow<List<TransactionWithDetails>> =
        transactionDao.observeAllWithDetails()

    fun observeFiltered(memberId: Long?, type: TransactionType?): Flow<List<TransactionWithDetails>> =
        transactionDao.observeFiltered(memberId, type)

    fun observeRecent(limit: Int): Flow<List<TransactionWithDetails>> =
        transactionDao.observeRecent(limit)

    fun observeTotal(type: TransactionType, start: LocalDate, end: LocalDate): Flow<Double> =
        transactionDao.observeTotalByType(type, start, end)

    fun observeTotalAllTime(type: TransactionType): Flow<Double> =
        transactionDao.observeTotalByTypeAllTime(type)

    fun observeSpendByCategory(type: TransactionType, start: LocalDate, end: LocalDate): Flow<List<CategorySpend>> =
        transactionDao.observeSpendByCategory(type, start, end)

    fun observeDailyTotals(type: TransactionType, start: LocalDate, end: LocalDate): Flow<List<DailyTotal>> =
        transactionDao.observeDailyTotals(type, start, end)

    suspend fun getById(id: Long): TransactionEntity? = transactionDao.getById(id)

    suspend fun save(transaction: TransactionEntity) {
        if (transaction.id == 0L) {
            transactionDao.insert(transaction)
        } else {
            transactionDao.update(transaction)
        }
    }

    suspend fun delete(transaction: TransactionEntity) = transactionDao.delete(transaction)
}
