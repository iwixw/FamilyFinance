package com.familyfinance.app.data.repository

import com.familyfinance.app.data.local.dao.GoalDao
import com.familyfinance.app.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepository @Inject constructor(
    private val goalDao: GoalDao
) {
    fun observeAll(): Flow<List<GoalEntity>> = goalDao.observeAll()

    suspend fun save(goal: GoalEntity) {
        if (goal.id == 0L) goalDao.insert(goal) else goalDao.update(goal)
    }

    /** Пополнить цель на сумму [amount] (или снять, если значение отрицательное). */
    suspend fun contribute(goalId: Long, amount: Double) {
        val goal = goalDao.getById(goalId) ?: return
        val updated = (goal.currentAmount + amount).coerceAtLeast(0.0)
        goalDao.update(goal.copy(currentAmount = updated))
    }

    suspend fun delete(goal: GoalEntity) = goalDao.delete(goal)
}
