package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.engine.ReactionAnimStyle
import com.example.engine.ReactionCatalog
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val GoldLight = Color(0xFFFFF39C)
private val GoldMid = Color(0xFFFFC727)
private val GoldDeep = Color(0xFFE07B00)
private val GoldRim = Color(0xFFA84D00)
private val FeatureDark = Color(0xFF3E1C06)
private val CheekCoral = Color(0xFFFF5E5B)
private val HeartRuby = Color(0xFFFF2442)
private val TearCyan = Color(0xFF36C8FF)
private val TonguePink = Color(0xFFFF5A87)

/**
 * Custom 3D glossy vector emoji renderer (zero system Unicode emojis).
 * Designed with multi-stop radial lighting, specular domes, sculpted eyes, and smooth motion.
 */
@Composable
fun ReactionEmojiArt(
    reactionId: String,
    size: Dp = 44.dp,
    animate: Boolean = true,
    popProgress: Float = 1f,
    modifier: Modifier = Modifier
) {
    val def = ReactionCatalog.byId(reactionId)
    val transition = rememberInfiniteTransition(label = "emoji_anim_$reactionId")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val t = if (animate) phase else 0.7f

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.minDimension
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val style = def?.animStyle ?: ReactionAnimStyle.WOBBLE_HAPPY

        val shakeX = if (animate && style == ReactionAnimStyle.SHAKE_SHOCK) sin(t * 5f) * w * 0.04f else 0f
        val bounceY = if (animate && (style == ReactionAnimStyle.CLAP_BOUNCE || style == ReactionAnimStyle.WOBBLE_HAPPY)) {
            -abs(sin(t * 2f)) * w * 0.045f
        } else 0f
        val tiltDeg = if (animate && (style == ReactionAnimStyle.WOBBLE_HAPPY || style == ReactionAnimStyle.TEARS_FLOW)) {
            sin(t * 2f) * 6f
        } else if (reactionId == "lol") {
            -12f + sin(t * 3f) * 4f
        } else 0f

        val sc = popProgress.coerceIn(0.01f, 1.35f)
        scale(sc, sc, pivot = c) {
            translate(left = shakeX, top = bounceY) {
                rotate(degrees = tiltDeg, pivot = c) {
                    drawReactionSphere(reactionId, c, w * 0.41f, t)
                }
            }
        }
    }
}

