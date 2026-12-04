package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class RadarAxisMetric(
    val label: String,
    val scoreRatio: Float, // 0f..1f
    val displayScore: String,
)

@Composable
fun TierRadarChart(
    axes: List<RadarAxisMetric>,
    modifier: Modifier = Modifier,
) {
    if (axes.size < 3) return
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.tertiary

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.size(210.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = (size.minDimension / 2f) * 0.84f
            val n = axes.size

            fun vertex(axisIndex: Int, r: Float): Offset {
                val angle = -PI / 2.0 + (2.0 * PI * axisIndex) / n
                return Offset(
                    x = cx + (r * cos(angle)).toFloat(),
                    y = cy + (r * sin(angle)).toFloat(),
                )
            }

            // Concentric spider rings (25%, 50%, 75%, 100%)
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { ring ->
                val ringPath = Path()
                for (i in 0 until n) {
                    val pt = vertex(i, radius * ring)
                    if (i == 0) ringPath.moveTo(pt.x, pt.y) else ringPath.lineTo(pt.x, pt.y)
                }
                ringPath.close()
                drawPath(
                    path = ringPath,
                    color = gridColor,
                    style = Stroke(width = if (ring == 1f) 2f else 1.2f),
                )
            }

            // Axis spokes
            for (i in 0 until n) {
                drawLine(
                    color = gridColor,
                    start = Offset(cx, cy),
                    end = vertex(i, radius),
                    strokeWidth = 1.2f,
                )
            }

            // Score polygon
            val dataPath = Path()
            axes.forEachIndexed { idx, metric ->
                val pt = vertex(idx, radius * metric.scoreRatio.coerceIn(0.12f, 1f))
                if (idx == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
            }
            dataPath.close()

            drawPath(
                path = dataPath,
                color = accentColor.copy(alpha = 0.24f),
            )
            drawPath(
                path = dataPath,
                color = primaryColor,
                style = Stroke(width = 3.dp.toPx()),
            )

            // Dots on vertices
            axes.forEachIndexed { idx, metric ->
                val pt = vertex(idx, radius * metric.scoreRatio.coerceIn(0.12f, 1f))
                drawCircle(
                    color = accentColor,
                    radius = 4.5.dp.toPx(),
                    center = pt,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            axes.forEach { metric ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = metric.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = metric.displayScore,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
