package com.familyfinance.app.ui.screens.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyfinance.app.data.local.entity.CategoryEntity
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.local.query.BudgetStatus
import com.familyfinance.app.data.repository.BudgetRepository
import com.familyfinance.app.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetsUiState(
    val statuses: List<BudgetStatus> = emptyList(),
    val expenseCategories: List<CategoryEntity> = emptyList()
) {
    val totalLimit: Double get() = statuses.sumOf { it.budget.limitAmount }
    val totalSpent: Double get() = statuses.sumOf { it.spent }
}

@HiltViewModel
class BudgetsViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    val uiState: StateFlow<BudgetsUiState> = combine(
        budgetRepository.observeStatusesForCurrentMonth(),
        categoryRepository.observeByType(TransactionType.EXPENSE)
    ) { statuses, categories ->
        BudgetsUiState(statuses = statuses, expenseCategories = categories)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetsUiState()
    )

    fun setLimit(categoryId: Long, amount: Double) {
        viewModelScope.launch { budgetRepository.setLimit(categoryId, amount) }
    }

    fun removeBudget(status: BudgetStatus) {
        viewModelScope.launch { budgetRepository.delete(status.budget) }
    }
}
