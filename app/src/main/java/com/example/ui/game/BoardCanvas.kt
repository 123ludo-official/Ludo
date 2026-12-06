package com.example.ui.game

import androidx.compose.animation.core.Animatable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.engine.BoardTheme
import com.example.engine.GameVariant
import com.example.engine.GridCoord
import com.example.engine.LudoGeometry
import com.example.engine.LudoState
import com.example.engine.TokenSkin
import com.example.engine.TurnPhase
import com.example.ui.BoardBurst
import com.example.ui.PawnHopAnim
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class RenderedPawn(
    val seat: Int,
    val tokenIndex: Int,
    val center: Offset,
    val radius: Float,
    val isSelectable: Boolean
)

@Composable
fun LudoBoardCanvas(
    state: LudoState,
    theme: BoardTheme,
    tokenSkin: TokenSkin,
    hopAnim: PawnHopAnim?,
    shakeSeq: Int,
    burst: BoardBurst?,
    onPawnTapped: (seat: Int, tokenIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shakeAnim = remember { Animatable(0f) }
    val burstAnim = remember { Animatable(0f) }

    LaunchedEffect(shakeSeq) {
        if (shakeSeq > 0) {
            shakeAnim.snapTo(0f)
            shakeAnim.animateTo(1f, animationSpec = tween(320))
        }
    }

    LaunchedEffect(burst?.id) {
        if (burst != null) {
            burstAnim.snapTo(0f)
            burstAnim.animateTo(1f, animationSpec = tween(520, easing = FastOutSlowInEasing))
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "pawn_pulse")
    val selectPulse by pulseTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "select_pulse"
    )

    var lastRenderedPawns by remember { mutableStateOf<List<RenderedPawn>>(emptyList()) }
    var lastCellSize by remember { mutableStateOf(1f) }

    val shakeOffset = if (shakeAnim.isRunning) {
        val t = shakeAnim.value
        val decay = 1f - t
        Offset(
            x = sin(t * 28f) * 9f * decay,
            y = cos(t * 22f) * 6f * decay
        )
    } else Offset.Zero

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("ludo_board_canvas")
            .semantics { contentDescription = "123 Ludo tabletop board" }
            .pointerInput(state.phase, state.activeSeat, state.movablePawnIndices) {
                detectTapGestures { tap ->
                    if (state.phase != TurnPhase.PICK_PAWN || !state.isHumanTurn) return@detectTapGestures
                    val hitRadius = maxOf(lastCellSize * 0.72f, 28f)
                    val matched = lastRenderedPawns
                        .filter { it.isSelectable }
                        .minByOrNull { hypot(tap.x - it.center.x, tap.y - it.center.y) }
                    if (matched != null && hypot(tap.x - matched.center.x, tap.y - matched.center.y) <= hitRadius) {
                        onPawnTapped(matched.seat, matched.tokenIndex)
                    }
                }
            }
    ) {
        val boardDim = size.minDimension
        val frameThickness = boardDim * 0.036f
        val innerOrigin = Offset(frameThickness, frameThickness)
        val innerSize = boardDim - frameThickness * 2f
        val cell = innerSize / 15f
        lastCellSize = cell

        withTransform({
            translate(left = shakeOffset.x, top = shakeOffset.y)
        }) {
            // 1. Cast Shadow beneath physical timber/marble board
            drawRoundRect(
                color = Color(0x7A000000),
                topLeft = Offset(frameThickness * 0.25f, frameThickness * 0.45f),
                size = Size(boardDim - frameThickness * 0.2f, boardDim - frameThickness * 0.1f),
                cornerRadius = CornerRadius(boardDim * 0.05f)
            )

            // 2. Outer Beveled Hardwood / Stone Frame
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(theme.frameLight, theme.frameDark),
                    start = Offset.Zero,
                    end = Offset(boardDim, boardDim)
                ),
                topLeft = Offset.Zero,
                size = Size(boardDim, boardDim),
                cornerRadius = CornerRadius(boardDim * 0.048f)
            )

            // Brass inlay outer trim
            drawRoundRect(
                color = theme.trimBrass.copy(alpha = 0.65f),
                topLeft = Offset(frameThickness * 0.36f, frameThickness * 0.36f),
                size = Size(boardDim - frameThickness * 0.72f, boardDim - frameThickness * 0.72f),
                cornerRadius = CornerRadius(boardDim * 0.038f),
                style = Stroke(width = 2.2f)
            )

            // Recessed inner ivory playing surface
            drawRoundRect(
                color = WalnutDark,
                topLeft = Offset(innerOrigin.x - 2f, innerOrigin.y - 2f),
                size = Size(innerSize + 4f, innerSize + 4f),
                cornerRadius = CornerRadius(boardDim * 0.018f)
            )

            // 3. Draw 52 outer track cells
            for (idx in LudoGeometry.PATH.indices) {
                val c = LudoGeometry.PATH[idx]
                val tl = Offset(innerOrigin.x + c.x * cell, innerOrigin.y + c.y * cell)

                val startSeat = LudoGeometry.START_INDEX.indexOf(idx)
                if (startSeat >= 0) {
                    val sc = theme.seatColors[startSeat]
                    drawInlaidCell(tl, cell, sc.copy(alpha = 0.90f), sc.copy(alpha = 0.68f), theme.trimBrass)
                    drawBrassStar(Offset(tl.x + cell * 0.5f, tl.y + cell * 0.5f), cell * 0.28f, WarmIvory.copy(alpha = 0.92f))
                } else {
                    drawInlaidCell(tl, cell, theme.ivoryTileTop, theme.ivoryTileBottom, Color(0xFFBBA984))
                    if (idx in LudoGeometry.SAFE_TRACK_INDICES) {
                        drawBrassStar(
                            Offset(tl.x + cell * 0.5f, tl.y + cell * 0.5f),
                            cell * 0.27f,
                            theme.trimBrass
                        )
                    }
                }
            }

            // 4. Draw Arrow Mode engraved directional chevrons when variant == ARROW
            if (state.variant == GameVariant.ARROW) {
                drawArrowMarkers(innerOrigin, cell, theme)
            }

            // 5. Draw 4 Home Stretch lanes
            for (seat in 0..3) {
                val sc = theme.seatColors[seat]
                val locked = (state.variant == GameVariant.QUICK || state.variant == GameVariant.MASTER) &&
                    !state.capturedUnlock[seat] &&
                    seat in state.activeSeats
                LudoGeometry.HOME_LANES[seat].forEachIndexed { laneIdx, gc ->
                    val tl = Offset(innerOrigin.x + gc.x * cell, innerOrigin.y + gc.y * cell)
                    drawInlaidCell(
                        tl,
                        cell,
                        sc.copy(alpha = if (locked) 0.34f else 0.88f),
                        sc.copy(alpha = if (locked) 0.24f else 0.64f),
                        theme.trimBrass.copy(alpha = 0.6f)
                    )
                    if (locked && laneIdx == 0) {
                        // Subtle brass lock gate bar across entry
                        val cx = tl.x + cell * 0.5f
                        val cy = tl.y + cell * 0.5f
                        drawCircle(Color(0xBB150C02), radius = cell * 0.24f, center = Offset(cx, cy))
                        drawCircle(
                            theme.trimBrass,
                            radius = cell * 0.24f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.6f)
                        )
                    }
                }
            }

            // 6. Draw 4 Corner Bases & Felt-lined Nests
            for (seat in 0..3) {
                drawCornerBase(
                    seat = seat,
                    innerOrigin = innerOrigin,
                    cell = cell,
                    seatColor = theme.seatColors[seat],
                    trimBrass = theme.trimBrass,
                    isActiveSeat = seat == state.activeSeat,
                    isParticipant = seat in state.activeSeats
                )
            }

            // 7. Draw Center Royal Finish Court (3x3 cells at 6..8)
            drawCenterCourt(innerOrigin, cell, theme)

            // 8. Compute & Render Pawns (with smart grid grouping & animated hop arc)
            val pawnList = mutableListOf<RenderedPawn>()
            val coordBuckets = mutableMapOf<String, MutableList<Pair<Int, Int>>>()

            for (seat in state.activeSeats) {
                state.positions[seat].forEachIndexed { idx, prog ->
                    val isBeingAnimated = hopAnim != null && hopAnim.seat == seat && hopAnim.tokenIndex == idx
                    if (!isBeingAnimated) {
                        val gc = LudoGeometry.coordFor(seat, idx, prog)
                        val key = if (prog < 0) "nest_${seat}_$idx" else "${gc.x.toInt()}_${gc.y.toInt()}_${prog == 56}"
                        coordBuckets.getOrPut(key) { mutableListOf() }.add(seat to idx)
                    }
                }
            }

            // Static & selectable pawns
            for ((_, occupants) in coordBuckets) {
                val count = occupants.size
                occupants.forEachIndexed { orderIdx, (seat, tokenIdx) ->
                    val prog = state.positions[seat][tokenIdx]
                    val gc = LudoGeometry.coordFor(seat, tokenIdx, prog)
                    val baseCenter = Offset(
                        x = innerOrigin.x + (gc.x + 0.5f) * cell,
                        y = innerOrigin.y + (gc.y + 0.5f) * cell
                    )

                    val spreadOffset = if (count > 1 && prog >= 0) {
                        val angle = (orderIdx.toFloat() / count) * 2f * PI.toFloat()
                        val dist = cell * if (count == 2) 0.16f else 0.20f
                        Offset(cos(angle) * dist, sin(angle) * dist)
                    } else Offset.Zero

                    val scaleFactor = when {
                        prog == 56 -> 0.62f
                        count >= 3 -> 0.72f
                        count == 2 -> 0.82f
                        else -> 1.0f
                    }
                    val radius = cell * 0.36f * scaleFactor
                    val selectable = state.phase == TurnPhase.PICK_PAWN &&
                        state.isHumanTurn &&
                        seat == state.activeSeat &&
                        tokenIdx in state.movablePawnIndices

                    val finalCenter = baseCenter + spreadOffset
                    pawnList.add(RenderedPawn(seat, tokenIdx, finalCenter, radius, selectable))
                }
            }

            // Draw non-selectable first, selectable above
            pawnList.sortedBy { if (it.isSelectable) 1 else 0 }.forEach { pawn ->
                drawLathedPawn(
                    center = pawn.center,
                    radius = pawn.radius,
                    seatColor = theme.seatColors[pawn.seat],
                    tokenSkin = tokenSkin,
                    elevation = if (pawn.isSelectable) 0.25f else 0f,
                    selectionPulse = if (pawn.isSelectable) selectPulse else 0f
                )
            }

            // Draw active animated hopping pawn on top with parabolic lift arc
            if (hopAnim != null && hopAnim.path.size >= 2) {
                val segments = hopAnim.path.size - 1
                val scaled = hopAnim.progress.coerceIn(0f, 1f) * segments
                val segIdx = scaled.toInt().coerceIn(0, segments - 1)
                val localT = (scaled - segIdx).coerceIn(0f, 1f)
                val a = hopAnim.path[segIdx]
                val b = hopAnim.path[segIdx + 1]
                val interpX = a.x + (b.x - a.x) * localT
                val interpY = a.y + (b.y - a.y) * localT
                val arcLift = sin(localT * PI.toFloat())
                val c = Offset(
                    x = innerOrigin.x + (interpX + 0.5f) * cell,
                    y = innerOrigin.y + (interpY + 0.5f) * cell
                )
                drawLathedPawn(
                    center = c,
                    radius = cell * 0.38f,
                    seatColor = theme.seatColors[hopAnim.seat],
                    tokenSkin = tokenSkin,
                    elevation = 0.4f + arcLift * 0.9f,
                    selectionPulse = 0f
                )
            }

            // 9. Particle impact burst on capture / arrow / finish
            if (burst != null && burstAnim.isRunning) {
                val p = burstAnim.value
                val c = Offset(
                    x = innerOrigin.x + (burst.coord.x + 0.5f) * cell,
                    y = innerOrigin.y + (burst.coord.y + 0.5f) * cell
                )
                val burstColor = if (burst.isCapture) ChampagneGold else theme.seatColors[burst.seat]
                val alpha = (1f - p).coerceIn(0f, 1f)
                drawCircle(
                    color = burstColor.copy(alpha = alpha * 0.55f),
                    radius = cell * (0.4f + p * 1.6f),
                    center = c,
                    style = Stroke(width = 3.5f * (1f - p * 0.6f))
                )
                for (i in 0 until 12) {
                    val ang = (i * 30f) * (PI.toFloat() / 180f)
                    val dist = cell * (0.25f + p * 1.45f)
                    val pt = Offset(c.x + cos(ang) * dist, c.y + sin(ang) * dist)
                    drawCircle(
                        color = burstColor.copy(alpha = alpha),
                        radius = (1f - p) * cell * 0.11f,
                        center = pt
                    )
                }
            }

            lastRenderedPawns = pawnList
        }
    }
}

