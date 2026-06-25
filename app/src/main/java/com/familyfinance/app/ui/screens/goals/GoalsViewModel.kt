package com.familyfinance.app.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyfinance.app.data.local.entity.GoalEntity
import com.familyfinance.app.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class GoalsUiState(
    val goals: List<GoalEntity> = emptyList()
)

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val goalRepository: GoalRepository
) : ViewModel() {

    val uiState: StateFlow<GoalsUiState> = goalRepository.observeAll()
        .map { GoalsUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GoalsUiState()
        )

    fun saveGoal(
        id: Long,
        name: String,
        targetAmount: Double,
        colorArgb: Long,
        deadline: LocalDate?
    ) {
        viewModelScope.launch {
            // При редактировании сохраняем текущую накопленную сумму.
            val current = if (id > 0) uiState.value.goals.firstOrNull { it.id == id } else null
            goalRepository.save(
                GoalEntity(
                    id = id,
                    name = name.trim(),
                    targetAmount = targetAmount,
                    currentAmount = current?.currentAmount ?: 0.0,
                    colorArgb = colorArgb,
                    deadline = deadline,
                    createdAt = current?.createdAt ?: System.currentTimeMillis()
                )
            )
        }
    }

    fun contribute(goalId: Long, amount: Double) {
        viewModelScope.launch { goalRepository.contribute(goalId, amount) }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch { goalRepository.delete(goal) }
    }
}
