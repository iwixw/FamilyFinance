package com.familyfinance.app.data.repository

import com.familyfinance.app.data.local.dao.BudgetDao
import com.familyfinance.app.data.local.entity.BudgetEntity
import com.familyfinance.app.data.local.query.BudgetStatus
import com.familyfinance.app.util.DateRanges
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao
) {
    /** Лимиты с фактическими тратами за текущий месяц. */
    fun observeStatusesForCurrentMonth(): Flow<List<BudgetStatus>> {
        val (start, end) = DateRanges.currentMonth()
        return budgetDao.observeStatuses(start, end)
    }

    suspend fun getByCategory(categoryId: Long): BudgetEntity? =
        budgetDao.getByCategory(categoryId)

    suspend fun setLimit(categoryId: Long, limitAmount: Double) {
        val existing = budgetDao.getByCategory(categoryId)
        if (existing == null) {
            budgetDao.insert(BudgetEntity(categoryId = categoryId, limitAmount = limitAmount))
        } else {
            budgetDao.update(existing.copy(limitAmount = limitAmount))
        }
    }

    suspend fun delete(budget: BudgetEntity) = budgetDao.delete(budget)
}