private fun DrawScope.drawInlaidCell(
    topLeft: Offset,
    cell: Float,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bottomColor),
            startY = topLeft.y,
            endY = topLeft.y + cell
        ),
        topLeft = topLeft,
        size = Size(cell, cell)
    )
    drawRect(
        color = borderColor.copy(alpha = 0.65f),
        topLeft = topLeft,
        size = Size(cell, cell),
        style = Stroke(width = 1.1f)
    )
}

private fun DrawScope.drawCornerBase(
    seat: Int,
    innerOrigin: Offset,
    cell: Float,
    seatColor: Color,
    trimBrass: Color,
    isActiveSeat: Boolean,
    isParticipant: Boolean
) {
    val corner = LudoGeometry.BASE_CORNERS[seat]
    val tl = Offset(innerOrigin.x + corner.x * cell, innerOrigin.y + corner.y * cell)
    val baseSize = cell * 6f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                seatColor.copy(alpha = if (isParticipant) 0.96f else 0.52f),
                seatColor.copy(alpha = if (isParticipant) 0.72f else 0.36f)
            ),
            start = tl,
            end = Offset(tl.x + baseSize, tl.y + baseSize)
        ),
        topLeft = tl,
        size = Size(baseSize, baseSize)
    )

    // Brass perimeter framing
    drawRect(
        color = if (isActiveSeat) ChampagneGold else trimBrass.copy(alpha = 0.6f),
        topLeft = tl,
        size = Size(baseSize, baseSize),
        style = Stroke(width = if (isActiveSeat) 3.4f else 1.4f)
    )

    // Inner recessed ivory plaza
    val plazaPad = cell * 0.85f
    val plazaSize = baseSize - plazaPad * 2f
    val plazaTl = Offset(tl.x + plazaPad, tl.y + plazaPad)
    drawRoundRect(
        color = Color(0x45000000),
        topLeft = Offset(plazaTl.x + 2f, plazaTl.y + 3f),
        size = Size(plazaSize, plazaSize),
        cornerRadius = CornerRadius(cell * 0.55f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFDF8EC), Color(0xFFE7DBC0))
        ),
        topLeft = plazaTl,
        size = Size(plazaSize, plazaSize),
        cornerRadius = CornerRadius(cell * 0.55f)
    )
    drawRoundRect(
        color = trimBrass.copy(alpha = 0.55f),
        topLeft = plazaTl,
        size = Size(plazaSize, plazaSize),
        cornerRadius = CornerRadius(cell * 0.55f),
        style = Stroke(width = 1.5f)
    )

    // 4 recessed felt-lined nest sockets
    for (offset in LudoGeometry.NEST_OFFSETS) {
        val c = Offset(tl.x + (offset.x + 0.5f) * cell, tl.y + (offset.y + 0.5f) * cell)
        drawCircle(
            color = seatColor.copy(alpha = 0.26f),
            radius = cell * 0.50f,
            center = c
        )
        drawCircle(
            color = seatColor.copy(alpha = 0.85f),
            radius = cell * 0.44f,
            center = c,
            style = Stroke(width = 2.0f)
        )
    }
}

