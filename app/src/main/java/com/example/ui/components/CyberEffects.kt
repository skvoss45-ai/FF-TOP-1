package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberGlass
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan

/**
 * Atmospheric cyberpunk grid and radial ambient glow background.
 */
fun Modifier.cyberGridBackground(): Modifier = this
    .background(CyberObsidian)
    .drawBehind {
        // Subtle radial ambient highlights
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonCyan.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.12f),
                radius = size.width * 0.75f
            ),
            radius = size.width * 0.75f,
            center = Offset(size.width * 0.15f, size.height * 0.12f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricPurple.copy(alpha = 0.11f), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.45f),
                radius = size.width * 0.8f
            ),
            radius = size.width * 0.8f,
            center = Offset(size.width * 0.88f, size.height * 0.45f)
        )

        // Subtle perspective tech grid lines
        val step = 36.dp.toPx()
        val lineColor = NeonCyan.copy(alpha = 0.045f)
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)
            )
            x += step
        }
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
            y += step
        }
    }

/**
 * Glassmorphic neon-bordered container modifier.
 */
fun Modifier.cyberGlassCard(
    borderColor: Color,
    cornerRadius: Dp = 18.dp,
    borderWidth: Dp = 1.2.dp,
    fillAlpha: Float = 0.86f
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                CyberGlass.copy(alpha = fillAlpha),
                Color(0xFF0C0F19).copy(alpha = fillAlpha)
            )
        )
    )
    .border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = listOf(
                borderColor.copy(alpha = 0.85f),
                borderColor.copy(alpha = 0.25f),
                borderColor.copy(alpha = 0.70f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Continuous smooth diagonal light-shimmer sweep across premium item cards.
 */
fun Modifier.diagonalShimmer(
    accentColor: Color,
    durationMillis: Int = 2600,
    delayOffsetFraction: Float = 0f
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "card_shimmer")
    val rawProgress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )
    val phase = ((rawProgress + 0.6f + delayOffsetFraction * 2.2f) % 2.2f) - 0.6f

    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val startX = w * phase
        val bandWidth = w * 0.55f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    accentColor.copy(alpha = 0.08f),
                    Color.White.copy(alpha = 0.16f),
                    accentColor.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                start = Offset(startX - bandWidth, 0f),
                end = Offset(startX + bandWidth, h)
            )
        )
    }
}
