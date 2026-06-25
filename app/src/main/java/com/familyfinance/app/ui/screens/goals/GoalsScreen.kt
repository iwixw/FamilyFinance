package com.familyfinance.app.ui.screens.goals

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.familyfinance.app.data.local.entity.GoalEntity
import com.familyfinance.app.ui.components.EmptyState
import com.familyfinance.app.ui.components.ScreenScaffold
import com.familyfinance.app.ui.util.ColorPalette
import com.familyfinance.app.ui.util.toColor
import com.familyfinance.app.util.Formatters
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GoalsScreen(
    contentPadding: PaddingValues,
    viewModel: GoalsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditor by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var contributeTo by remember { mutableStateOf<GoalEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<GoalEntity?>(null) }

    ScreenScaffold(
        title = "Цели накопления",
        contentPadding = contentPadding,
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingGoal = null
                showEditor = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Новая цель")
            }
        }
    ) {
        if (state.goals.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.Savings,
                title = "Целей пока нет",
                subtitle = "Создайте цель — например, «Отпуск» — и откладывайте на неё"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.goals, key = { it.id }) { goal ->
                    GoalCard(
                        goal = goal,
                        onContribute = { contributeTo = goal },
                        modifier = Modifier.combinedClickable(
                            onClick = {
                                editingGoal = goal
                                showEditor = true
                            },
                            onLongClick = { pendingDelete = goal }
                        )
                    )
                }
            }
        }
    }

    if (showEditor) {
        GoalEditorDialog(
            goal = editingGoal,
            onDismiss = { showEditor = false },
            onConfirm = { name, target, color, deadline ->
                viewModel.saveGoal(
                    id = editingGoal?.id ?: 0,
                    name = name,
                    targetAmount = target,
                    colorArgb = color,
                    deadline = deadline
                )
                showEditor = false
            }
        )
    }

    contributeTo?.let { goal ->
        ContributeDialog(
            goal = goal,
            onDismiss = { contributeTo = null },
            onConfirm = { amount ->
                viewModel.contribute(goal.id, amount)
                contributeTo = null
            }
        )
    }

    pendingDelete?.let { goal ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить цель?") },
            text = { Text("Цель «${goal.name}» и её прогресс будут удалены.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGoal(goal)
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
private fun GoalCard(
    goal: GoalEntity,
    onContribute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fraction = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat() else 0f
    val color = goal.colorArgb.toColor()
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(
                    text = "  ${goal.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${(fraction * 100).toInt().coerceAtMost(100)}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            }
            LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = color
            )
            Text(
                text = "${Formatters.money(goal.currentAmount)} из ${Formatters.money(goal.targetAmount)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            goal.deadline?.let {
                Text(
                    text = "Срок: ${Formatters.date(it)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = onContribute) { Text("Пополнить") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun GoalEditorDialog(
    goal: GoalEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Long, LocalDate?) -> Unit
) {
    var name by remember { mutableStateOf(goal?.name ?: "") }
    var target by remember {
        mutableStateOf(
            goal?.targetAmount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: ""
        )
    }
    var color by remember { mutableStateOf(goal?.colorArgb ?: ColorPalette.first()) }
    var deadline by remember { mutableStateOf(goal?.deadline) }
    var showDatePicker by remember { mutableStateOf(false) }
    val parsedTarget = target.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (goal != null) "Изменить цель" else "Новая цель") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    label = { Text("Сумма цели, ₽") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Цвет", style = MaterialTheme.typography.labelMedium)
                ColorPickerRow(selected = color, onSelect = { color = it })
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(deadline?.let { "Срок: ${Formatters.date(it)}" } ?: "Указать срок (необязательно)")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && parsedTarget != null && parsedTarget > 0) {
                        onConfirm(name, parsedTarget, color, deadline)
                    }
                },
                enabled = name.isNotBlank() && (parsedTarget ?: 0.0) > 0.0
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )

    if (showDatePicker) {
        val pickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = (deadline ?: LocalDate.now())
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        deadline = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("ОК") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            }
        ) {
            androidx.compose.material3.DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorPickerRow(selected: Long, onSelect: (Long) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ColorPalette.forEach { argb ->
            val isSelected = argb == selected
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(argb.toColor())
                    .then(
                        if (isSelected) Modifier.border(3.dp, Color.White, CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        else Modifier
                    )
                    .clickable { onSelect(argb) }
            )
        }
    }
}

@Composable
private fun ContributeDialog(
    goal: GoalEntity,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    val parsed = amount.replace(',', '.').toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Пополнить «${goal.name}»") },
        text = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                label = { Text("Сумма пополнения, ₽") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (parsed != null && parsed > 0) onConfirm(parsed) },
                enabled = (parsed ?: 0.0) > 0.0
            ) { Text("Добавить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