private fun DrawScope.drawCenterCourt(
    innerOrigin: Offset,
    cell: Float,
    theme: BoardTheme
) {
    val left = innerOrigin.x + 6f * cell
    val top = innerOrigin.y + 6f * cell
    val right = innerOrigin.x + 9f * cell
    val bottom = innerOrigin.y + 9f * cell
    val cx = innerOrigin.x + 7.5f * cell
    val cy = innerOrigin.y + 7.5f * cell

    val triangles = listOf(
        // Seat 0 Left
        listOf(Offset(left, top), Offset(cx, cy), Offset(left, bottom)) to theme.seatColors[0],
        // Seat 1 Top
        listOf(Offset(left, top), Offset(right, top), Offset(cx, cy)) to theme.seatColors[1],
        // Seat 2 Right
        listOf(Offset(right, top), Offset(right, bottom), Offset(cx, cy)) to theme.seatColors[2],
        // Seat 3 Bottom
        listOf(Offset(left, bottom), Offset(cx, cy), Offset(right, bottom)) to theme.seatColors[3]
    )

    for ((pts, col) in triangles) {
        val p = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            lineTo(pts[1].x, pts[1].y)
            lineTo(pts[2].x, pts[2].y)
            close()
        }
        drawPath(p, color = col.copy(alpha = 0.92f))
        drawPath(p, color = theme.trimBrass, style = Stroke(width = 1.6f))
    }

    // Center inlaid brass medallion
    drawCircle(
        color = Color(0x66000000),
        radius = cell * 0.44f,
        center = Offset(cx, cy + 1.5f)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(ChampagneGold, BurnishedGold)),
        radius = cell * 0.40f,
        center = Offset(cx, cy)
    )
    drawBrassStar(Offset(cx, cy), cell * 0.25f, WalnutDark)
}