private fun DrawScope.drawReactionSphere(id: String, c: Offset, r: Float, t: Float) {
    if (id == "disco") {
        drawDiscoBall(c, r, t)
        return
    }
    if (id == "punch") {
        drawPunchEmoji(c, r, t)
        return
    }
    if (id == "electric_shock") {
        drawElectricShockEmoji(c, r, t)
        return
    }

    // Drop shadow
    drawCircle(
        color = Color(0x4D000000),
        radius = r * 1.02f,
        center = Offset(c.x, c.y + r * 0.10f)
    )

    // Base 3D sphere shading customized by mood
    val faceBrush = when (id) {
        "shocked", "panic" -> Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF4267B2),
                0.38f to Color(0xFF7FA3D1),
                0.62f to GoldMid,
                1.0f to GoldDeep
            ),
            startY = c.y - r,
            endY = c.y + r
        )
        "snore" -> Brush.radialGradient(
            colors = listOf(Color(0xFF9C72FF), Color(0xFF5D3AA6), Color(0xFF2D195E)),
            center = Offset(c.x - r * 0.25f, c.y - r * 0.28f),
            radius = r * 1.35f
        )
        "angry" -> Brush.radialGradient(
            colors = listOf(Color(0xFFFF8F52), Color(0xFFE53935), Color(0xFF8E1414)),
            center = Offset(c.x - r * 0.25f, c.y - r * 0.28f),
            radius = r * 1.35f
        )
        else -> Brush.radialGradient(
            colors = listOf(GoldLight, GoldMid, GoldDeep, GoldRim),
            center = Offset(c.x - r * 0.28f, c.y - r * 0.30f),
            radius = r * 1.38f
        )
    }

    drawCircle(brush = faceBrush, radius = r, center = c)

    // Top specular glass highlight
    drawOval(
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.62f), Color.White.copy(alpha = 0.0f))
        ),
        topLeft = Offset(c.x - r * 0.56f, c.y - r * 0.88f),
        size = Size(r * 1.12f, r * 0.52f)
    )

    // Bottom rim reflection
    drawArc(
        color = Color.White.copy(alpha = 0.22f),
        startAngle = 25f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(c.x - r * 0.86f, c.y - r * 0.86f),
        size = Size(r * 1.72f, r * 1.72f),
        style = Stroke(width = r * 0.06f, cap = StrokeCap.Round)
    )

    // Dispatch exact expression artwork
    when (id) {
        "blowkiss" -> {
            drawGlossyEye(Offset(c.x - r * 0.34f, c.y - r * 0.14f), r * 0.17f)
            drawWinkCurve(Offset(c.x + r * 0.34f, c.y - r * 0.12f), r * 0.20f, flip = false)
            drawCheeks(c, r, 0.35f)
            drawKissMouth(Offset(c.x + r * 0.06f, c.y + r * 0.34f), r * 0.22f)
            val pulse = 1f + sin(t * 2f) * 0.16f
            drawHeart(Offset(c.x + r * 0.72f, c.y + r * 0.16f - sin(t) * r * 0.10f), r * 0.28f * pulse)
        }
        "kiss" -> {
            drawClosedCalmEye(Offset(c.x - r * 0.32f, c.y - r * 0.10f), r * 0.20f)
            drawClosedCalmEye(Offset(c.x + r * 0.32f, c.y - r * 0.10f), r * 0.20f)
            drawCheeks(c, r, 0.52f)
            drawKissMouth(Offset(c.x - r * 0.06f, c.y + r * 0.32f), r * 0.22f)
            val pulse = 1f + sin(t * 2.2f) * 0.14f
            drawHeart(Offset(c.x - r * 0.68f, c.y + r * 0.14f), r * 0.25f * pulse)
        }
        "shocked" -> {
            drawWideScaredEye(Offset(c.x - r * 0.32f, c.y - r * 0.16f), r * 0.24f)
            drawWideScaredEye(Offset(c.x + r * 0.32f, c.y - r * 0.16f), r * 0.24f)
            // Gasp O-mouth
            drawOval(
                color = FeatureDark,
                topLeft = Offset(c.x - r * 0.24f, c.y + r * 0.20f),
                size = Size(r * 0.48f, r * 0.56f)
            )
            drawOval(
                color = TonguePink.copy(alpha = 0.75f),
                topLeft = Offset(c.x - r * 0.14f, c.y + r * 0.54f),
                size = Size(r * 0.28f, r * 0.16f)
            )
        }
        "cry" -> {
            drawChevronEye(Offset(c.x - r * 0.32f, c.y - r * 0.14f), r * 0.20f, pointRight = true)
            drawChevronEye(Offset(c.x + r * 0.32f, c.y - r * 0.14f), r * 0.20f, pointRight = false)
            // Cascading cyan waterfalls
            val flow = (sin(t * 3f) + 1f) * 0.08f * r
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(TearCyan, Color(0xFF0088DD))),
                topLeft = Offset(c.x - r * 0.46f, c.y - r * 0.02f),
                size = Size(r * 0.24f, r * 0.78f + flow),
                cornerRadius = CornerRadius(r * 0.12f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(TearCyan, Color(0xFF0088DD))),
                topLeft = Offset(c.x + r * 0.22f, c.y - r * 0.02f),
                size = Size(r * 0.24f, r * 0.78f + flow),
                cornerRadius = CornerRadius(r * 0.12f)
            )
            drawOpenMouth(Offset(c.x, c.y + r * 0.36f), r * 0.42f, sad = true)
        }
        "like" -> {
            val hScale = 1f + sin(t * 2f) * 0.12f
            drawHeart(Offset(c.x - r * 0.33f, c.y - r * 0.18f), r * 0.23f * hScale)
            drawHeart(Offset(c.x + r * 0.33f, c.y - r * 0.18f), r * 0.23f * hScale)
            drawCheeks(c, r, 0.42f)
            drawToothySmile(Offset(c.x, c.y + r * 0.18f), r * 0.56f, height = r * 0.38f)
        }
        "grin" -> {
            drawHappySquintEye(Offset(c.x - r * 0.33f, c.y - r * 0.18f), r * 0.21f)
            drawHappySquintEye(Offset(c.x + r * 0.33f, c.y - r * 0.18f), r * 0.21f)
            drawCheeks(c, r, 0.45f)
            drawToothySmile(Offset(c.x, c.y + r * 0.14f), r * 0.66f, height = r * 0.44f, showTeeth = true)
        }
        "lol" -> {
            drawChevronEye(Offset(c.x - r * 0.34f, c.y - r * 0.18f), r * 0.22f, pointRight = true)
            drawChevronEye(Offset(c.x + r * 0.34f, c.y - r * 0.18f), r * 0.22f, pointRight = false)
            drawToothySmile(Offset(c.x, c.y + r * 0.16f), r * 0.68f, height = r * 0.46f, showTeeth = true)
            val splash = (sin(t * 3f) * 0.5f + 0.5f) * r * 0.12f
            drawTearDrop(Offset(c.x - r * 0.78f - splash, c.y + r * 0.12f), r * 0.24f, -45f)
            drawTearDrop(Offset(c.x + r * 0.78f + splash, c.y + r * 0.12f), r * 0.24f, 45f)
        }
        "sleep" -> {
            drawClosedCalmEye(Offset(c.x - r * 0.33f, c.y - r * 0.06f), r * 0.21f)
            drawClosedCalmEye(Offset(c.x + r * 0.33f, c.y - r * 0.06f), r * 0.21f)
            drawCheeks(c, r, 0.28f)
            drawCircle(FeatureDark, radius = r * 0.11f, center = Offset(c.x, c.y + r * 0.36f))
            val zOff = (sin(t * 1.5f) * 0.5f + 0.5f) * r * 0.15f
            drawZLetter(Offset(c.x + r * 0.48f, c.y - r * 0.55f - zOff), r * 0.20f, Color(0xFF5EE7FF))
            drawZLetter(Offset(c.x + r * 0.72f, c.y - r * 0.80f - zOff), r * 0.14f, Color(0xFF9DF0FF))
        }
        "clap" -> {
            drawHappySquintEye(Offset(c.x - r * 0.30f, c.y - r * 0.24f), r * 0.18f)
            drawHappySquintEye(Offset(c.x + r * 0.30f, c.y - r * 0.24f), r * 0.18f)
            drawToothySmile(Offset(c.x, c.y + r * 0.02f), r * 0.50f, height = r * 0.26f)
            val gap = abs(sin(t * 3.5f)) * r * 0.14f
            drawGoldenHand(Offset(c.x - r * 0.24f - gap, c.y + r * 0.52f), r * 0.38f, angleDeg = -22f)
            drawGoldenHand(Offset(c.x + r * 0.24f + gap, c.y + r * 0.52f), r * 0.38f, angleDeg = 22f)
        }
        "gift_me" -> {
            val spin = sin(t * 2f) * 14f
            drawFourPointStar(Offset(c.x - r * 0.35f, c.y - r * 0.16f), r * 0.28f, Color(0xFFFFF8D6), Color(0xFFFF8C00), spin)
            drawFourPointStar(Offset(c.x + r * 0.35f, c.y - r * 0.16f), r * 0.28f, Color(0xFFFFF8D6), Color(0xFFFF8C00), -spin)
            drawCheeks(c, r, 0.38f)
            drawToothySmile(Offset(c.x, c.y + r * 0.22f), r * 0.56f, height = r * 0.36f)
        }
        "thinking" -> {
            // Asymmetric thoughtful brows & glancing pupils
            drawLine(FeatureDark, Offset(c.x - r * 0.50f, c.y - r * 0.42f), Offset(c.x - r * 0.16f, c.y - r * 0.48f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
            drawLine(FeatureDark, Offset(c.x + r * 0.16f, c.y - r * 0.34f), Offset(c.x + r * 0.50f, c.y - r * 0.36f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
            drawGlancingEye(Offset(c.x - r * 0.32f, c.y - r * 0.12f), r * 0.18f, lookY = -0.3f)
            drawGlancingEye(Offset(c.x + r * 0.32f, c.y - r * 0.12f), r * 0.18f, lookY = -0.3f)
            drawLine(FeatureDark, Offset(c.x - r * 0.20f, c.y + r * 0.28f), Offset(c.x + r * 0.24f, c.y + r * 0.22f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
            drawGoldenHand(Offset(c.x - r * 0.16f, c.y + r * 0.66f), r * 0.34f, angleDeg = 28f)
        }
        "dizzy" -> {
            drawSpiralEye(Offset(c.x - r * 0.34f, c.y - r * 0.14f), r * 0.23f, t)
            drawSpiralEye(Offset(c.x + r * 0.34f, c.y - r * 0.14f), r * 0.23f, -t)
            drawWavyMouth(Offset(c.x, c.y + r * 0.36f), r * 0.44f)
        }
        "chuckle" -> {
            drawHappySquintEye(Offset(c.x - r * 0.32f, c.y - r * 0.18f), r * 0.20f)
            drawHappySquintEye(Offset(c.x + r * 0.32f, c.y - r * 0.18f), r * 0.20f)
            drawCheeks(c, r, 0.35f)
            drawGoldenHand(Offset(c.x, c.y + r * 0.42f + sin(t * 3f) * r * 0.04f), r * 0.36f, angleDeg = 8f)
        }
        "wink" -> {
            drawGlossyEye(Offset(c.x - r * 0.32f, c.y - r * 0.12f), r * 0.19f)
            drawWinkCurve(Offset(c.x + r * 0.32f, c.y - r * 0.12f), r * 0.22f, flip = false)
            drawCheeks(c, r, 0.30f)
            drawArc(
                color = FeatureDark,
                startAngle = 15f,
                sweepAngle = 135f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.36f, c.y + r * 0.04f),
                size = Size(r * 0.72f, r * 0.48f),
                style = Stroke(width = r * 0.09f, cap = StrokeCap.Round)
            )
        }
        "celebrate" -> {
            drawPartyHat(Offset(c.x - r * 0.26f, c.y - r * 0.96f), r * 0.56f)
            drawHappySquintEye(Offset(c.x - r * 0.30f, c.y - r * 0.12f), r * 0.18f)
            drawHappySquintEye(Offset(c.x + r * 0.30f, c.y - r * 0.12f), r * 0.18f)
            drawPartyHorn(Offset(c.x + r * 0.26f, c.y + r * 0.30f), r * 0.55f)
            drawConfettiBurst(c, r, t)
        }
        "hug" -> {
            drawHappySquintEye(Offset(c.x - r * 0.32f, c.y - r * 0.18f), r * 0.20f)
            drawHappySquintEye(Offset(c.x + r * 0.32f, c.y - r * 0.18f), r * 0.20f)
            drawCheeks(c, r, 0.45f)
            drawSmileCurve(Offset(c.x, c.y + r * 0.16f), r * 0.45f)
            val spread = sin(t * 2f) * r * 0.06f
            drawGoldenHand(Offset(c.x - r * 0.56f - spread, c.y + r * 0.46f), r * 0.34f, angleDeg = 35f)
            drawGoldenHand(Offset(c.x + r * 0.56f + spread, c.y + r * 0.46f), r * 0.34f, angleDeg = -35f)
        }
        "nervous" -> {
            drawLine(FeatureDark, Offset(c.x - r * 0.52f, c.y - r * 0.36f), Offset(c.x - r * 0.14f, c.y - r * 0.44f), strokeWidth = r * 0.075f, cap = StrokeCap.Round)
            drawLine(FeatureDark, Offset(c.x + r * 0.14f, c.y - r * 0.44f), Offset(c.x + r * 0.52f, c.y - r * 0.36f), strokeWidth = r * 0.075f, cap = StrokeCap.Round)
            drawWideScaredEye(Offset(c.x - r * 0.30f, c.y - r * 0.12f), r * 0.18f)
            drawWideScaredEye(Offset(c.x + r * 0.30f, c.y - r * 0.12f), r * 0.18f)
            // Clenched teeth bar
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(c.x - r * 0.46f, c.y + r * 0.22f),
                size = Size(r * 0.92f, r * 0.30f),
                cornerRadius = CornerRadius(r * 0.14f)
            )
            drawRoundRect(
                color = FeatureDark,
                topLeft = Offset(c.x - r * 0.46f, c.y + r * 0.22f),
                size = Size(r * 0.92f, r * 0.30f),
                cornerRadius = CornerRadius(r * 0.14f),
                style = Stroke(width = r * 0.07f)
            )
            drawLine(FeatureDark, Offset(c.x - r * 0.44f, c.y + r * 0.37f), Offset(c.x + r * 0.44f, c.y + r * 0.37f), strokeWidth = r * 0.05f)
            drawTearDrop(Offset(c.x + r * 0.72f, c.y - r * 0.32f + abs(sin(t)) * r * 0.15f), r * 0.26f, 0f)
        }
        "snore" -> {
            drawClosedCalmEye(Offset(c.x - r * 0.30f, c.y - r * 0.10f), r * 0.18f, Color.White)
            drawClosedCalmEye(Offset(c.x + r * 0.30f, c.y - r * 0.10f), r * 0.18f, Color.White)
            drawCircle(Color(0xFF1E0B3D), radius = r * 0.13f, center = Offset(c.x, c.y + r * 0.32f))
            // Translucent snot/snore bubble
            val bScale = 1f + sin(t * 1.5f) * 0.22f
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), Color(0xFFB3E5FC).copy(alpha = 0.5f))),
                radius = r * 0.26f * bScale,
                center = Offset(c.x + r * 0.28f, c.y + r * 0.24f)
            )
            drawZLetter(Offset(c.x + r * 0.62f, c.y - r * 0.62f), r * 0.18f, Color(0xFFFFD54F))
        }
        "whistle" -> {
            drawGlancingEye(Offset(c.x - r * 0.32f, c.y - r * 0.14f), r * 0.17f, lookY = -0.25f)
            drawGlancingEye(Offset(c.x + r * 0.32f, c.y - r * 0.14f), r * 0.17f, lookY = -0.25f)
            drawKissMouth(Offset(c.x + r * 0.14f, c.y + r * 0.28f), r * 0.19f)
            val noteY = sin(t * 2f) * r * 0.12f
            drawMusicNote(Offset(c.x + r * 0.62f, c.y + r * 0.10f - noteY), r * 0.24f, Color(0xFF40E0D0))
            drawMusicNote(Offset(c.x + r * 0.82f, c.y - r * 0.24f + noteY), r * 0.18f, Color(0xFFFF80AB))
        }
        "good_job", "excellent" -> {
            drawHappySquintEye(Offset(c.x - r * 0.30f, c.y - r * 0.22f), r * 0.18f)
            drawHappySquintEye(Offset(c.x + r * 0.30f, c.y - r * 0.22f), r * 0.18f)
            drawToothySmile(Offset(c.x, c.y + r * 0.08f), r * 0.56f, height = r * 0.34f, showTeeth = true)
            drawThumbsUp(Offset(c.x - r * 0.62f, c.y + r * 0.42f), r * 0.34f, mirror = false)
            drawThumbsUp(Offset(c.x + r * 0.62f, c.y + r * 0.42f), r * 0.34f, mirror = true)
            drawFourPointStar(Offset(c.x, c.y - r * 0.85f), r * 0.18f, Color.White, ChampagneFlash, t * 20f)
        }
        "smirk" -> {
            drawHalfLidEye(Offset(c.x - r * 0.32f, c.y - r * 0.14f), r * 0.20f)
            drawHalfLidEye(Offset(c.x + r * 0.32f, c.y - r * 0.14f), r * 0.20f)
            drawArc(
                color = FeatureDark,
                startAngle = 10f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.10f, c.y + r * 0.05f),
                size = Size(r * 0.56f, r * 0.40f),
                style = Stroke(width = r * 0.09f, cap = StrokeCap.Round)
            )
        }
        "panic" -> {
            drawWideScaredEye(Offset(c.x - r * 0.30f, c.y - r * 0.16f), r * 0.21f)
            drawWideScaredEye(Offset(c.x + r * 0.30f, c.y - r * 0.16f), r * 0.21f)
            drawOval(FeatureDark, Offset(c.x - r * 0.22f, c.y + r * 0.18f), Size(r * 0.44f, r * 0.54f))
            drawGoldenHand(Offset(c.x - r * 0.72f, c.y + r * 0.32f), r * 0.34f, angleDeg = -10f)
            drawGoldenHand(Offset(c.x + r * 0.72f, c.y + r * 0.32f), r * 0.34f, angleDeg = 10f)
        }
        "tongue_out" -> {
            drawChevronEye(Offset(c.x - r * 0.33f, c.y - r * 0.16f), r * 0.20f, pointRight = true)
            drawChevronEye(Offset(c.x + r * 0.33f, c.y - r * 0.16f), r * 0.20f, pointRight = false)
            drawToothySmile(Offset(c.x, c.y + r * 0.10f), r * 0.58f, height = r * 0.32f)
            // Glossy pink tongue
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(TonguePink, Color(0xFFD81B60))),
                topLeft = Offset(c.x - r * 0.18f, c.y + r * 0.28f),
                size = Size(r * 0.36f, r * 0.42f),
                cornerRadius = CornerRadius(r * 0.18f)
            )
            drawLine(Color(0xFF9C1044), Offset(c.x, c.y + r * 0.34f), Offset(c.x, c.y + r * 0.58f), strokeWidth = r * 0.045f, cap = StrokeCap.Round)
        }
        "wow" -> {
            drawWideScaredEye(Offset(c.x - r * 0.32f, c.y - r * 0.18f), r * 0.22f, sparkle = true)
            drawWideScaredEye(Offset(c.x + r * 0.32f, c.y - r * 0.18f), r * 0.22f, sparkle = true)
            drawOval(FeatureDark, Offset(c.x - r * 0.20f, c.y + r * 0.22f), Size(r * 0.40f, r * 0.44f))
            drawFourPointStar(Offset(c.x - r * 0.76f, c.y - r * 0.65f), r * 0.18f, Color.White, GoldMid, t * 25f)
            drawFourPointStar(Offset(c.x + r * 0.76f, c.y - r * 0.58f), r * 0.14f, Color.White, TearCyan, -t * 25f)
        }
        "salute" -> {
            drawGlossyEye(Offset(c.x - r * 0.30f, c.y - r * 0.08f), r * 0.17f)
            drawGlossyEye(Offset(c.x + r * 0.30f, c.y - r * 0.08f), r * 0.17f)
            drawSmileCurve(Offset(c.x, c.y + r * 0.24f), r * 0.36f)
            drawGoldenHand(Offset(c.x + r * 0.52f, c.y - r * 0.46f), r * 0.38f, angleDeg = -52f)
        }
        "aha" -> {
            drawGlossyEye(Offset(c.x - r * 0.32f, c.y - r * 0.16f), r * 0.19f)
            drawGlossyEye(Offset(c.x + r * 0.32f, c.y - r * 0.16f), r * 0.19f)
            drawSmileCurve(Offset(c.x, c.y + r * 0.20f), r * 0.42f)
            drawFourPointStar(Offset(c.x + r * 0.62f, c.y - r * 0.74f), r * 0.26f, Color.White, Color(0xFFFFEA00), sin(t) * 12f)
        }
        "pleading" -> {
            drawWideScaredEye(Offset(c.x - r * 0.33f, c.y - r * 0.08f), r * 0.25f, sparkle = true)
            drawWideScaredEye(Offset(c.x + r * 0.33f, c.y - r * 0.08f), r * 0.25f, sparkle = true)
            drawArc(
                color = FeatureDark,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.22f, c.y + r * 0.32f),
                size = Size(r * 0.44f, r * 0.28f),
                style = Stroke(width = r * 0.075f, cap = StrokeCap.Round)
            )
        }
        "angry" -> {
            drawLine(FeatureDark, Offset(c.x - r * 0.50f, c.y - r * 0.38f), Offset(c.x - r * 0.14f, c.y - r * 0.22f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
            drawLine(FeatureDark, Offset(c.x + r * 0.50f, c.y - r * 0.38f), Offset(c.x + r * 0.14f, c.y - r * 0.22f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
            drawGlossyEye(Offset(c.x - r * 0.30f, c.y - r * 0.08f), r * 0.16f)
            drawGlossyEye(Offset(c.x + r * 0.30f, c.y - r * 0.08f), r * 0.16f)
            drawOpenMouth(Offset(c.x, c.y + r * 0.36f), r * 0.42f, sad = true)
        }
        else -> {
            drawGlossyEye(Offset(c.x - r * 0.32f, c.y - r * 0.12f), r * 0.18f)
            drawGlossyEye(Offset(c.x + r * 0.32f, c.y - r * 0.12f), r * 0.18f)
            drawSmileCurve(Offset(c.x, c.y + r * 0.18f), r * 0.44f)
        }
    }
}

private val ChampagneFlash = Color(0xFFFFE57F)

private fun DrawScope.drawElectricShockEmoji(c: Offset, r: Float, t: Float) {
    // Jagged dark static silhouette + glowing eyes + lightning bolts
    val spikes = 12
    val path = Path()
    for (i in 0 until spikes * 2) {
        val ang = (i * 360.0 / (spikes * 2)) * PI / 180.0
        val rad = if (i % 2 == 0) r * 1.08f else r * 0.86f
        val pt = Offset(c.x + (cos(ang) * rad).toFloat(), c.y + (sin(ang) * rad).toFloat())
        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    path.close()
    drawPath(path, Brush.radialGradient(listOf(Color(0xFF424242), Color(0xFF151515)), center = c, radius = r * 1.1f))
    drawCircle(Color.White, radius = r * 0.20f, center = Offset(c.x - r * 0.28f, c.y - r * 0.10f))
    drawCircle(Color.White, radius = r * 0.20f, center = Offset(c.x + r * 0.28f, c.y - r * 0.10f))
    drawWavyMouth(Offset(c.x, c.y + r * 0.32f), r * 0.42f, Color.White)
    // Lightning bolt accents
    val boltOffset = sin(t * 4f) * r * 0.08f
    drawBolt(Offset(c.x - r * 0.72f, c.y - r * 0.55f + boltOffset), r * 0.42f)
    drawBolt(Offset(c.x + r * 0.65f, c.y - r * 0.45f - boltOffset), r * 0.38f)
}

private fun DrawScope.drawDiscoBall(c: Offset, r: Float, t: Float) {
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFFB39DDB), Color(0xFF4A148C)), center = Offset(c.x - r * 0.25f, c.y - r * 0.25f), radius = r * 1.25f),
        radius = r,
        center = c
    )
    val shift = (sin(t) * 0.22f) * r
    for (row in -2..2) {
        val y = c.y + row * r * 0.32f
        val halfSpan = kotlin.math.sqrt((r * r - (y - c.y) * (y - c.y)).coerceAtLeast(0f))
        drawLine(Color(0x552E1065), Offset(c.x - halfSpan, y), Offset(c.x + halfSpan, y), strokeWidth = 1.6f)
    }
    for (col in -2..2) {
        val x = c.x + col * r * 0.32f + shift * 0.4f
        if (abs(x - c.x) < r * 0.92f) {
            drawArc(
                color = Color(0x552E1065),
                startAngle = -75f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(x - r * 0.24f, c.y - r * 0.94f),
                size = Size(r * 0.48f, r * 1.88f),
                style = Stroke(1.5f)
            )
        }
    }
    drawFourPointStar(Offset(c.x - r * 0.36f, c.y - r * 0.36f), r * 0.26f, Color.White, Color(0xFFE1BEE7), t * 25f)
    drawFourPointStar(Offset(c.x + r * 0.48f, c.y + r * 0.28f), r * 0.20f, Color.White, TearCyan, -t * 25f)
}

