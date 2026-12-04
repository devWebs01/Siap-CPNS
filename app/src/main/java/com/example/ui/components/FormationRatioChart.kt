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
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SoftBorderLight
import com.example.ui.theme.SoftSlateSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormationRatioChart(
    items: List<MappedPositionRecommendation>,
    modifier: Modifier = Modifier,
) {
    val displayItems = items.take(5)
    if (displayItems.isEmpty()) return

    val maxRatio = (displayItems.maxOfOrNull { it.avgHistoricalRatio } ?: 20.0).coerceAtLeast(10.0)

    EditorialCard(
        modifier = modifier,
        elevation = 1.dp,
    ) {
        Text(
            text = "Peta Perbandingan Rasio Pelamar (Historis 2021–2024)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Batang lebih pendek berarti jumlah pelamar per 1 kursi lebih sedikit sehingga peluang tembus 3x formasi lebih besar.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            displayItems.forEach { rec ->
                val barColor = when (rec.competitionTier) {
                    RatioCompetitionTier.SANGAT_LONGGAR -> EmeraldTertiary
                    RatioCompetitionTier.MINIM_PESAING -> CobaltPrimary
                    RatioCompetitionTier.SEDANG -> AmberSecondary
                    RatioCompetitionTier.KETAT -> ErrorCrimson
                }
                val fraction = (rec.avgHistoricalRatio / maxRatio).toFloat().coerceIn(0.08f, 1f)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${rec.position.positionTitle.substringBefore(" (")} • ${rec.institution.name.substringBefore(" (")}",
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
                            color = SoftSlateSurface,
                            topLeft = Offset.Zero,
                            size = Size(size.width, size.height),
                            cornerRadius = corner,
                        )
                        // Subtle 25%, 50%, 75% reference ticks
                        listOf(0.25f, 0.5f, 0.75f).forEach { mark ->
                            val x = size.width * mark
                            drawLine(
                                color = SoftBorderLight,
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
            RatioLegendDot("Sangat Longgar (<=1:8)", EmeraldTertiary)
            RatioLegendDot("Minim Pesaing (<=1:18)", CobaltPrimary)
            RatioLegendDot("Sedang (<=1:35)", AmberSecondary)
            RatioLegendDot("Ketat (>1:35)", ErrorCrimson)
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
