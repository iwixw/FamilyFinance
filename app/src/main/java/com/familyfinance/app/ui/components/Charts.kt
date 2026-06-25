package com.familyfinance.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.familyfinance.app.ui.util.toColor

/** Один сектор кольцевой диаграммы. */
data class ChartSlice(
    val label: String,
    val value: Double,
    val colorArgb: Long
)

/**
 * Кольцевая (donut) диаграмма. В центре можно показать произвольный контент
 * через [centerContent] (например, итоговую сумму).
 */
@Composable
fun DonutChart(
    slices: List<ChartSlice>,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 60f,
    centerContent: (@Composable () -> Unit)? = null
) {
    val total = slices.sumOf { it.value }.toFloat()
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            if (total <= 0f) {
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth)
                )
                return@Canvas
            }
            val diameter = minOf(size.width, size.height) - strokeWidth
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )
            val arcSize = Size(diameter, diameter)
            var startAngle = -90f
            slices.forEach { slice ->
                val sweep = (slice.value.toFloat() / total) * 360f
                drawArc(
                    color = slice.colorArgb.toColor(),
                    startAngle = startAngle,
                    sweepAngle = sweep - 1.5f, // небольшой зазор между секторами
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
                startAngle += sweep
            }
        }
        centerContent?.invoke()
    }
}

/** Легенда к диаграмме: цвет, подпись, значение и доля в процентах. */
@Composable
fun ChartLegend(
    slices: List<ChartSlice>,
    valueFormatter: (Double) -> String,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.value }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        slices.forEach { slice ->
            val percent = if (total > 0) (slice.value / total * 100) else 0.0
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .padding(0.dp)
                    ) {
                        Canvas(modifier = Modifier.size(12.dp)) {
                            drawCircle(color = slice.colorArgb.toColor())
                        }
                    }
                    Text(
                        text = "  ${slice.label}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = "${valueFormatter(slice.value)}  ·  ${"%.0f".format(percent)}%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Столбик столбчатой диаграммы. */
data class BarItem(
    val label: String,
    val value: Double,
    val colorArgb: Long
)

/** Простая вертикальная столбчатая диаграмма с подписями под столбцами. */
@Composable
fun BarChart(
    items: List<BarItem>,
    valueFormatter: (Double) -> String,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val maxValue = (items.maxOfOrNull { it.value } ?: 0.0).coerceAtLeast(1.0)
    Row(
        modifier = modifier.height(180.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { item ->
            val fraction = (item.value / maxValue).toFloat().coerceIn(0f, 1f)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (item.value > 0) {
                    Text(
                        text = valueFormatter(item.value),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((140 * fraction).dp.coerceAtLeast(2.dp))
                ) {
                    val color = if (item.colorArgb != 0L) item.colorArgb.toColor() else barColor
                    drawRoundRect(
                        color = color,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
                    )
                }
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
