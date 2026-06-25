package com.familyfinance.app.ui.screens.budgets

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.familyfinance.app.data.local.query.BudgetStatus
import com.familyfinance.app.ui.components.CategoryIconBadge
import com.familyfinance.app.ui.components.EmptyState
import com.familyfinance.app.ui.components.ScreenScaffold
import com.familyfinance.app.ui.theme.ExpenseRed
import com.familyfinance.app.ui.theme.IncomeGreen
import com.familyfinance.app.ui.theme.WarningAmber
import com.familyfinance.app.util.Formatters

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BudgetsScreen(
    contentPadding: PaddingValues,
    viewModel: BudgetsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var editingCategoryId by remember { mutableStateOf<Long?>(null) }
    var pendingDelete by remember { mutableStateOf<BudgetStatus?>(null) }

    ScreenScaffold(
        title = "Бюджет на месяц",
        contentPadding = contentPadding,
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingCategoryId = null
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить лимит")
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Всего по лимитам", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${Formatters.money(state.totalSpent)} из ${Formatters.money(state.totalLimit)}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (state.statuses.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.AccountBalanceWallet,
                        title = "Лимиты не заданы",
                        subtitle = "Задайте месячный лимит по категории расходов, нажав «+»"
                    )
                }
            } else {
                items(state.statuses, key = { it.budget.id }) { status ->
                    BudgetRow(
                        status = status,
                        modifier = Modifier.combinedClickable(
                            onClick = {
                                editingCategoryId = status.budget.categoryId
                                showDialog = true
                            },
                            onLongClick = { pendingDelete = status }
                        )
                    )
                }
            }
        }
    }

    if (showDialog) {
        BudgetDialog(
            expenseCategories = state.expenseCategories,
            initialCategoryId = editingCategoryId,
            initialLimit = state.statuses.firstOrNull { it.budget.categoryId == editingCategoryId }
                ?.budget?.limitAmount,
            onDismiss = { showDialog = false },
            onConfirm = { categoryId, amount ->
                viewModel.setLimit(categoryId, amount)
                showDialog = false
            }
        )
    }

    pendingDelete?.let { status ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить лимит?") },
            text = { Text("Лимит по категории «${status.categoryName}» будет удалён.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeBudget(status)
                    pendingDelete = null
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun BudgetRow(status: BudgetStatus, modifier: Modifier = Modifier) {
    val limit = status.budget.limitAmount
    val fraction = if (limit > 0) (status.spent / limit).toFloat() else 0f
    val barColor = when {
        fraction >= 1f -> ExpenseRed
        fraction >= 0.8f -> WarningAmber
        else -> IncomeGreen
    }
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                CategoryIconBadge(iconKey = status.categoryIcon, colorArgb = status.categoryColor, size = 36)
                Text(
                    text = status.categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${Formatters.money(status.spent)} / ${Formatters.money(limit)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = barColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
            LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = barColor
            )
            if (fraction >= 1f) {
                Text(
                    text = "Превышение на ${Formatters.money(status.spent - limit)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ExpenseRed
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BudgetDialog(
    expenseCategories: List<com.familyfinance.app.data.local.entity.CategoryEntity>,
    initialCategoryId: Long?,
    initialLimit: Double?,
    onDismiss: () -> Unit,
    onConfirm: (Long, Double) -> Unit
) {
    var selectedCategoryId by remember { mutableStateOf(initialCategoryId ?: expenseCategories.firstOrNull()?.id) }
    var amount by remember {
        mutableStateOf(initialLimit?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
    }
    val parsed = amount.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialCategoryId != null) "Изменить лимит" else "Новый лимит") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Категория", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    expenseCategories.forEach { category ->
                        FilterChip(
                            selected = selectedCategoryId == category.id,
                            onClick = { selectedCategoryId = category.id },
                            label = { Text(category.name) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    label = { Text("Лимит, ₽") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val id = selectedCategoryId
                    if (id != null && parsed != null && parsed > 0) onConfirm(id, parsed)
                },
                enabled = selectedCategoryId != null && (parsed ?: 0.0) > 0.0
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