private fun DrawScope.drawBrassStar(center: Offset, outerRadius: Float, color: Color) {
    val innerRadius = outerRadius * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawArrowMarkers(innerOrigin: Offset, cell: Float, theme: BoardTheme) {
    // Draw clean brass engraved chevrons on corner and shortcut cells relative to seat 3 visual clarity
    val arrowCells = listOf(4, 17, 30, 43, 9, 22, 35, 48)
    for (q in arrowCells) {
        val nextQ = when (q) {
            48 -> 51
            9, 22, 35 -> q + 4
            else -> q + 1
        }
        val fromGc = LudoGeometry.coordFor(3, 0, q)
        val toGc = LudoGeometry.coordFor(3, 0, nextQ)
        val a = Offset(innerOrigin.x + (fromGc.x + 0.5f) * cell, innerOrigin.y + (fromGc.y + 0.5f) * cell)
        val b = Offset(innerOrigin.x + (toGc.x + 0.5f) * cell, innerOrigin.y + (toGc.y + 0.5f) * cell)
        val dx = b.x - a.x
        val dy = b.y - a.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val ux = dx / len
        val uy = dy / len

        val tip = Offset(a.x + ux * cell * 0.28f, a.y + uy * cell * 0.28f)
        val tail = Offset(a.x - ux * cell * 0.22f, a.y - uy * cell * 0.22f)
        val color = if (q in LudoGeometry.ARROW_SHORTCUTS || q == LudoGeometry.ARROW_ARRIVAL) {
            theme.seatColors[3]
        } else {
            theme.trimBrass
        }

        drawLine(
            color = color.copy(alpha = 0.82f),
            start = tail,
            end = tip,
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
        val wing1 = Offset(tip.x - ux * cell * 0.14f - uy * cell * 0.12f, tip.y - uy * cell * 0.14f + ux * cell * 0.12f)
        val wing2 = Offset(tip.x - ux * cell * 0.14f + uy * cell * 0.12f, tip.y - uy * cell * 0.14f - ux * cell * 0.12f)
        drawLine(color.copy(alpha = 0.85f), tip, wing1, strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(color.copy(alpha = 0.85f), tip, wing2, strokeWidth = 2.4f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawLathedPawn(
    center: Offset,
    radius: Float,
    seatColor: Color,
    tokenSkin: TokenSkin,
    elevation: Float,
    selectionPulse: Float
) {
    val liftY = -elevation * radius * 0.9f
    val pawnCenter = Offset(center.x, center.y + liftY)

    // Soft ambient shadow cast onto board
    drawCircle(
        color = Color.Black.copy(alpha = (0.42f - elevation * 0.16f).coerceIn(0.15f, 0.45f)),
        radius = radius * (1.06f + elevation * 0.22f),
        center = Offset(center.x + elevation * radius * 0.16f, center.y + radius * 0.22f)
    )

    // Pulsing selectable halo
    if (selectionPulse > 0f) {
        drawCircle(
            color = ChampagneGold.copy(alpha = 0.45f * selectionPulse),
            radius = radius * (1.28f + selectionPulse * 0.18f),
            center = pawnCenter,
            style = Stroke(width = 3.2f)
        )
    }

    // Extruded metallic lathe collar (3D thickness)
    drawCircle(
        color = Color(0xFF1A0E04),
        radius = radius * 1.04f,
        center = Offset(pawnCenter.x, pawnCenter.y + radius * 0.14f)
    )
    drawCircle(
        brush = Brush.verticalGradient(listOf(tokenSkin.rimColor, Color(0xFF5C4212))),
        radius = radius * 1.02f,
        center = Offset(pawnCenter.x, pawnCenter.y + radius * 0.06f)
    )

    // Jewel enamel body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f),
                seatColor,
                Color(
                    red = (seatColor.red * 0.45f).coerceIn(0f, 1f),
                    green = (seatColor.green * 0.45f).coerceIn(0f, 1f),
                    blue = (seatColor.blue * 0.45f).coerceIn(0f, 1f)
                )
            ),
            center = Offset(pawnCenter.x - radius * 0.26f, pawnCenter.y - radius * 0.28f),
            radius = radius * 1.35f
        ),
        radius = radius * 0.88f,
        center = pawnCenter
    )

    // Engraved lathe ring
    drawCircle(
        color = tokenSkin.rimColor.copy(alpha = 0.85f),
        radius = radius * 0.62f,
        center = pawnCenter,
        style = Stroke(width = 1.6f)
    )

    // Optional sovereign crown diamond stud in center
    if (tokenSkin.crownEmblem) {
        drawBrassStar(pawnCenter, radius * 0.34f, tokenSkin.rimColor)
    } else {
        drawCircle(
            color = tokenSkin.rimColor.copy(alpha = 0.90f),
            radius = radius * 0.22f,
            center = pawnCenter
        )
    }

    // Specular enamel glint
    drawCircle(
        color = Color.White.copy(alpha = 0.45f + tokenSkin.metallicFactor * 0.25f),
        radius = radius * 0.16f,
        center = Offset(pawnCenter.x - radius * 0.30f, pawnCenter.y - radius * 0.30f)
    )
}
