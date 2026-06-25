package com.familyfinance.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.familyfinance.app.data.local.entity.TransactionType
import com.familyfinance.app.data.local.query.TransactionWithDetails
import com.familyfinance.app.ui.theme.ExpenseRed
import com.familyfinance.app.ui.theme.IncomeGreen
import com.familyfinance.app.util.Formatters

/** Строка одной операции: иконка категории, название, член семьи, сумма. */
@Composable
fun TransactionRow(
    item: TransactionWithDetails,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val tx = item.transaction
    val income = tx.type == TransactionType.INCOME
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryIconBadge(iconKey = item.categoryIcon, colorArgb = item.categoryColor)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.categoryName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            val subtitle = buildString {
                append(item.memberName)
                append(" · ")
                append(Formatters.dateShort(tx.date))
                if (tx.note.isNotBlank()) {
                    append(" · ")
                    append(tx.note)
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
                maxLines = 1
            )
        }
        Text(
            text = Formatters.signedMoney(tx.amount, income),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (income) IncomeGreen else ExpenseRed,
            maxLines = 1,
            softWrap = false
        )
    }
}
