package com.example.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp

/**
 * Applies a frosted glass background effect behind a component while keeping
 * child content sharp on top.
 */
fun Modifier.liquidGlass(
    cornerRadius: Dp = 28.dp,
    glassIntensity: Float = 0.8f,
    containerColor: Color = Color(0xFF141720),
    shape: Shape? = null,
): Modifier {
    val intensity = glassIntensity.coerceIn(0f, 1f)
    return this.drawBehind {
        val radius = cornerRadius.toPx().coerceAtMost(minOf(size.width, size.height) / 2f)
        val corner = CornerRadius(radius, radius)

        // 1. Translucent dark glass background fill
        drawRoundRect(
            color = containerColor.copy(alpha = lerp(0.55f, 0.82f, intensity)),
            cornerRadius = corner,
        )

        // 2. Glossy top specular highlight
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = lerp(0.22f, 0.45f, intensity)),
                    Color.White.copy(alpha = 0.05f),
                    Color.Transparent,
                ),
                endY = size.height * 0.45f,
            ),
            cornerRadius = corner,
        )

        // 3. Inset refractive border edge so clipping never cuts off the stroke
        val strokeWidth = 1.25.dp.toPx()
        val halfStroke = strokeWidth / 2f
        if (size.width > strokeWidth && size.height > strokeWidth) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = lerp(0.35f, 0.72f, intensity)),
                        Color.White.copy(alpha = 0.10f),
                    ),
                ),
                topLeft = Offset(halfStroke, halfStroke),
                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                cornerRadius = CornerRadius(
                    (radius - halfStroke).coerceAtLeast(0f),
                    (radius - halfStroke).coerceAtLeast(0f),
                ),
                style = Stroke(width = strokeWidth),
            )
        }
    }
}