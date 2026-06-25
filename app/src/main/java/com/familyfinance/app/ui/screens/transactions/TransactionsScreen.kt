package com.familyfinance.app.ui.screens.transactions

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.local.query.TransactionWithDetails
import com.familyfinance.app.ui.components.EmptyState
import com.familyfinance.app.ui.components.ScreenScaffold
import com.familyfinance.app.ui.components.TransactionRow

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionsScreen(
    contentPadding: PaddingValues,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    viewModel: TransactionsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<TransactionWithDetails?>(null) }

    ScreenScaffold(
        title = "Операции",
        contentPadding = contentPadding,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTransaction) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить операцию")
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Фильтр по типу.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedType == null,
                    onClick = { viewModel.setTypeFilter(null) },
                    label = { Text("Все") }
                )
                FilterChip(
                    selected = state.selectedType == TransactionType.INCOME,
                    onClick = { viewModel.setTypeFilter(TransactionType.INCOME) },
                    label = { Text("Доходы") }
                )
                FilterChip(
                    selected = state.selectedType == TransactionType.EXPENSE,
                    onClick = { viewModel.setTypeFilter(TransactionType.EXPENSE) },
                    label = { Text("Расходы") }
                )
            }
            // Фильтр по члену семьи.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedMemberId == null,
                    onClick = { viewModel.setMemberFilter(null) },
                    label = { Text("Вся семья") }
                )
                state.members.forEach { member ->
                    FilterChip(
                        selected = state.selectedMemberId == member.id,
                        onClick = { viewModel.setMemberFilter(member.id) },
                        label = { Text(member.name) }
                    )
                }
            }

            if (state.transactions.isEmpty()) {
                EmptyState(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = "Нет операций",
                    subtitle = "Измените фильтр или добавьте новую операцию"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 96.dp)
                ) {
                    items(state.transactions, key = { it.transaction.id }) { item ->
                        TransactionRow(
                            item = item,
                            modifier = Modifier.combinedClickable(
                                onClick = { onEditTransaction(item.transaction.id) },
                                onLongClick = { pendingDelete = item }
                            )
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить операцию?") },
            text = {
                Text("«${item.categoryName}» — ${item.memberName}. Действие нельзя отменить.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(item)
                    pendingDelete = null
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Отмена") }
            }
        )
    }
}
