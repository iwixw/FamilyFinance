package com.familyfinance.app.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.local.query.CategorySpend
import com.familyfinance.app.data.repository.TransactionRepository
import com.familyfinance.app.util.DateRanges
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

enum class StatPeriod(val label: String) {
    MONTH("Месяц"),
    QUARTER("3 месяца"),
    YEAR("Год");

    fun range(today: LocalDate = LocalDate.now()): Pair<LocalDate, LocalDate> = when (this) {
        MONTH -> DateRanges.currentMonth(today)
        QUARTER -> DateRanges.lastDays(90, today)
        YEAR -> DateRanges.lastDays(365, today)
    }
}

data class StatisticsUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val period: StatPeriod = StatPeriod.MONTH,
    val categorySpend: List<CategorySpend> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0
) {
    val total: Double get() = if (type == TransactionType.EXPENSE) totalExpense else totalIncome
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val typeFilter = MutableStateFlow(TransactionType.EXPENSE)
    private val periodFilter = MutableStateFlow(StatPeriod.MONTH)

    private val categorySpend = combine(typeFilter, periodFilter) { type, period -> type to period }
        .flatMapLatest { (type, period) ->
            val (start, end) = period.range()
            transactionRepository.observeSpendByCategory(type, start, end)
        }

    private val totals = periodFilter.flatMapLatest { period ->
        val (start, end) = period.range()
        combine(
            transactionRepository.observeTotal(TransactionType.INCOME, start, end),
            transactionRepository.observeTotal(TransactionType.EXPENSE, start, end)
        ) { income, expense -> income to expense }
    }

    val uiState: StateFlow<StatisticsUiState> = combine(
        typeFilter,
        periodFilter,
        categorySpend,
        totals
    ) { type, period, spend, total ->
        StatisticsUiState(
            type = type,
            period = period,
            categorySpend = spend,
            totalIncome = total.first,
            totalExpense = total.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatisticsUiState()
    )

    fun setType(type: TransactionType) {
        typeFilter.value = type
    }

    fun setPeriod(period: StatPeriod) {
        periodFilter.value = period
    }
}
