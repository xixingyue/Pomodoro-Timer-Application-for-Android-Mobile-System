package com.tomatoclock.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomatoclock.app.ui.theme.*

@Composable
fun TimerRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    isBreak: Boolean,
    isRunning: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 280.dp,
    strokeWidth: Dp = 6.dp,
) {
    val progress = if (totalSeconds > 0) {
        remainingSeconds.toFloat() / totalSeconds.toFloat()
    } else 1f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow,
        ),
        label = "progress",
    )

    val accentColor = if (isBreak) Mint else Tomato
    val trackColor = if (isBreak) MintDim else TomatoDim

    // pulse animation when running
    val pulseScale by animateFloatAsState(
        targetValue = if (isRunning) 1.03f else 1f,
        animationSpec = if (isRunning) {
            infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            )
        } else {
            tween(300)
        },
        label = "pulse",
    )

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timeText = "%02d:%02d".format(mins, secs)

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {

        Canvas(
            modifier = Modifier
                .size(size)
                .scale(pulseScale)
        ) {
            val canvasSize = this.size.minDimension
            val ringWidth = strokeWidth.toPx()
            val topLeft = Offset(
                (this.size.width - canvasSize) / 2 + ringWidth / 2,
                (this.size.height - canvasSize) / 2 + ringWidth / 2,
            )
            val arcSize = Size(canvasSize - ringWidth, canvasSize - ringWidth)

            // track background
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = ringWidth, cap = StrokeCap.Round),
            )

            // progress arc with gradient
            if (animatedProgress > 0f) {
                val sweep = animatedProgress * 360f
                val gradientBrush = Brush.sweepGradient(
                    0f to accentColor.copy(alpha = 0.6f),
                    0.5f to accentColor,
                    1f to accentColor.copy(alpha = 0.8f),
                )
                drawArc(
                    brush = gradientBrush,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = ringWidth, cap = StrokeCap.Round),
                )

                // glow dot at the tip
                if (sweep > 1f) {
                    val angleRad = Math.toRadians((-90 + sweep).toDouble())
                    val cx = this.size.width / 2 + (canvasSize / 2 - ringWidth / 2) * kotlin.math.cos(angleRad).toFloat()
                    val cy = this.size.height / 2 + (canvasSize / 2 - ringWidth / 2) * kotlin.math.sin(angleRad).toFloat()
                    drawCircle(
                        color = accentColor,
                        radius = ringWidth * 1.2f,
                        center = Offset(cx, cy),
                    )
                }
            }
        }

        // time text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = timeText,
                fontSize = 72.sp,
                fontWeight = FontWeight.W200,
                color = TextPrimary,
                letterSpacing = (-1).sp,
            )
            Text(
                text = if (isBreak) "休 息" else "专 注",
                fontSize = 13.sp,
                fontWeight = FontWeight.W500,
                color = accentColor,
                letterSpacing = 6.sp,
            )
        }
    }
}