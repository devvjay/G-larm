package com.g_larm.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun MapPreviewCanvas(
    destinationName: String?,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val roadColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    val primaryColor = MaterialTheme.colorScheme.primary

    val transition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by transition.animateFloat(
        initialValue = 20f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )

    val pulseAlpha by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val center = Offset(width / 2f, height / 2f)

                // Draw map grid lines
                val step = 40.dp.toPx()
                var x = 0f
                while (x < width) {
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, height),
                        strokeWidth = 1f
                    )
                    x += step
                }
                var y = 0f
                while (y < height) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f
                    )
                    y += step
                }

                // Draw stylized road curves
                val path1 = Path().apply {
                    moveTo(0f, height * 0.3f)
                    cubicTo(
                        width * 0.3f, height * 0.1f,
                        width * 0.6f, height * 0.8f,
                        width, height * 0.5f
                    )
                }
                drawPath(
                    path = path1,
                    color = roadColor,
                    style = Stroke(width = 8.dp.toPx())
                )

                val path2 = Path().apply {
                    moveTo(width * 0.2f, 0f)
                    cubicTo(
                        width * 0.4f, height * 0.4f,
                        width * 0.5f, height * 0.6f,
                        width * 0.8f, height
                    )
                }
                drawPath(
                    path = path2,
                    color = roadColor,
                    style = Stroke(width = 6.dp.toPx())
                )

                // Draw radar pulse around center target pin
                drawCircle(
                    color = primaryColor.copy(alpha = pulseAlpha),
                    radius = pulseRadius * density,
                    center = center
                )

                drawCircle(
                    color = primaryColor,
                    radius = 8.dp.toPx(),
                    center = center
                )
            }

            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 24.dp)
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ) {
                Text(
                    text = destinationName ?: "Select destination location",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
