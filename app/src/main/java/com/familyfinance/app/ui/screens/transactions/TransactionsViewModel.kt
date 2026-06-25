package com.familyfinance.app.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyfinance.app.data.local.entity.MemberEntity
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.local.query.TransactionWithDetails
import com.familyfinance.app.data.repository.MemberRepository
import com.familyfinance.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionsUiState(
    val transactions: List<TransactionWithDetails> = emptyList(),
    val members: List<MemberEntity> = emptyList(),
    val selectedMemberId: Long? = null,
    val selectedType: TransactionType? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    memberRepository: MemberRepository
) : ViewModel() {

    private val memberFilter = MutableStateFlow<Long?>(null)
    private val typeFilter = MutableStateFlow<TransactionType?>(null)

    private val filteredTransactions = combine(memberFilter, typeFilter) { m, t -> m to t }
        .flatMapLatest { (m, t) -> transactionRepository.observeFiltered(m, t) }

    val uiState: StateFlow<TransactionsUiState> = combine(
        filteredTransactions,
        memberRepository.observeAll(),
        memberFilter,
        typeFilter
    ) { transactions, members, memberId, type ->
        TransactionsUiState(
            transactions = transactions,
            members = members,
            selectedMemberId = memberId,
            selectedType = type
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState()
    )

    fun setMemberFilter(memberId: Long?) {
        memberFilter.value = memberId
    }

    fun setTypeFilter(type: TransactionType?) {
        typeFilter.value = type
    }

    fun delete(transaction: TransactionWithDetails) {
        viewModelScope.launch {
            transactionRepository.delete(transaction.transaction)
        }
    }
}
