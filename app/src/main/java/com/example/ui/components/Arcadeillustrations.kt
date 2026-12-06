package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcadeEmeraldGlass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DiamondDeep
import com.example.ui.theme.DiamondSapphire

fun formatArcadeCount(n: Int): String {
    return when {
        n >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", n / 1_000_000f)
        n >= 10_000 -> String.format(java.util.Locale.US, "%.1fK", n / 1_000f)
        else -> formatCompactCount(n)
    }
}

@Composable
fun ArcadeCurrencyPill(
    isGems: Boolean,
    amount: Int,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xCC062818),
        border = BorderStroke(1.dp, Color(0x5547C884)),
        shape = RoundedCornerShape(50),
        modifier = modifier.height(30.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(start = 4.dp, end = 3.dp)
        ) {
            // 3D Coin or Gem Icon
            Canvas(modifier = Modifier.size(20.dp)) {
                val r = size.minDimension / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                if (isGems) {
                    val path = Path().apply {
                        moveTo(c.x, c.y - r * 0.9f)
                        lineTo(c.x + r * 0.85f, c.y - r * 0.2f)
                        lineTo(c.x + r * 0.55f, c.y + r * 0.85f)
                        lineTo(c.x - r * 0.55f, c.y + r * 0.85f)
                        lineTo(c.x - r * 0.85f, c.y - r * 0.2f)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(listOf(Color(0xFF8BE4FF), DiamondSapphire, DiamondDeep))
                    )
                    drawPath(path = path, color = Color(0xAAFFFFFF), style = Stroke(1.2f))
                } else {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFFFFEE88), BurnishedGold, Color(0xFFB36B00))),
                        radius = r * 0.92f,
                        center = c
                    )
                    drawCircle(color = Color(0xFFFFF5B8), radius = r * 0.68f, center = c, style = Stroke(1.4f))
                }
            }

            Text(
                text = formatArcadeCount(amount),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(ChampagneGold, BurnishedGold)))
                    .clickable(onClick = onAddClick)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add",
                    tint = Color(0xFF4A2800),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun LeagueRankBanner(
    leagueRank: Int,
    globalRankText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ArcadeEmeraldGlass,
        border = BorderStroke(1.dp, Color(0x4467E8A5)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: League
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "League",
                        tint = Color(0xFFE3EEF5),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "League",
                        color = Color(0xFFD0F5E0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "No.$leagueRank",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Center Divider
            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .width(1.dp)
                    .height(24.dp)
                    .background(Color(0x44FFFFFF))
            )

            // Right: Global Rank
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = globalRankText,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "Rank",
                        color = Color(0xFFD0F5E0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = "Rank",
                        tint = ChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CollectionBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1F9D5A), Color(0xFF0C522E))))
                .border(1.5.dp, ChampagneGold, RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.size(30.dp)) {
                // Stylized card fan + crown
                drawRoundRect(
                    color = Color(0xFF28B463),
                    topLeft = Offset(3f, 5f),
                    size = Size(size.width * 0.55f, size.height * 0.72f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = ChampagneGold,
                    topLeft = Offset(3f, 5f),
                    size = Size(size.width * 0.55f, size.height * 0.72f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(1.8f)
                )
                drawRoundRect(
                    color = Color(0xFF198754),
                    topLeft = Offset(size.width * 0.34f, 2f),
                    size = Size(size.width * 0.55f, size.height * 0.75f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = ChampagneGold,
                    topLeft = Offset(size.width * 0.34f, 2f),
                    size = Size(size.width * 0.55f, size.height * 0.75f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(2f)
                )
                // Mini gold crown
                val cx = size.width * 0.61f
                val cy = size.height * 0.42f
                val crown = Path().apply {
                    moveTo(cx - 7f, cy + 4f)
                    lineTo(cx - 8f, cy - 4f)
                    lineTo(cx - 3f, cy)
                    lineTo(cx, cy - 6f)
                    lineTo(cx + 3f, cy)
                    lineTo(cx + 8f, cy - 4f)
                    lineTo(cx + 7f, cy + 4f)
                    close()
                }
                drawPath(crown, ChampagneGold)
            }
        }
        Surface(
            color = Color(0xCC06301D),
            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.offset(y = (-5).dp)
        ) {
            Text(
                text = "Collection",
                color = ChampagneGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
fun LudoArcadeLogo(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
    ) {
        // Glowing Crescent Moon behind LUDO
        Canvas(modifier = Modifier.size(120.dp, 100.dp)) {
            val cx = size.width * 0.52f
            val cy = size.height * 0.5f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x557CFFB2), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.65f
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(cx, cy)
            )
            // Crescent arc
            val outer = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = cx - 44.dp.toPx(),
                        top = cy - 44.dp.toPx(),
                        right = cx + 44.dp.toPx(),
                        bottom = cy + 44.dp.toPx()
                    )
                )
            }
            val inner = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = cx - 28.dp.toPx(),
                        top = cy - 40.dp.toPx(),
                        right = cx + 52.dp.toPx(),
                        bottom = cy + 40.dp.toPx()
                    )
                )
            }
            val crescent = Path().apply {
                op(outer, inner, androidx.compose.ui.graphics.PathOperation.Difference)
            }
            drawPath(
                path = crescent,
                brush = Brush.verticalGradient(listOf(Color(0xFFA8FFD0), Color(0xFF42E38C)))
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Subtle "123" royal pill
            Surface(
                color = Color(0xCC06331F),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                Text(
                    text = "123 EDITION",
                    color = ChampagneGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                )
            }

            // Multi-colored L U D O letters with dark shadow & white outline feel
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ArcadeLetter("L", Color(0xFFFF3B3B))
                ArcadeLetter("U", Color(0xFFFFD426))
                ArcadeLetter("D", Color(0xFF2CE058))
                ArcadeLetter("O", Color(0xFF24A8FF))
            }
        }
    }
}

