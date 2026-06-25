package com.familyfinance.app.ui.screens.transaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyfinance.app.data.local.entity.CategoryEntity
import com.familyfinance.app.data.local.entity.MemberEntity
import com.familyfinance.app.data.local.entity.TransactionEntity
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.repository.CategoryRepository
import com.familyfinance.app.data.repository.MemberRepository
import com.familyfinance.app.data.repository.TransactionRepository
import com.familyfinance.app.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AddEditUiState(
    val isEditing: Boolean = false,
    val amount: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val allCategories: List<CategoryEntity> = emptyList(),
    val members: List<MemberEntity> = emptyList(),
    val selectedCategoryId: Long? = null,
    val selectedMemberId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val saved: Boolean = false
) {
    val categoriesForType: List<CategoryEntity>
        get() = allCategories.filter { it.type == type }

    val parsedAmount: Double?
        get() = amount.replace(',', '.').toDoubleOrNull()

    val canSave: Boolean
        get() = (parsedAmount ?: 0.0) > 0.0 && selectedCategoryId != null && selectedMemberId != null
}

@HiltViewModel
class AddEditTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val memberRepository: MemberRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val editingId: Long = savedStateHandle.get<Long>(Routes.ARG_TRANSACTION_ID) ?: -1L

    private val _uiState = MutableStateFlow(AddEditUiState(isEditing = editingId > 0))
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Если редактируем существующую операцию — подгружаем её данные.
            val existing = if (editingId > 0) transactionRepository.getById(editingId) else null
            existing?.let { tx ->
                _uiState.value = _uiState.value.copy(
                    amount = formatAmount(tx.amount),
                    type = tx.type,
                    selectedCategoryId = tx.categoryId,
                    selectedMemberId = tx.memberId,
                    date = tx.date,
                    note = tx.note
                )
            }
        }
        viewModelScope.launch {
            combine(
                categoryRepository.observeAll(),
                memberRepository.observeAll()
            ) { categories, members -> categories to members }
                .collect { (categories, members) ->
                    val current = _uiState.value
                    _uiState.value = current.copy(
                        allCategories = categories,
                        members = members,
                        selectedCategoryId = ensureCategorySelected(current.selectedCategoryId, categories, current.type),
                        selectedMemberId = current.selectedMemberId ?: members.firstOrNull()?.id
                    )
                }
        }
    }

    private fun ensureCategorySelected(
        current: Long?,
        categories: List<CategoryEntity>,
        type: TransactionType
    ): Long? {
        val forType = categories.filter { it.type == type }
        return if (current != null && forType.any { it.id == current }) current
        else forType.firstOrNull()?.id
    }

    fun onAmountChange(value: String) {
        _uiState.value = _uiState.value.copy(amount = value.filter { it.isDigit() || it == '.' || it == ',' })
    }

    fun onTypeChange(type: TransactionType) {
        val state = _uiState.value
        _uiState.value = state.copy(
            type = type,
            selectedCategoryId = ensureCategorySelected(null, state.allCategories, type)
        )
    }

    fun onCategorySelected(id: Long) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = id)
    }

    fun onMemberSelected(id: Long) {
        _uiState.value = _uiState.value.copy(selectedMemberId = id)
    }

    fun onDateChange(date: LocalDate) {
        _uiState.value = _uiState.value.copy(date = date)
    }

    fun onNoteChange(note: String) {
        _uiState.value = _uiState.value.copy(note = note)
    }

    fun save() {
        val state = _uiState.value
        val amount = state.parsedAmount ?: return
        val categoryId = state.selectedCategoryId ?: return
        val memberId = state.selectedMemberId ?: return
        viewModelScope.launch {
            transactionRepository.save(
                TransactionEntity(
                    id = if (editingId > 0) editingId else 0,
                    amount = amount,
                    type = state.type,
                    categoryId = categoryId,
                    memberId = memberId,
                    date = state.date,
                    note = state.note.trim()
                )
            )
            _uiState.value = _uiState.value.copy(saved = true)
        }
    }

    fun delete() {
        if (editingId <= 0) return
        viewModelScope.launch {
            transactionRepository.getById(editingId)?.let { transactionRepository.delete(it) }
            _uiState.value = _uiState.value.copy(saved = true)
        }
    }

    private fun formatAmount(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}
