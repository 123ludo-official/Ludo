package com.example.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.engine.DiceSkin
import kotlin.math.abs
import kotlin.math.sin

/**
 * High-fidelity 3D beveled physical die with multi-bounce roll physics,
 * volumetric edge depth, recessed pips, and specular glass highlight.
 */
@Composable
fun InteractiveDice3D(
    value: Int,
    skin: DiceSkin,
    isRolling: Boolean,
    isReadyToRoll: Boolean,
    rollSeq: Int,
    onClick: () -> Unit,
    size: Dp = 66.dp,
    modifier: Modifier = Modifier
) {
    val tumble = remember { Animatable(0f) }
    val pulseTransition = rememberInfiniteTransition(label = "dice_ready")
    val readyScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ready_scale"
    )

    LaunchedEffect(rollSeq) {
        if (rollSeq > 0) {
            tumble.snapTo(0f)
            tumble.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 470, easing = FastOutSlowInEasing)
            )
        }
    }

    val effectiveScale = when {
        isRolling || tumble.isRunning -> {
            val t = tumble.value
            // Multi-bounce vertical elevation curve
            1.0f + abs(sin(t * Math.PI * 2.5)).toFloat() * 0.24f * (1f - t * 0.45f)
        }
        isReadyToRoll -> readyScale
        else -> 1.0f
    }

    val rotationDeg = if (isRolling || tumble.isRunning) {
        tumble.value * 720f
    } else 0f

    val bounceOffsetY = if (isRolling || tumble.isRunning) {
        val t = tumble.value
        -abs(sin(t * Math.PI * 2.5)).toFloat() * 18f * (1f - t * 0.55f)
    } else 0f

    val displayedValue = if (isRolling && tumble.value < 0.85f) {
        ((value + (tumble.value * 11).toInt()) % 6) + 1
    } else {
        value.coerceIn(1, 6)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .testTag("dice_button")
            .semantics { contentDescription = "Roll die, current value $value" }
            .clickable(
                enabled = isReadyToRoll,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val pad = w * 0.10f
            val bodySize = w - pad * 2f

            // Ground shadow responds dynamically to die height during bounce
            val shadowScale = 1f + (-bounceOffsetY / 36f)
            drawRoundRect(
                color = Color(0x66000000),
                topLeft = Offset(
                    x = pad + w * 0.04f,
                    y = pad + h * 0.11f + (-bounceOffsetY * 0.2f)
                ),
                size = Size(bodySize * shadowScale, bodySize * 0.96f),
                cornerRadius = CornerRadius(bodySize * 0.24f)
            )

            withTransform({
                translate(top = bounceOffsetY)
                rotate(degrees = rotationDeg, pivot = Offset(w / 2f, h / 2f))
                scale(scaleX = effectiveScale, scaleY = effectiveScale, pivot = Offset(w / 2f, h / 2f))
            }) {
                // Ready gold aura ring
                if (isReadyToRoll && !isRolling) {
                    drawRoundRect(
                        color = skin.bevelColor.copy(alpha = 0.52f),
                        topLeft = Offset(pad - 3.5f, pad - 3.5f),
                        size = Size(bodySize + 7f, bodySize + 7f),
                        cornerRadius = CornerRadius(bodySize * 0.27f),
                        style = Stroke(width = 3.2f)
                    )
                }

                // 3D beveled die lower rim / extruded thickness
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(skin.bevelColor, skin.faceDark.copy(alpha = 0.95f))
                    ),
                    topLeft = Offset(pad, pad + 3.5f),
                    size = Size(bodySize, bodySize),
                    cornerRadius = CornerRadius(bodySize * 0.23f)
                )

                // Main upper face
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(skin.faceLight, skin.faceDark),
                        start = Offset(pad, pad),
                        end = Offset(pad + bodySize, pad + bodySize)
                    ),
                    topLeft = Offset(pad, pad),
                    size = Size(bodySize, bodySize),
                    cornerRadius = CornerRadius(bodySize * 0.23f)
                )

                // Recessed inner bevel ring
                val inset = bodySize * 0.09f
                drawRoundRect(
                    color = skin.bevelColor.copy(alpha = 0.45f),
                    topLeft = Offset(pad + inset, pad + inset),
                    size = Size(bodySize - inset * 2f, bodySize - inset * 2f),
                    cornerRadius = CornerRadius(bodySize * 0.17f),
                    style = Stroke(width = 1.4f)
                )

                // Top specular glass highlight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent)
                    ),
                    topLeft = Offset(pad + bodySize * 0.12f, pad + bodySize * 0.06f),
                    size = Size(bodySize * 0.76f, bodySize * 0.32f),
                    cornerRadius = CornerRadius(bodySize * 0.14f)
                )

                // Draw realistic recessed pips
                drawPips(
                    face = displayedValue,
                    topLeft = Offset(pad, pad),
                    faceSize = bodySize,
                    pipColor = skin.pipColor,
                    centerColor = skin.centerPipColor
                )
            }
        }
    }
}

private fun DrawScope.drawPips(
    face: Int,
    topLeft: Offset,
    faceSize: Float,
    pipColor: Color,
    centerColor: Color
) {
    val spots: List<Pair<Float, Float>> = when (face) {
        1 -> listOf(0.5f to 0.5f)
        2 -> listOf(0.28f to 0.28f, 0.72f to 0.72f)
        3 -> listOf(0.27f to 0.27f, 0.5f to 0.5f, 0.73f to 0.73f)
        4 -> listOf(0.28f to 0.28f, 0.72f to 0.28f, 0.28f to 0.72f, 0.72f to 0.72f)
        5 -> listOf(0.27f to 0.27f, 0.73f to 0.27f, 0.5f to 0.5f, 0.27f to 0.73f, 0.73f to 0.73f)
        else -> listOf(
            0.29f to 0.25f, 0.71f to 0.25f,
            0.29f to 0.50f, 0.71f to 0.50f,
            0.29f to 0.75f, 0.71f to 0.75f
        )
    }

    val radius = if (face == 1) faceSize * 0.115f else faceSize * 0.082f
    for ((fx, fy) in spots) {
        val center = Offset(topLeft.x + faceSize * fx, topLeft.y + faceSize * fy)
        val isCenterOneOrFive = (fx == 0.5f && fy == 0.5f)
        val dotColor = if (isCenterOneOrFive) centerColor else pipColor

        // Subtle recessed cavity rim
        drawCircle(
            color = Color.Black.copy(alpha = 0.25f),
            radius = radius * 1.12f,
            center = Offset(center.x, center.y + 0.8f)
        )
        drawCircle(
            color = dotColor,
            radius = radius,
            center = center
        )
        // Specular catchlight inside recessed pip
        drawCircle(
            color = Color.White.copy(alpha = 0.26f),
            radius = radius * 0.30f,
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f)
        )
    }
}
