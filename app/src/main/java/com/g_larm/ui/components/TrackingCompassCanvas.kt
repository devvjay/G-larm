package com.g_larm.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun TrackingCompassCanvas(
    modifier: Modifier = Modifier
) {
    val ringColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    val sweepColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
    val accentColor = MaterialTheme.colorScheme.primary

    val transition = rememberInfiniteTransition(label = "sweep")
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweepAngle"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = (minOf(size.width, size.height) / 2f) - 16.dp.toPx()

            // Outer ring
            drawCircle(
                color = ringColor,
                radius = maxRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Middle ring
            drawCircle(
                color = ringColor,
                radius = maxRadius * 0.65f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Inner ring
            drawCircle(
                color = ringColor,
                radius = maxRadius * 0.35f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Radar sweep arc
            drawArc(
                color = sweepColor,
                startAngle = sweepAngle,
                sweepAngle = 45f,
                useCenter = true,
                topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
                size = androidx.compose.ui.geometry.Size(maxRadius * 2, maxRadius * 2)
            )

            // Center target pin
            drawCircle(
                color = accentColor,
                radius = 6.dp.toPx(),
                center = center
            )
        }
    }
}
