package com.example.ui.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.engine.BoardTheme
import com.example.engine.JackarooGeometry
import com.example.engine.JackarooState
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.WalnutDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class RenderedMarble(
    val seat: Int,
    val marbleIndex: Int,
    val center: Offset,
    val selectable: Boolean
)

@Composable
fun JackarooBoardCanvas(
    state: JackarooState,
    theme: BoardTheme,
    onMarbleTapped: (seat: Int, marbleIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "jackaroo_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "marble_pulse"
    )

    var renderedMarbles by remember { mutableStateOf<List<RenderedMarble>>(emptyList()) }
    var hitRadiusPx by remember { mutableStateOf(30f) }

    val selectableMyMarbles = remember(state.availableOptions) {
        state.availableOptions.map { it.marbleIndex }.toSet()
    }
    val controlled = remember(state.positions, state.activeSeat, state.mode) {
        com.example.engine.JackarooEngine.controlledSeat(state, state.activeSeat)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("jackaroo_board_canvas")
            .semantics { contentDescription = "Jackaroo 68-hole tabletop board" }
            .pointerInput(state.activeSeat, state.availableOptions) {
                detectTapGestures { tap ->
                    if (!state.isHumanTurn || state.isGameOver) return@detectTapGestures
                    val hit = renderedMarbles
                        .filter { it.selectable }
                        .minByOrNull { hypot(tap.x - it.center.x, tap.y - it.center.y) }
                    if (hit != null && hypot(tap.x - hit.center.x, tap.y - hit.center.y) <= hitRadiusPx) {
                        onMarbleTapped(hit.seat, hit.marbleIndex)
                    }
                }
            }
    ) {
        val dim = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val boardR = dim * 0.485f
        hitRadiusPx = (dim * 0.048f).coerceAtLeast(26f)

        // Drop shadow under circular carved walnut board
        drawCircle(
            color = Color(0x88000000),
            radius = boardR * 1.02f,
            center = Offset(center.x, center.y + dim * 0.015f)
        )

        // Carved timber / salon body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(theme.frameLight, theme.frameDark, WalnutDark),
                center = Offset(center.x - boardR * 0.2f, center.y - boardR * 0.25f),
                radius = boardR * 1.3f
            ),
            radius = boardR,
            center = center
        )

        // Brass perimeter inlay rings
        drawCircle(
            color = theme.trimBrass.copy(alpha = 0.72f),
            radius = boardR * 0.96f,
            center = center,
            style = Stroke(width = dim * 0.008f)
        )
        drawCircle(
            color = AntiqueBrass.copy(alpha = 0.45f),
            radius = boardR * 0.74f,
            center = center,
            style = Stroke(width = dim * 0.004f)
        )

        // Subtle center medallion
        drawCircle(
            brush = Brush.radialGradient(listOf(theme.ivoryTileTop.copy(alpha = 0.14f), Color.Transparent)),
            radius = dim * 0.12f,
            center = center
        )
        drawCircle(
            color = BurnishedGold.copy(alpha = 0.48f),
            radius = dim * 0.075f,
            center = center,
            style = Stroke(width = 2.2f)
        )

        val pitR = dim * 0.0135f
        // Draw 68 perimeter milled brass/walnut pits
        for (abs in 0 until JackarooGeometry.TRACK_LEN) {
            val angleDeg = -135.0 + (abs.toDouble() / JackarooGeometry.TRACK_LEN.toDouble()) * 360.0
            val ang = angleDeg * PI / 180.0
            val r = dim * 0.425f
            val pt = Offset(center.x + (cos(ang) * r).toFloat(), center.y + (sin(ang) * r).toFloat())

            val entryOwner = JackarooGeometry.ENTRY_HOLES.indexOf(abs)
            if (entryOwner >= 0) {
                val sc = theme.seatColors[entryOwner]
                drawCircle(color = sc.copy(alpha = 0.45f), radius = pitR * 1.55f, center = pt)
                drawCircle(color = ChampagneGold, radius = pitR * 1.55f, center = pt, style = Stroke(width = 2f))
            }
            drawCircle(color = Color(0xFF0A0502), radius = pitR, center = pt)
            drawCircle(
                color = AntiqueBrass.copy(alpha = 0.55f),
                radius = pitR,
                center = pt,
                style = Stroke(width = 1.2f)
            )
        }

        // Draw 4 corner marble nests + 4x4 home lane pits
        for (seat in 0..3) {
            val sc = theme.seatColors[seat]
            val baseAng = listOf(225.0, 315.0, 45.0, 135.0)[seat] * PI / 180.0
            val nestCenter = Offset(
                center.x + cos(baseAng).toFloat() * dim * 0.35f,
                center.y + sin(baseAng).toFloat() * dim * 0.35f
            )
            drawCircle(
                color = sc.copy(alpha = 0.16f),
                radius = dim * 0.095f,
                center = nestCenter
            )
            drawCircle(
                color = sc.copy(alpha = 0.6f),
                radius = dim * 0.095f,
                center = nestCenter,
                style = Stroke(width = 1.6f)
            )

            for (mIdx in 0..3) {
                val nCoord = JackarooGeometry.normalizedCoord(seat, mIdx, -1)
                val nPos = Offset(nCoord.x * dim, nCoord.y * dim)
                drawCircle(color = Color(0xFF0A0502), radius = pitR * 1.12f, center = nPos)
            }

            for (hProg in 68..71) {
                val hCoord = JackarooGeometry.normalizedCoord(seat, 0, hProg)
                val hPos = Offset(hCoord.x * dim, hCoord.y * dim)
                drawCircle(color = sc.copy(alpha = 0.38f), radius = pitR * 1.38f, center = hPos)
                drawCircle(color = sc, radius = pitR * 1.38f, center = hPos, style = Stroke(width = 1.6f))
                drawCircle(color = Color(0xFF0A0502), radius = pitR * 0.9f, center = hPos)
            }
        }

        // Render marbles on board
        val marbleR = dim * 0.0235f
        val newRendered = mutableListOf<RenderedMarble>()
        for (seat in 0..3) {
            val sc = theme.seatColors[seat]
            state.positions[seat].forEachIndexed { idx, prog ->
                val nc = JackarooGeometry.normalizedCoord(seat, idx, prog)
                val pos = Offset(nc.x * dim, nc.y * dim)
                val selectable = state.isHumanTurn && seat == controlled && idx in selectableMyMarbles
                drawGlassMarble(
                    center = pos,
                    radius = marbleR,
                    seatColor = sc,
                    pulse = if (selectable) pulse else 0f
                )
                newRendered.add(RenderedMarble(seat, idx, pos, selectable))
            }
        }
        renderedMarbles = newRendered
    }
}

private fun DrawScope.drawGlassMarble(
    center: Offset,
    radius: Float,
    seatColor: Color,
    pulse: Float
) {
    // Ground shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.50f),
        radius = radius * 1.12f,
        center = Offset(center.x + radius * 0.14f, center.y + radius * 0.22f)
    )

    if (pulse > 0f) {
        drawCircle(
            color = ChampagneGold.copy(alpha = 0.65f * pulse),
            radius = radius * (1.35f + pulse * 0.22f),
            center = center,
            style = Stroke(width = 3.2f)
        )
    }

    // Polished glass sphere with deep core & caustic bottom glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.65f),
                seatColor,
                Color(
                    red = (seatColor.red * 0.35f).coerceIn(0f, 1f),
                    green = (seatColor.green * 0.35f).coerceIn(0f, 1f),
                    blue = (seatColor.blue * 0.35f).coerceIn(0f, 1f)
                )
            ),
            center = Offset(center.x - radius * 0.32f, center.y - radius * 0.34f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )

    drawCircle(
        color = ChampagneGold.copy(alpha = 0.65f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.2f)
    )

    // Sharp specular highlight dot
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.26f,
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f)
    )
}