private fun DrawScope.drawPunchEmoji(c: Offset, r: Float, t: Float) {
    drawReactionSphere("shocked", Offset(c.x - r * 0.14f, c.y), r * 0.84f, t)
    val punchPush = abs(sin(t * 2.6f)) * r * 0.16f
    val gc = Offset(c.x + r * 0.56f + punchPush, c.y + r * 0.14f)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFF8A80), Color(0xFFD50000), Color(0xFF7F0000)), center = Offset(gc.x - r * 0.10f, gc.y - r * 0.12f), radius = r * 0.55f),
        radius = r * 0.42f,
        center = gc
    )
    drawOval(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(gc.x - r * 0.24f, gc.y - r * 0.32f),
        size = Size(r * 0.34f, r * 0.18f)
    )
}

private fun DrawScope.drawGlossyEye(pos: Offset, radius: Float) {
    drawOval(
        color = FeatureDark,
        topLeft = Offset(pos.x - radius * 0.72f, pos.y - radius),
        size = Size(radius * 1.44f, radius * 2.0f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.30f,
        center = Offset(pos.x - radius * 0.22f, pos.y - radius * 0.38f)
    )
}

private fun DrawScope.drawGlancingEye(pos: Offset, radius: Float, lookY: Float) {
    drawCircle(Color.White, radius = radius, center = pos)
    drawCircle(FeatureDark, radius = radius * 0.52f, center = Offset(pos.x + radius * 0.18f, pos.y + radius * lookY))
    drawCircle(Color.White, radius = radius * 0.18f, center = Offset(pos.x + radius * 0.05f, pos.y + radius * lookY - radius * 0.22f))
}

private fun DrawScope.drawWideScaredEye(pos: Offset, radius: Float, sparkle: Boolean = false) {
    drawCircle(Color.White, radius = radius, center = pos)
    drawCircle(FeatureDark, radius = if (sparkle) radius * 0.62f else radius * 0.36f, center = pos)
    if (sparkle) {
        drawCircle(Color.White, radius = radius * 0.25f, center = Offset(pos.x - radius * 0.24f, pos.y - radius * 0.26f))
        drawCircle(Color.White, radius = radius * 0.12f, center = Offset(pos.x + radius * 0.24f, pos.y + radius * 0.24f))
    }
}

private fun DrawScope.drawWinkCurve(pos: Offset, span: Float, flip: Boolean) {
    val path = Path().apply {
        moveTo(pos.x - span, pos.y + span * 0.20f)
        quadraticTo(pos.x, pos.y - span * 0.55f, pos.x + span, pos.y + span * 0.20f)
    }
    drawPath(path, FeatureDark, style = Stroke(width = span * 0.38f, cap = StrokeCap.Round))
}

private fun DrawScope.drawClosedCalmEye(pos: Offset, span: Float, color: Color = FeatureDark) {
    val path = Path().apply {
        moveTo(pos.x - span, pos.y - span * 0.15f)
        quadraticTo(pos.x, pos.y + span * 0.55f, pos.x + span, pos.y - span * 0.15f)
    }
    drawPath(path, color, style = Stroke(width = span * 0.34f, cap = StrokeCap.Round))
}

private fun DrawScope.drawHappySquintEye(pos: Offset, span: Float) {
    val path = Path().apply {
        moveTo(pos.x - span, pos.y + span * 0.25f)
        quadraticTo(pos.x, pos.y - span * 0.60f, pos.x + span, pos.y + span * 0.25f)
    }
    drawPath(path, FeatureDark, style = Stroke(width = span * 0.36f, cap = StrokeCap.Round))
}

private fun DrawScope.drawChevronEye(pos: Offset, span: Float, pointRight: Boolean) {
    val dir = if (pointRight) 1f else -1f
    val path = Path().apply {
        moveTo(pos.x - span * dir, pos.y - span * 0.60f)
        lineTo(pos.x + span * 0.7f * dir, pos.y)
        lineTo(pos.x - span * dir, pos.y + span * 0.60f)
    }
    drawPath(path, FeatureDark, style = Stroke(width = span * 0.34f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawHalfLidEye(pos: Offset, radius: Float) {
    drawOval(Color.White, topLeft = Offset(pos.x - radius, pos.y - radius * 0.55f), size = Size(radius * 2f, radius * 1.1f))
    drawCircle(FeatureDark, radius = radius * 0.45f, center = Offset(pos.x + radius * 0.25f, pos.y))
    drawLine(FeatureDark, Offset(pos.x - radius * 1.05f, pos.y - radius * 0.48f), Offset(pos.x + radius * 1.05f, pos.y - radius * 0.48f), strokeWidth = radius * 0.32f, cap = StrokeCap.Round)
}

private fun DrawScope.drawSpiralEye(pos: Offset, radius: Float, phase: Float) {
    drawCircle(Color.White, radius = radius, center = pos)
    rotate(degrees = (phase * 180f / PI).toFloat(), pivot = pos) {
        drawArc(FeatureDark, 0f, 240f, false, Offset(pos.x - radius * 0.75f, pos.y - radius * 0.75f), Size(radius * 1.5f, radius * 1.5f), style = Stroke(radius * 0.22f, cap = StrokeCap.Round))
        drawArc(FeatureDark, 120f, 240f, false, Offset(pos.x - radius * 0.38f, pos.y - radius * 0.38f), Size(radius * 0.76f, radius * 0.76f), style = Stroke(radius * 0.20f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawCheeks(c: Offset, r: Float, alpha: Float) {
    drawOval(CheekCoral.copy(alpha = alpha), Offset(c.x - r * 0.70f, c.y + r * 0.02f), Size(r * 0.32f, r * 0.20f))
    drawOval(CheekCoral.copy(alpha = alpha), Offset(c.x + r * 0.38f, c.y + r * 0.02f), Size(r * 0.32f, r * 0.20f))
}

private fun DrawScope.drawSmileCurve(pos: Offset, width: Float) {
    drawArc(
        color = FeatureDark,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(pos.x - width * 0.5f, pos.y - width * 0.35f),
        size = Size(width, width * 0.65f),
        style = Stroke(width = width * 0.14f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawToothySmile(pos: Offset, width: Float, height: Float, showTeeth: Boolean = false) {
    drawArc(
        color = FeatureDark,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(pos.x - width * 0.5f, pos.y - height * 0.35f),
        size = Size(width, height)
    )
    if (showTeeth) {
        drawArc(
            color = Color.White,
            startAngle = 5f,
            sweepAngle = 170f,
            useCenter = true,
            topLeft = Offset(pos.x - width * 0.45f, pos.y - height * 0.30f),
            size = Size(width * 0.90f, height * 0.38f)
        )
    }
    drawOval(
        color = TonguePink,
        topLeft = Offset(pos.x - width * 0.22f, pos.y + height * 0.30f),
        size = Size(width * 0.44f, height * 0.24f)
    )
}

private fun DrawScope.drawOpenMouth(pos: Offset, width: Float, sad: Boolean) {
    drawArc(
        color = FeatureDark,
        startAngle = if (sad) 180f else 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(pos.x - width * 0.5f, pos.y - width * 0.35f),
        size = Size(width, width * 0.72f)
    )
}

private fun DrawScope.drawKissMouth(pos: Offset, size: Float) {
    val p = Path().apply {
        moveTo(pos.x - size * 0.45f, pos.y - size * 0.35f)
        cubicTo(pos.x + size * 0.45f, pos.y - size * 0.50f, pos.x + size * 0.45f, pos.y - size * 0.04f, pos.x - size * 0.10f, pos.y)
        cubicTo(pos.x + size * 0.45f, pos.y + size * 0.04f, pos.x + size * 0.45f, pos.y + size * 0.50f, pos.x - size * 0.45f, pos.y + size * 0.35f)
    }
    drawPath(p, FeatureDark, style = Stroke(width = size * 0.28f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawWavyMouth(pos: Offset, width: Float, color: Color = FeatureDark) {
    val p = Path().apply {
        moveTo(pos.x - width * 0.5f, pos.y)
        quadraticTo(pos.x - width * 0.25f, pos.y - width * 0.18f, pos.x, pos.y)
        quadraticTo(pos.x + width * 0.25f, pos.y + width * 0.18f, pos.x + width * 0.5f, pos.y)
    }
    drawPath(p, color, style = Stroke(width = width * 0.15f, cap = StrokeCap.Round))
}

private fun DrawScope.drawHeart(pos: Offset, radius: Float) {
    val p = Path().apply {
        moveTo(pos.x, pos.y + radius * 0.85f)
        cubicTo(pos.x - radius * 1.25f, pos.y + radius * 0.10f, pos.x - radius * 0.90f, pos.y - radius * 0.90f, pos.x, pos.y - radius * 0.30f)
        cubicTo(pos.x + radius * 0.90f, pos.y - radius * 0.90f, pos.x + radius * 1.25f, pos.y + radius * 0.10f, pos.x, pos.y + radius * 0.85f)
    }
    drawPath(p, Brush.radialGradient(listOf(Color(0xFFFF758F), HeartRuby, Color(0xFFA8001E)), center = Offset(pos.x - radius * 0.25f, pos.y - radius * 0.25f), radius = radius * 1.4f))
}

private fun DrawScope.drawTearDrop(pos: Offset, size: Float, rotDeg: Float) {
    rotate(degrees = rotDeg, pivot = pos) {
        val p = Path().apply {
            moveTo(pos.x, pos.y - size)
            quadraticTo(pos.x + size * 0.72f, pos.y + size * 0.25f, pos.x, pos.y + size * 0.75f)
            quadraticTo(pos.x - size * 0.72f, pos.y + size * 0.25f, pos.x, pos.y - size)
        }
        drawPath(p, Brush.verticalGradient(listOf(Color(0xFF9BE7FF), TearCyan, Color(0xFF0077CC))))
    }
}

private fun DrawScope.drawFourPointStar(pos: Offset, radius: Float, inner: Color, outer: Color, rotDeg: Float) {
    rotate(degrees = rotDeg, pivot = pos) {
        val p = Path().apply {
            moveTo(pos.x, pos.y - radius)
            quadraticTo(pos.x + radius * 0.16f, pos.y - radius * 0.16f, pos.x + radius, pos.y)
            quadraticTo(pos.x + radius * 0.16f, pos.y + radius * 0.16f, pos.x, pos.y + radius)
            quadraticTo(pos.x - radius * 0.16f, pos.y + radius * 0.16f, pos.x - radius, pos.y)
            quadraticTo(pos.x - radius * 0.16f, pos.y - radius * 0.16f, pos.x, pos.y - radius)
        }
        drawPath(p, Brush.radialGradient(listOf(inner, outer), center = pos, radius = radius))
    }
}

private fun DrawScope.drawGoldenHand(pos: Offset, size: Float, angleDeg: Float) {
    rotate(degrees = angleDeg, pivot = pos) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(GoldLight, GoldMid, GoldDeep)),
            topLeft = Offset(pos.x - size * 0.42f, pos.y - size * 0.55f),
            size = Size(size * 0.84f, size * 1.1f),
            cornerRadius = CornerRadius(size * 0.38f)
        )
        drawRoundRect(
            color = GoldRim,
            topLeft = Offset(pos.x - size * 0.42f, pos.y - size * 0.55f),
            size = Size(size * 0.84f, size * 1.1f),
            cornerRadius = CornerRadius(size * 0.38f),
            style = Stroke(size * 0.08f)
        )
    }
}

private fun DrawScope.drawThumbsUp(pos: Offset, size: Float, mirror: Boolean) {
    val s = if (mirror) -1f else 1f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(GoldLight, GoldMid, GoldDeep)),
        topLeft = Offset(pos.x - size * 0.35f, pos.y - size * 0.25f),
        size = Size(size * 0.70f, size * 0.65f),
        cornerRadius = CornerRadius(size * 0.22f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(GoldLight, GoldDeep)),
        topLeft = Offset(pos.x - size * 0.10f * s - size * 0.12f, pos.y - size * 0.72f),
        size = Size(size * 0.26f, size * 0.55f),
        cornerRadius = CornerRadius(size * 0.13f)
    )
}

private fun DrawScope.drawZLetter(pos: Offset, size: Float, color: Color) {
    val p = Path().apply {
        moveTo(pos.x - size * 0.5f, pos.y - size * 0.5f)
        lineTo(pos.x + size * 0.5f, pos.y - size * 0.5f)
        lineTo(pos.x - size * 0.5f, pos.y + size * 0.5f)
        lineTo(pos.x + size * 0.5f, pos.y + size * 0.5f)
    }
    drawPath(p, color, style = Stroke(width = size * 0.30f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawPartyHat(top: Offset, size: Float) {
    val p = Path().apply {
        moveTo(top.x, top.y)
        lineTo(top.x - size * 0.46f, top.y + size * 0.78f)
        lineTo(top.x + size * 0.46f, top.y + size * 0.78f)
        close()
    }
    drawPath(p, Brush.linearGradient(listOf(Color(0xFF42A5F5), Color(0xFFEC407A))))
    drawCircle(GoldLight, radius = size * 0.14f, center = top)
}

private fun DrawScope.drawPartyHorn(pos: Offset, size: Float) {
    val p = Path().apply {
        moveTo(pos.x - size * 0.2f, pos.y)
        lineTo(pos.x + size * 0.65f, pos.y - size * 0.24f)
        lineTo(pos.x + size * 0.55f, pos.y + size * 0.30f)
        close()
    }
    drawPath(p, Brush.linearGradient(listOf(Color(0xFFFF5252), GoldMid)))
}

private fun DrawScope.drawConfettiBurst(c: Offset, r: Float, t: Float) {
    val colors = listOf(HeartRuby, TearCyan, GoldLight, Color(0xFF69F0AE))
    colors.forEachIndexed { idx, col ->
        val ang = (idx * 75f + sin(t) * 18f) * PI / 180.0
        val dist = r * 1.04f
        drawCircle(col, radius = r * 0.11f, center = Offset(c.x + (cos(ang) * dist).toFloat(), c.y + (sin(ang) * dist).toFloat()))
    }
}

private fun DrawScope.drawBolt(pos: Offset, size: Float) {
    val p = Path().apply {
        moveTo(pos.x + size * 0.15f, pos.y - size * 0.5f)
        lineTo(pos.x - size * 0.25f, pos.y + size * 0.05f)
        lineTo(pos.x + size * 0.05f, pos.y + size * 0.05f)
        lineTo(pos.x - size * 0.18f, pos.y + size * 0.55f)
    }
    drawPath(p, Color(0xFFFFEA00), style = Stroke(width = size * 0.22f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawMusicNote(pos: Offset, size: Float, color: Color) {
    drawCircle(color, radius = size * 0.28f, center = Offset(pos.x - size * 0.20f, pos.y + size * 0.30f))
    drawLine(color, Offset(pos.x + size * 0.05f, pos.y + size * 0.28f), Offset(pos.x + size * 0.05f, pos.y - size * 0.45f), strokeWidth = size * 0.18f, cap = StrokeCap.Round)
    drawLine(color, Offset(pos.x + size * 0.05f, pos.y - size * 0.45f), Offset(pos.x + size * 0.45f, pos.y - size * 0.25f), strokeWidth = size * 0.18f, cap = StrokeCap.Round)
}
