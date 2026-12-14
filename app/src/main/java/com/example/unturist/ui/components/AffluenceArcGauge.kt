package com.example.unturist.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class CrowdLevel(val label: String, val dotColor: Color) {
    CALMO("Calmo", Color(0xFF4E8E34)),
    MODERADO("Moderado", Color(0xFFB57D1E)),
    MOVIMENTADO("Movimentado", Color(0xFFD94436));

    companion object {
        fun fromString(value: String): CrowdLevel = entries.find {
            it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true)
        } ?: MODERADO
    }
}

@Composable
fun AffluenceArcGauge(
    currentLevel: CrowdLevel,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 16.dp,
    inactiveColor: Color = Color(0xFFDCD2C4)
) {
    // Guarda State<Color> sem delegar com `by` para diferir a leitura para a fase de Draw
    val segmentColors = CrowdLevel.entries.mapIndexed { index, level ->
        animateColorAsState(
            targetValue = if (index <= currentLevel.ordinal) level.dotColor else inactiveColor,
            label = "affluence_arc_${level.name}"
        )
    }

    Canvas(
        modifier = modifier
            .size(130.dp)
            .semantics { contentDescription = "Nível de afluência: ${currentLevel.label}" }
    ) {
        val strokePx = strokeWidth.toPx()
        val arcDiameter = (size.minDimension - strokePx).coerceAtLeast(0f)
        val topLeft = Offset(
            x = (size.width - arcDiameter) / 2f,
            y = (size.height - arcDiameter) / 2f
        )
        val arcSize = Size(arcDiameter, arcDiameter)
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)

        // Simétrico em torno dos 270° (topo): 154°..218°, 238°..302°, 322°..386°
        val startAngle = 154f
        val sweepAngle = 64f
        val gapAngle = 20f

        segmentColors.forEachIndexed { index, colorState ->
            drawArc(
                color = colorState.value,
                startAngle = startAngle + (sweepAngle + gapAngle) * index,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
        }
    }
}

