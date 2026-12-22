package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppStrings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrientationSensorCard(
    strings: AppStrings,
    sensorAngle: Int,
    displayRotationDegrees: Int,
    isTablet: Boolean,
    modifier: Modifier = Modifier,
) {
    val effectiveAngle = if (sensorAngle in 0..359) sensorAngle else displayRotationDegrees
    val animatedAngle by animateFloatAsState(
        targetValue = effectiveAngle.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "device_tilt_angle",
    )

    val postureLabel = when {
        sensorAngle == -1 && displayRotationDegrees == 90 -> strings.postureLandscapeLeft
        sensorAngle == -1 && displayRotationDegrees == 270 -> strings.postureLandscapeRight
        sensorAngle == -1 && displayRotationDegrees == 180 -> strings.postureReversePortrait
        sensorAngle == -1 -> strings.posturePortrait
        effectiveAngle in 45..134 -> strings.postureLandscapeRight
        effectiveAngle in 135..224 -> strings.postureReversePortrait
        effectiveAngle in 225..314 -> strings.postureLandscapeLeft
        else -> strings.posturePortrait
    }

    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant
    val secondary = MaterialTheme.colorScheme.secondary
    val surfaceHigh = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(110.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension / 2f - 8f

                    // Compass ring background
                    drawCircle(
                        color = surfaceHigh,
                        radius = radius,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = outline,
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    // Cardinal tick marks (0°, 90°, 180°, 270°)
                    for (deg in listOf(0, 90, 180, 270)) {
                        val rad = (deg - 90) * PI / 180.0
                        val startR = radius - 10.dp.toPx()
                        val endR = radius - 2.dp.toPx()
                        drawLine(
                            color = if (deg == 90 || deg == 270) primary else outline,
                            start = Offset(
                                (cx + cos(rad) * startR).toFloat(),
                                (cy + sin(rad) * startR).toFloat(),
                            ),
                            end = Offset(
                                (cx + cos(rad) * endR).toFloat(),
                                (cy + sin(rad) * endR).toFloat(),
                            ),
                            strokeWidth = if (deg == 90 || deg == 270) 3.dp.toPx() else 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Active angle arc
                    drawArc(
                        color = primary,
                        startAngle = -90f,
                        sweepAngle = animatedAngle,
                        useCenter = false,
                        topLeft = Offset(cx - radius, cy - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                    )

                    // Rotating phone/tablet silhouette
                    rotate(degrees = animatedAngle, pivot = Offset(cx, cy)) {
                        val deviceW = if (isTablet) 46.dp.toPx() else 32.dp.toPx()
                        val deviceH = if (isTablet) 60.dp.toPx() else 56.dp.toPx()
                        val left = cx - deviceW / 2f
                        val top = cy - deviceH / 2f
                        drawRoundRect(
                            color = primary.copy(alpha = 0.22f),
                            topLeft = Offset(left, top),
                            size = Size(deviceW, deviceH),
                            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                        )
                        drawRoundRect(
                            color = primary,
                            topLeft = Offset(left, top),
                            size = Size(deviceW, deviceH),
                            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                            style = Stroke(width = 2.5.dp.toPx()),
                        )
                        // Top notch/camera dot indicator
                        drawCircle(
                            color = secondary,
                            radius = 2.5.dp.toPx(),
                            center = Offset(cx, top + 6.dp.toPx()),
                        )
                        // Bottom home indicator bar
                        drawLine(
                            color = Color.White.copy(alpha = 0.7f),
                            start = Offset(cx - 6.dp.toPx(), top + deviceH - 5.dp.toPx()),
                            end = Offset(cx + 6.dp.toPx(), top + deviceH - 5.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = strings.liveSensorTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.liveSensorSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "${effectiveAngle}°",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = postureLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}
