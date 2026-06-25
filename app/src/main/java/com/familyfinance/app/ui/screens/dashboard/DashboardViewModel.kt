package com.familyfinance.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.local.query.TransactionWithDetails
import com.familyfinance.app.data.repository.TransactionRepository
import com.familyfinance.app.util.DateRanges
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val monthIncome: Double = 0.0,
    val monthExpense: Double = 0.0,
    val recent: List<TransactionWithDetails> = emptyList()
) {
    val balance: Double get() = totalIncome - totalExpense
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    transactionRepository: TransactionRepository
) : ViewModel() {

    private val month = DateRanges.currentMonth()

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.observeTotalAllTime(TransactionType.INCOME),
        transactionRepository.observeTotalAllTime(TransactionType.EXPENSE),
        transactionRepository.observeTotal(TransactionType.INCOME, month.first, month.second),
        transactionRepository.observeTotal(TransactionType.EXPENSE, month.first, month.second),
        transactionRepository.observeRecent(6)
    ) { totalIncome, totalExpense, monthIncome, monthExpense, recent ->
        DashboardUiState(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            monthIncome = monthIncome,
            monthExpense = monthExpense,
            recent = recent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )
}
