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
import com.example.unturist.ui.theme.UnTouristPrimitives

enum class CrowdLevel(val label: String, val dotColor: Color) {
    CALMO("Calmo", UnTouristPrimitives.Success700),
    MODERADO("Moderado", UnTouristPrimitives.Amber700),
    MOVIMENTADO("Movimentado", UnTouristPrimitives.Red600);

    companion object {
        fun fromString(value: String): CrowdLevel? = entries.find {
            it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true)
        }
    }
}

@Composable
fun AffluenceArcGauge(
    currentLevel: CrowdLevel?,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 16.dp,
    inactiveColor: Color = UnTouristPrimitives.Sand300
) {
    // Diferir a leitura de State<Color> para o Canvas evita recomposições durante a animação
    val segmentColors = CrowdLevel.entries.map { level ->
        animateColorAsState(
            targetValue = if (level == currentLevel) level.dotColor else inactiveColor,
            label = "affluence_arc_${level.name}"
        )
    }

    val statusDescription = currentLevel?.label ?: "Sem relatos recentes"

    Canvas(
        modifier = modifier
            .size(130.dp)
            .semantics { contentDescription = "Nível de afluência: $statusDescription" }
    ) {
        val strokePx = strokeWidth.toPx()
        val arcDiameter = (size.minDimension - strokePx).coerceAtLeast(0f)
        val topLeft = Offset(
            x = (size.width - arcDiameter) / 2f,
            y = (size.height - arcDiameter) / 2f
        )
        val arcSize = Size(arcDiameter, arcDiameter)
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)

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
