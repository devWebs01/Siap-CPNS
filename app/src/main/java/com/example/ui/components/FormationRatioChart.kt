package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.FormationMappingEngine
import com.example.engine.MappedPositionRecommendation
import com.example.model.RatioCompetitionTier

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormationRatioChart(
    items: List<MappedPositionRecommendation>,
    modifier: Modifier = Modifier,
) {
    val displayItems = items.take(5)
    if (displayItems.isEmpty()) return

    val maxRatio = (displayItems.maxOfOrNull { it.avgHistoricalRatio } ?: 20.0).coerceAtLeast(10.0)

    EditorialCard(modifier = modifier) {
        Text(
            text = "Peta Perbandingan Rasio Pelamar (2021–2024)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Batang pendek menandakan lebih sedikit pelamar per kursi, sehingga peluang masuk 3x formasi lebih besar.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            displayItems.forEach { rec ->
                val barColor = when (rec.competitionTier) {
                    RatioCompetitionTier.SANGAT_LONGGAR -> MaterialTheme.colorScheme.tertiary
                    RatioCompetitionTier.MINIM_PESAING -> MaterialTheme.colorScheme.primary
                    RatioCompetitionTier.SEDANG -> MaterialTheme.colorScheme.secondary
                    RatioCompetitionTier.KETAT -> MaterialTheme.colorScheme.error
                }
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                val tickColor = MaterialTheme.colorScheme.outlineVariant
                val fraction = (rec.avgHistoricalRatio / maxRatio).toFloat().coerceIn(0.08f, 1f)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${rec.position.positionTitle.substringBefore(" (")} di ${rec.institution.name.substringBefore(" (")}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${FormationMappingEngine.formatRatio(rec.avgHistoricalRatio)} (${rec.passingChancePct}%)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = barColor,
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    ) {
                        val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset.Zero,
                            size = Size(size.width, size.height),
                            cornerRadius = corner,
                        )
                        // Subtle 25%, 50%, 75% reference ticks
                        listOf(0.25f, 0.5f, 0.75f).forEach { mark ->
                            val x = size.width * mark
                            drawLine(
                                color = tickColor,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.dp.toPx(),
                            )
                        }
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset.Zero,
                            size = Size(size.width * fraction, size.height),
                            cornerRadius = corner,
                        )
                    }
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RatioLegendDot("Sangat longgar (≤1:8)", MaterialTheme.colorScheme.tertiary)
            RatioLegendDot("Minim pesaing (≤1:18)", MaterialTheme.colorScheme.primary)
            RatioLegendDot("Sedang (≤1:35)", MaterialTheme.colorScheme.secondary)
            RatioLegendDot("Ketat (>1:35)", MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun RatioLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
