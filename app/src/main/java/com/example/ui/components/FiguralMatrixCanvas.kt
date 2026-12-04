package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FiguralMatrixSpec
import com.example.model.MatrixCell
import com.example.model.MatrixShape
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FiguralMatrixBoard(
    spec: FiguralMatrixSpec,
    modifier: Modifier = Modifier,
) {
    val strokeColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.secondary
    val boxBorder = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 320.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (col in 0 until 3) {
                    val cell = spec.cells.getOrNull(row * 3 + col)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(
                                color = if (cell == null) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                shape = RoundedCornerShape(10.dp),
                            )
                            .border(
                                width = if (cell == null) 2.dp else 1.dp,
                                color = if (cell == null) accentColor else boxBorder,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .padding(6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (cell == null) {
                            Text(
                                text = "?",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                            )
                        } else {
                            MatrixCellCanvas(cell = cell, color = strokeColor)
                        }
                    }
                }
            }
            if (row < 2) Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun MatrixOptionPreview(
    cell: MatrixCell,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(8.dp),
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        MatrixCellCanvas(cell = cell, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun MatrixCellCanvas(
    cell: MatrixCell,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val count = cell.count.coerceIn(1, 3)
        val unitSize = when (count) {
            1 -> size.minDimension * 0.56f
            2 -> size.minDimension * 0.36f
            else -> size.minDimension * 0.27f
        }
        val centers = when (count) {
            1 -> listOf(Offset(size.width / 2f, size.height / 2f))
            2 -> listOf(
                Offset(size.width * 0.30f, size.height * 0.5f),
                Offset(size.width * 0.70f, size.height * 0.5f),
            )
            else -> listOf(
                Offset(size.width * 0.50f, size.height * 0.28f),
                Offset(size.width * 0.28f, size.height * 0.70f),
                Offset(size.width * 0.72f, size.height * 0.70f),
            )
        }
        val style = if (cell.filled) Fill else Stroke(width = 2.6.dp.toPx())
        centers.forEach { center ->
            rotate(degrees = cell.rotationDeg.toFloat(), pivot = center) {
                drawMatrixShape(cell.shape, center, unitSize, color, style)
            }
        }
    }
}

private fun DrawScope.drawMatrixShape(
    shape: MatrixShape,
    center: Offset,
    diameter: Float,
    color: Color,
    style: androidx.compose.ui.graphics.drawscope.DrawStyle,
) {
    val r = diameter / 2f
    when (shape) {
        MatrixShape.CIRCLE -> {
            drawCircle(color = color, radius = r, center = center, style = style)
        }
        MatrixShape.SQUARE -> {
            drawRect(
                color = color,
                topLeft = Offset(center.x - r, center.y - r),
                size = Size(diameter, diameter),
                style = style,
            )
        }
        MatrixShape.TRIANGLE -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r, center.y + r * 0.85f)
                lineTo(center.x - r, center.y + r * 0.85f)
                close()
            }
            drawPath(path = path, color = color, style = style)
        }
        MatrixShape.DIAMOND -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r, center.y)
                lineTo(center.x, center.y + r)
                lineTo(center.x - r, center.y)
                close()
            }
            drawPath(path = path, color = color, style = style)
        }
        MatrixShape.PLUS -> {
            val arm = r * 0.36f
            val path = Path().apply {
                moveTo(center.x - arm, center.y - r)
                lineTo(center.x + arm, center.y - r)
                lineTo(center.x + arm, center.y - arm)
                lineTo(center.x + r, center.y - arm)
                lineTo(center.x + r, center.y + arm)
                lineTo(center.x + arm, center.y + arm)
                lineTo(center.x + arm, center.y + r)
                lineTo(center.x - arm, center.y + r)
                lineTo(center.x - arm, center.y + arm)
                lineTo(center.x - r, center.y + arm)
                lineTo(center.x - r, center.y - arm)
                lineTo(center.x - arm, center.y - arm)
                close()
            }
            drawPath(path = path, color = color, style = style)
        }
        MatrixShape.STAR -> {
            val path = Path()
            val innerR = r * 0.45f
            for (i in 0 until 10) {
                val angle = Math.toRadians((i * 36 - 90).toDouble())
                val rad = if (i % 2 == 0) r else innerR
                val px = center.x + (rad * cos(angle)).toFloat()
                val py = center.y + (rad * sin(angle)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path = path, color = color, style = style)
        }
    }
}
