package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp
import com.example.engine.Cpns2026Catalog
import com.example.model.StudySessionRecord

@Composable
fun ScoreTrendChart(
    sessions: List<StudySessionRecord>,
    modifier: Modifier = Modifier,
) {
    val skdSessions = sessions
        .filter { it.totalScore > 0L }
        .take(7)
        .reversed()

    if (skdSessions.isEmpty()) return

    val primaryColor = MaterialTheme.colorScheme.primary
    val passColor = MaterialTheme.colorScheme.tertiary
    val warnColor = MaterialTheme.colorScheme.secondary
    val lineColor = MaterialTheme.colorScheme.error

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Tren Skor Tryout (Target 391+)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Garis merah = Median 391",
                style = MaterialTheme.typography.labelSmall,
                color = lineColor,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(vertical = 4.dp)
        ) {
            val maxScore = 550f
            val targetY = size.height * (1f - (Cpns2026Catalog.MEDIAN_COMPETITIVE_SCORE / maxScore))
            drawLine(
                color = lineColor.copy(alpha = 0.7f),
                start = Offset(0f, targetY),
                end = Offset(size.width, targetY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
            )

            val slotWidth = size.width / skdSessions.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.52f).coerceAtMost(44.dp.toPx())
            skdSessions.forEachIndexed { idx, record ->
                val ratio = (record.totalScore.toFloat() / maxScore).coerceIn(0.05f, 1f)
                val barHeight = size.height * ratio
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight
                val barColor = when {
                    record.totalScore >= Cpns2026Catalog.MEDIAN_COMPETITIVE_SCORE && record.passedGate -> passColor
                    record.passedGate -> primaryColor
                    else -> warnColor
                }
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            skdSessions.forEach { rec ->
                Text(
                    text = "${rec.totalScore}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
