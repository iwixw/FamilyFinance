package com.familyfinance.app.ui.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyfinance.app.data.local.entity.CategoryEntity
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesUiState(
    val income: List<CategoryEntity> = emptyList(),
    val expense: List<CategoryEntity> = emptyList()
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    val uiState: StateFlow<CategoriesUiState> = categoryRepository.observeAll()
        .map { all ->
            CategoriesUiState(
                income = all.filter { it.type == TransactionType.INCOME },
                expense = all.filter { it.type == TransactionType.EXPENSE }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CategoriesUiState()
        )

    fun saveCategory(
        id: Long,
        name: String,
        type: TransactionType,
        colorArgb: Long,
        iconKey: String
    ) {
        viewModelScope.launch {
            categoryRepository.add(
                CategoryEntity(
                    id = id,
                    name = name.trim(),
                    type = type,
                    colorArgb = colorArgb,
                    iconKey = iconKey
                )
            )
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch { categoryRepository.delete(category) }
    }
}