@Composable
private fun ArcadeLetter(char: String, fillColor: Color) {
    Box(contentAlignment = Alignment.Center) {
        // Dark drop shadow
        Text(
            text = char,
            style = TextStyle(
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xAA042112)
            ),
            modifier = Modifier.offset(x = 2.dp, y = 4.dp)
        )
        // White outline halo
        Text(
            text = char,
            style = TextStyle(
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                drawStyle = Stroke(width = 10f, join = StrokeJoin.Round)
            )
        )
        // Vibrant letter fill
        Text(
            text = char,
            style = TextStyle(
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                color = fillColor
            )
        )
    }
}

@Composable
fun ArcadeModeCard(
    title: String,
    gradientStart: Color,
    gradientEnd: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 128.dp,
    titleSize: Int = 16,
    illustration: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .height(height)
            .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black, spotColor = Color.Black)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(gradientStart, gradientEnd)))
            .border(1.5.dp, borderColor.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        // Glossy top-half highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height * 0.45f)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
                    )
                )
        )

        // Illustration area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 26.dp, top = 6.dp, start = 6.dp, end = 6.dp),
            contentAlignment = Alignment.Center,
            content = illustration
        )

        // Bottom 3D bevel bar + Title
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0x28000000))
                .padding(vertical = 6.dp, horizontal = 6.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = titleSize.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun Dice24Illustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Mini perspective board
        drawMiniBoard(Offset(w * 0.12f, h * 0.58f), Size(w * 0.76f, h * 0.34f))
        // Green 3D Dice in center
        val diceSize = minOf(w, h) * 0.52f
        val dx = (w - diceSize) / 2f
        val dy = h * 0.10f
        drawRoundRect(
            color = Color(0x44000000),
            topLeft = Offset(dx + 3f, dy + 6f),
            size = Size(diceSize, diceSize),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF7BFF4D), Color(0xFF28A81E))),
            topLeft = Offset(dx, dy),
            size = Size(diceSize, diceSize),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = Color(0xAAFFFFFF),
            topLeft = Offset(dx, dy),
            size = Size(diceSize, diceSize),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(2f)
        )
        // Dice pips (5-pip face)
        val pipR = diceSize * 0.085f
        listOf(
            Offset(dx + diceSize * 0.28f, dy + diceSize * 0.28f),
            Offset(dx + diceSize * 0.72f, dy + diceSize * 0.28f),
            Offset(dx + diceSize * 0.50f, dy + diceSize * 0.50f),
            Offset(dx + diceSize * 0.28f, dy + diceSize * 0.72f),
            Offset(dx + diceSize * 0.72f, dy + diceSize * 0.72f)
        ).forEach { p -> drawCircle(Color.White, pipR, p) }

        // Gold coin left & Blue token right
        drawCircle(
            brush = Brush.radialGradient(listOf(ChampagneGold, BurnishedGold)),
            radius = minOf(w, h) * 0.14f,
            center = Offset(w * 0.22f, h * 0.56f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF74D6FF), Color(0xFF0072E6))),
            radius = minOf(w, h) * 0.15f,
            center = Offset(w * 0.78f, h * 0.62f)
        )
        drawCircle(Color.White.copy(alpha = 0.7f), minOf(w, h) * 0.15f, Offset(w * 0.78f, h * 0.62f), style = Stroke(2f))
    }
}

