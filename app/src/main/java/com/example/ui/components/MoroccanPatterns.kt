package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws an authentic 8-pointed Moroccan star (Khatem) at a given center point.
 */
fun DrawScope.drawMoroccanStar(
    centerX: Float,
    centerY: Float,
    outerRadius: Float,
    innerRadius: Float = outerRadius * 0.52f,
    color: Color,
    strokeWidth: Float = 1.5f
) {
    val path = Path()
    val numPoints = 16
    val angleStep = (2 * PI / numPoints).toFloat()

    for (i in 0 until numPoints) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = i * angleStep - (PI / 2).toFloat()
        val x = centerX + radius * cos(angle)
        val y = centerY + radius * sin(angle)

        if (i == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()

    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth)
    )
}

/**
 * A subtle repeating Moroccan Zellige geometric pattern canvas.
 */
@Composable
fun MoroccanZelligePattern(
    modifier: Modifier = Modifier,
    patternColor: Color = DeepGreenPrimary,
    accentColor: Color = TerracottaSecondary,
    alpha: Float = 0.08f,
    tileRadiusDp: Dp = 24.dp
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val tileRadius = tileRadiusDp.toPx()
        val stepX = tileRadius * 3.2f
        val stepY = tileRadius * 3.2f

        val cols = (size.width / stepX).toInt() + 2
        val rows = (size.height / stepY).toInt() + 2

        for (col in -1..cols) {
            for (row in -1..rows) {
                val cx = col * stepX + (if (row % 2 == 1) stepX / 2f else 0f)
                val cy = row * stepY

                // Alternate between DeepGreen and Terracotta stars in grid
                val isAccent = (col + row) % 2 == 0
                val colorToUse = if (isAccent) patternColor.copy(alpha = alpha) else accentColor.copy(alpha = alpha * 0.85f)

                drawMoroccanStar(
                    centerX = cx,
                    centerY = cy,
                    outerRadius = tileRadius,
                    color = colorToUse,
                    strokeWidth = 1.5f
                )

                // Connecting diagonal diamond grid lines
                val halfStep = stepX / 2f
                val nextCy = cy + stepY / 2f

                drawLine(
                    color = colorToUse.copy(alpha = alpha * 0.6f),
                    start = androidx.compose.ui.geometry.Offset(cx, cy),
                    end = androidx.compose.ui.geometry.Offset(cx + halfStep, nextCy),
                    strokeWidth = 1f
                )
                drawLine(
                    color = colorToUse.copy(alpha = alpha * 0.6f),
                    start = androidx.compose.ui.geometry.Offset(cx, cy),
                    end = androidx.compose.ui.geometry.Offset(cx - halfStep, nextCy),
                    strokeWidth = 1f
                )
            }
        }
    }
}

/**
 * Decorative horizontal border strip with Moroccan geometric diamonds & star motifs.
 */
@Composable
fun MoroccanBorderFrieze(
    modifier: Modifier = Modifier,
    color: Color = SandAccent,
    alpha: Float = 0.8f,
    height: Dp = 10.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val h = size.height
        val w = size.width
        val step = h * 1.6f
        val numSteps = (w / step).toInt() + 2

        val path = Path()
        for (i in 0..numSteps) {
            val x = i * step
            // Draw zigzag / diamond interlocking path
            path.moveTo(x, h / 2f)
            path.lineTo(x + step / 2f, 0f)
            path.lineTo(x + step, h / 2f)
            path.lineTo(x + step / 2f, h)
            path.close()
        }

        drawPath(
            path = path,
            color = color.copy(alpha = alpha * 0.35f),
            style = Stroke(width = 1.2f)
        )

        // Center line accent
        drawLine(
            color = color.copy(alpha = alpha),
            start = androidx.compose.ui.geometry.Offset(0f, h / 2f),
            end = androidx.compose.ui.geometry.Offset(w, h / 2f),
            strokeWidth = 1.5f
        )
    }
}

/**
 * A wrapper Box providing the signature Cream Background with optional subtle Zellige overlay.
 */
@Composable
fun MoroccanBackgroundBox(
    modifier: Modifier = Modifier,
    showPattern: Boolean = true,
    patternAlpha: Float = 0.06f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        if (showPattern) {
            MoroccanZelligePattern(
                patternColor = DeepGreenPrimary,
                accentColor = TerracottaSecondary,
                alpha = patternAlpha
            )
        }
        content()
    }
}
