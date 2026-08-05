package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FloatingBallAction
import com.example.model.FloatingBallSize
import com.example.model.FloatingBallStyle
import com.example.model.SettingsState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun FloatingBallOverlay(
    settings: SettingsState,
    onUpdatePosition: (xPercent: Float, yPercent: Float) -> Unit,
    onToggleLock: (Boolean) -> Unit,
    onExecuteAction: (FloatingBallAction) -> Unit
) {
    if (!settings.floatingBallEnabled) return

    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Feedback Toast state when action executes
    var feedbackText by remember { mutableStateOf<String?>(null) }
    var feedbackJob by remember { mutableStateOf<Job?>(null) }

    fun triggerAction(action: FloatingBallAction) {
        if (action == FloatingBallAction.NONE) return
        onExecuteAction(action)
        feedbackJob?.cancel()
        feedbackText = "${action.displayName}"
        feedbackJob = coroutineScope.launch {
            delay(1800)
            feedbackText = null
        }
    }

    // Colors
    val ballColor = remember(settings.floatingBallColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(settings.floatingBallColorHex)) }
            .getOrDefault(Color(0xFF00E5FF))
    }

    val ballSizeDp = settings.floatingBallSize.sizeDp.dp

    // Animation transition for pulsing glow
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotationAngle"
    )

    // Tap Gesture counting state
    var tapCount by remember { mutableIntStateOf(0) }
    var tapJob by remember { mutableStateOf<Job?>(null) }

    // Swipe tracking state
    var totalDragX by remember { mutableStateOf(0f) }
    var totalDragY by remember { mutableStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }
        val ballSizePx = with(density) { ballSizeDp.toPx() }

        val currentX = (containerWidthPx * settings.floatingBallPositionX)
            .coerceIn(ballSizePx / 2f, containerWidthPx - ballSizePx / 2f)
        val currentY = (containerHeightPx * settings.floatingBallPositionY)
            .coerceIn(ballSizePx / 2f, containerHeightPx - ballSizePx / 2f)

        val offsetX = (currentX - ballSizePx / 2f).roundToInt()
        val offsetY = (currentY - ballSizePx / 2f).roundToInt()

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX, offsetY) }
                .size(ballSizeDp + 16.dp)
                .alpha(settings.floatingBallOpacity),
            contentAlignment = Alignment.Center
        ) {
            // Main Central Floating Ball Gesture Container
            Box(
                modifier = Modifier
                    .size(ballSizeDp)
                    .pointerInput(settings.floatingBallLocked, settings.floatingSingleTapAction, settings.floatingDoubleTapAction, settings.floatingTripleTapAction, settings.floatingLongPressAction) {
                        detectTapGestures(
                            onLongPress = {
                                tapJob?.cancel()
                                tapCount = 0
                                triggerAction(settings.floatingLongPressAction)
                            },
                            onTap = {
                                tapCount++
                                tapJob?.cancel()
                                tapJob = coroutineScope.launch {
                                    delay(320)
                                    val currentCount = tapCount
                                    tapCount = 0
                                    when (currentCount) {
                                        1 -> triggerAction(settings.floatingSingleTapAction)
                                        2 -> triggerAction(settings.floatingDoubleTapAction)
                                        else -> triggerAction(settings.floatingTripleTapAction)
                                    }
                                }
                            }
                        )
                    }
                    .pointerInput(settings.floatingBallLocked, containerWidthPx, containerHeightPx) {
                        detectDragGestures(
                            onDragStart = {
                                totalDragX = 0f
                                totalDragY = 0f
                            },
                            onDragEnd = {
                                // Check for swipe gestures on release
                                val minSwipeThreshold = with(density) { 36.dp.toPx() }
                                val absX = abs(totalDragX)
                                val absY = abs(totalDragY)

                                if (absX > minSwipeThreshold || absY > minSwipeThreshold) {
                                    if (absY > absX) {
                                        if (totalDragY < 0) {
                                            triggerAction(settings.floatingSwipeUpAction)
                                        } else {
                                            triggerAction(settings.floatingSwipeDownAction)
                                        }
                                    } else {
                                        triggerAction(settings.floatingSwipeSideAction)
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                totalDragX += dragAmount.x
                                totalDragY += dragAmount.y

                                if (!settings.floatingBallLocked) {
                                    val newX = (currentX + dragAmount.x) / containerWidthPx
                                    val newY = (currentY + dragAmount.y) / containerHeightPx
                                    onUpdatePosition(newX, newY)
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Render Selected Ball Appearance Style
                RenderBallStyle(
                    style = settings.floatingBallStyle,
                    color = ballColor,
                    sizeDp = ballSizeDp,
                    pulseScale = pulseScale,
                    rotationAngle = rotationAngle,
                    iconName = settings.floatingBallIcon
                )
            }

            // Lock / Unlock Position Badge (Sibling element, not inside gesture detector)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (settings.floatingBallLocked) Color(0xFFE53935) else Color(0xFF43A047))
                    .clickable { onToggleLock(!settings.floatingBallLocked) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (settings.floatingBallLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = if (settings.floatingBallLocked) "Locked" else "Unlocked",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }

            // Nuclear Destroy Badge on Floating Ball (Sibling element, not inside gesture detector)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD32F2F))
                    .border(1.dp, Color(0xFFFFD54F), CircleShape)
                    .clickable {
                        triggerAction(FloatingBallAction.TOTAL_DESTROY)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "☢️",
                    fontSize = 12.sp
                )
            }
        }

        // Floating Action Feedback Toast Overlay
        AnimatedVisibility(
            visible = feedbackText != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
        ) {
            feedbackText?.let { text ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ballColor.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = ballColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderBallStyle(
    style: FloatingBallStyle,
    color: Color,
    sizeDp: Dp,
    pulseScale: Float,
    rotationAngle: Float,
    iconName: String
) {
    val icon = rememberFloatingIcon(iconName)

    when (style) {
        FloatingBallStyle.ORB -> {
            Box(contentAlignment = Alignment.Center) {
                // Pulsing Aura Ring
                Box(
                    modifier = Modifier
                        .size(sizeDp * 1.15f)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.25f))
                )
                // Main Sphere
                Box(
                    modifier = Modifier
                        .size(sizeDp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(color, color.copy(alpha = 0.7f), Color(0xFF090D16)),
                                center = Offset(0.3f, 0.3f)
                            )
                        )
                        .border(1.5.dp, color.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(sizeDp * 0.45f))
                }
            }
        }
        FloatingBallStyle.SHIELD -> {
            val shieldShape = remember {
                GenericShape { size, _ ->
                    val w = size.width
                    val h = size.height
                    moveTo(w * 0.5f, 0f)
                    lineTo(w, h * 0.2f)
                    lineTo(w * 0.85f, h * 0.75f)
                    lineTo(w * 0.5f, h)
                    lineTo(w * 0.15f, h * 0.75f)
                    lineTo(0f, h * 0.2f)
                    close()
                }
            }
            Box(
                modifier = Modifier
                    .size(sizeDp)
                    .clip(shieldShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(color, Color(0xFF101726))
                        )
                    )
                    .border(1.5.dp, color, shieldShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(sizeDp * 0.42f))
            }
        }
        FloatingBallStyle.CYBER_PULSE -> {
            Box(contentAlignment = Alignment.Center) {
                // Rotating Cyber Ring
                Canvas(
                    modifier = Modifier
                        .size(sizeDp)
                        .rotate(rotationAngle)
                ) {
                    drawCircle(
                        color = color.copy(alpha = 0.3f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawArc(
                        color = color,
                        startAngle = 0f,
                        sweepAngle = 90f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = color,
                        startAngle = 180f,
                        sweepAngle = 90f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(sizeDp * 0.75f)
                        .clip(CircleShape)
                        .background(Color(0xFF0B101D))
                        .border(1.dp, color.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(sizeDp * 0.40f))
                }
            }
        }
        FloatingBallStyle.HOLOGRAPHIC -> {
            Box(
                modifier = Modifier
                    .size(sizeDp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                color.copy(alpha = 0.8f),
                                Color(0xFFD500F9).copy(alpha = 0.6f),
                                Color(0xFF00E676).copy(alpha = 0.5f)
                            )
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(sizeDp * 0.45f))
            }
        }
        FloatingBallStyle.DARK_PEARL -> {
            Box(
                modifier = Modifier
                    .size(sizeDp)
                    .clip(CircleShape)
                    .background(Color(0xFF131822))
                    .border(2.dp, color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(sizeDp * 0.45f))
            }
        }
        FloatingBallStyle.NEON_HEX -> {
            val hexShape = remember {
                GenericShape { size, _ ->
                    val w = size.width
                    val h = size.height
                    moveTo(w * 0.5f, 0f)
                    lineTo(w, h * 0.25f)
                    lineTo(w, h * 0.75f)
                    lineTo(w * 0.5f, h)
                    lineTo(0f, h * 0.75f)
                    lineTo(0f, h * 0.25f)
                    close()
                }
            }
            Box(
                modifier = Modifier
                    .size(sizeDp)
                    .clip(hexShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(color.copy(alpha = 0.8f), Color(0xFF080D1A))
                        )
                    )
                    .border(2.dp, color, hexShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(sizeDp * 0.42f))
            }
        }
    }
}

@Composable
fun rememberFloatingIcon(iconName: String): ImageVector {
    return remember(iconName) {
        when (iconName) {
            "Zap" -> Icons.Default.Bolt
            "Shield" -> Icons.Default.Shield
            "Lock" -> Icons.Default.Lock
            "Eye" -> Icons.Default.VisibilityOff
            "Star" -> Icons.Default.Star
            "Home" -> Icons.Default.Home
            "Settings" -> Icons.Default.Settings
            "Tab" -> Icons.Default.Tab
            "Note" -> Icons.Default.Note
            "Refresh" -> Icons.Default.Refresh
            "Warning" -> Icons.Default.Warning
            "Swap" -> Icons.Default.SwapHoriz
            else -> Icons.Default.Bolt
        }
    }
}