@Composable
fun TeamVsIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawMiniBoard(Offset(w * 0.10f, h * 0.58f), Size(w * 0.80f, h * 0.34f))
        // Back pawns (Blue & Red)
        drawPawn(Offset(w * 0.32f, h * 0.40f), h * 0.22f, Color(0xFF1F9BFF), Color(0xFF0A4DA6))
        drawPawn(Offset(w * 0.68f, h * 0.40f), h * 0.22f, Color(0xFFFF4D4D), Color(0xFFA61414))
        // Front pawns (Green & Yellow)
        drawPawn(Offset(w * 0.24f, h * 0.58f), h * 0.26f, Color(0xFF39E65B), Color(0xFF128029))
        drawPawn(Offset(w * 0.76f, h * 0.58f), h * 0.26f, Color(0xFFFFDE38), Color(0xFFC48600))
        // Center VS lightning burst
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF08A), Color(0xFFFF9800), Color.Transparent)),
            radius = minOf(w, h) * 0.24f,
            center = Offset(w * 0.5f, h * 0.42f)
        )
        drawCircle(
            brush = Brush.verticalGradient(listOf(ChampagneGold, Color(0xFFE66000))),
            radius = minOf(w, h) * 0.14f,
            center = Offset(w * 0.5f, h * 0.42f)
        )
    }
}

@Composable
fun TournamentTrophyIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawMiniBoard(Offset(w * 0.08f, h * 0.62f), Size(w * 0.84f, h * 0.30f))
        // Trophy Cup
        val cx = w * 0.5f
        val cupTop = h * 0.14f
        val cupW = w * 0.42f
        val cupH = h * 0.44f
        // Cup handles
        drawArc(
            color = ChampagneGold,
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - cupW * 0.72f, cupTop + 6f),
            size = Size(cupW * 0.36f, cupH * 0.55f),
            style = Stroke(4.5f, cap = StrokeCap.Round)
        )
        drawArc(
            color = ChampagneGold,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx + cupW * 0.36f, cupTop + 6f),
            size = Size(cupW * 0.36f, cupH * 0.55f),
            style = Stroke(4.5f, cap = StrokeCap.Round)
        )
        // Cup body
        val cupPath = Path().apply {
            moveTo(cx - cupW * 0.5f, cupTop)
            lineTo(cx + cupW * 0.5f, cupTop)
            lineTo(cx + cupW * 0.28f, cupTop + cupH * 0.75f)
            lineTo(cx - cupW * 0.28f, cupTop + cupH * 0.75f)
            close()
        }
        drawPath(cupPath, Brush.verticalGradient(listOf(Color(0xFFFFF3A1), BurnishedGold, Color(0xFFB36B00))))
        // Stem & base
        drawRect(BurnishedGold, Offset(cx - 5f, cupTop + cupH * 0.75f), Size(10f, cupH * 0.22f))
        drawRoundRect(
            color = Color(0xFF9E5A00),
            topLeft = Offset(cx - cupW * 0.34f, cupTop + cupH * 0.94f),
            size = Size(cupW * 0.68f, 10f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Colorful chips
        drawCircle(Color(0xFF24A8FF), 7f, Offset(w * 0.28f, h * 0.76f))
        drawCircle(Color(0xFFFF4242), 7f, Offset(w * 0.72f, h * 0.74f))
    }
}

