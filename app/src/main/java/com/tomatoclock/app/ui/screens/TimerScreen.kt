package com.tomatoclock.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomatoclock.app.ui.components.TimerRing
import com.tomatoclock.app.ui.components.TimerState
import com.tomatoclock.app.ui.theme.*

@Composable
fun TimerScreen(
    state: TimerState,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onPreset: (Int) -> Unit,
) {
    val accentColor = if (state.isBreak) Mint else Tomato

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 32.dp)
            .padding(top = 48.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        // Title
        Text(
            text = "番茄钟",
            fontSize = 22.sp,
            fontWeight = FontWeight.W600,
            color = TextPrimary,
            letterSpacing = 4.sp,
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Timer ring
        TimerRing(
            remainingSeconds = state.remainingSeconds,
            totalSeconds = state.totalSeconds,
            isBreak = state.isBreak,
            isRunning = state.isRunning,
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Session dots
        SessionDots(
            completed = state.completedSessions,
            isBreak = state.isBreak,
        )

        Text(
            text = "已完成 ${state.completedSessions} 个番茄",
            fontSize = 12.sp,
            color = TextSecondary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp),
        )

        // Control buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Reset
            CircleButton(
                size = 56.dp,
                color = ButtonRest,
                onClick = onReset,
                content = {
                    Text("⟳", fontSize = 22.sp, color = TextSecondary)
                },
            )

            // Start / Pause
            val buttonColor by animateColorAsState(
                targetValue = if (state.isRunning) Tomato.copy(alpha = 0.85f) else accentColor,
                animationSpec = tween(300),
                label = "buttonColor",
            )

            CircleButton(
                size = 72.dp,
                color = buttonColor,
                onClick = onToggle,
            ) {
                Text(
                    text = if (state.isRunning) "∥" else "▶",
                    fontSize = if (state.isRunning) 24.sp else 28.sp,
                    color = Color.White,
                )
            }

            // Session indicator (shows what break is next)
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                val remaining = state.completedSessions % 4
                val nextBreakType = if (remaining == 3) "长" else "短"
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "下个",
                        fontSize = 10.sp,
                        color = TextHint,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = nextBreakType + "休息",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        letterSpacing = 0.5.sp,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Preset buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PresetChip("25分", 25, accentColor, onPreset)
            PresetChip("45分", 45, accentColor, onPreset)
            PresetChip("5分", 5, accentColor, onPreset)
        }
    }
}

@Composable
private fun SessionDots(completed: Int, isBreak: Boolean) {
    val group = completed % 4
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(4) { i ->
            val active = i < group
            Box(
                modifier = Modifier
                    .size(if (active) 10.dp else 7.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) Tomato
                        else if (i == group) (if (isBreak) Mint.copy(alpha = 0.4f) else DotInactive)
                        else DotInactive
                    ),
            )
        }
    }
}

@Composable
private fun CircleButton(
    size: androidx.compose.ui.unit.Dp,
    color: Color,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.9f),
                        color.copy(alpha = 0.7f),
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
private fun PresetChip(
    label: String,
    minutes: Int,
    accent: Color,
    onPreset: (Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceLight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onPreset(minutes) },
            )
            .padding(horizontal = 22.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.W500,
            color = TextSecondary,
            letterSpacing = 1.sp,
        )
    }
}