@Composable
fun PrivateLocalIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Smartphone body
        drawRoundRect(
            color = Color(0xFF1F2A36),
            topLeft = Offset(w * 0.14f, h * 0.50f),
            size = Size(w * 0.72f, h * 0.38f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = Color(0xFFDDEEFF),
            topLeft = Offset(w * 0.18f, h * 0.54f),
            size = Size(w * 0.64f, h * 0.28f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // White Dice
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.40f, h * 0.34f),
            size = Size(w * 0.22f, w * 0.22f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawCircle(Color(0xFF222222), 2.5f, Offset(w * 0.46f, h * 0.42f))
        drawCircle(Color(0xFF222222), 2.5f, Offset(w * 0.56f, h * 0.48f))
        // Green & Yellow Pawns
        drawPawn(Offset(w * 0.32f, h * 0.52f), h * 0.28f, Color(0xFF39E65B), Color(0xFF128029))
        drawPawn(Offset(w * 0.68f, h * 0.54f), h * 0.30f, Color(0xFFFFDE38), Color(0xFFC48600))
    }
}

@Composable
fun VipCrownIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        // Red velvet cushion
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE62E3D), Color(0xFF8C0E18))),
            topLeft = Offset(w * 0.16f, h * 0.52f),
            size = Size(w * 0.68f, h * 0.34f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = ChampagneGold,
            topLeft = Offset(w * 0.16f, h * 0.52f),
            size = Size(w * 0.68f, h * 0.34f),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(2f)
        )
        // Golden Crown
        val crown = Path().apply {
            moveTo(cx - w * 0.24f, h * 0.54f)
            lineTo(cx - w * 0.28f, h * 0.24f)
            lineTo(cx - w * 0.10f, h * 0.38f)
            lineTo(cx, h * 0.16f)
            lineTo(cx + w * 0.10f, h * 0.38f)
            lineTo(cx + w * 0.28f, h * 0.24f)
            lineTo(cx + w * 0.24f, h * 0.54f)
            close()
        }
        drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFF4A3), BurnishedGold, Color(0xFFB86E00))))
        drawPath(crown, Color(0xAAFFFFFF), style = Stroke(1.6f))
        // Center sapphire jewel
        drawCircle(DiamondSapphire, 5.5f, Offset(cx, h * 0.42f))
        // Emerald & Ruby chips
        drawCircle(Color(0xFF2CE058), 7f, Offset(w * 0.28f, h * 0.78f))
        drawCircle(Color(0xFFFF4040), 7f, Offset(w * 0.72f, h * 0.78f))
    }
}

private fun DrawScope.drawMiniBoard(topLeft: Offset, boardSize: Size) {
    drawRoundRect(
        color = Color(0xFF5A3310),
        topLeft = Offset(topLeft.x, topLeft.y + 4f),
        size = boardSize,
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(0xFFFDF5E2),
        topLeft = topLeft,
        size = boardSize,
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Colored corner quadrants
    val qw = boardSize.width * 0.26f
    val qh = boardSize.height * 0.36f
    drawRoundRect(Color(0xFF28B463), Offset(topLeft.x + 4f, topLeft.y + 4f), Size(qw, qh), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFF5B82E), Offset(topLeft.x + boardSize.width - qw - 4f, topLeft.y + 4f), Size(qw, qh), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFF24A8FF), Offset(topLeft.x + 4f, topLeft.y + boardSize.height - qh - 4f), Size(qw, qh), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFE63946), Offset(topLeft.x + boardSize.width - qw - 4f, topLeft.y + boardSize.height - qh - 4f), Size(qw, qh), CornerRadius(4f, 4f))
}

private fun DrawScope.drawPawn(baseCenter: Offset, height: Float, topColor: Color, bottomColor: Color) {
    val r = height * 0.36f
    // Base cone
    val cone = Path().apply {
        moveTo(baseCenter.x - r * 1.05f, baseCenter.y + height * 0.25f)
        lineTo(baseCenter.x + r * 1.05f, baseCenter.y + height * 0.25f)
        lineTo(baseCenter.x + r * 0.35f, baseCenter.y - height * 0.45f)
        lineTo(baseCenter.x - r * 0.35f, baseCenter.y - height * 0.45f)
        close()
    }
    drawPath(cone, Brush.verticalGradient(listOf(topColor, bottomColor)))
    // Base rim
    drawOval(
        color = bottomColor,
        topLeft = Offset(baseCenter.x - r * 1.1f, baseCenter.y + height * 0.14f),
        size = Size(r * 2.2f, height * 0.22f)
    )
    // Head sphere
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), topColor, bottomColor)),
        radius = r * 0.72f,
        center = Offset(baseCenter.x, baseCenter.y - height * 0.52f)
    )
}