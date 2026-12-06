package com.example.ui.game

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntSize
import com.example.engine.TableSurface
import com.example.ui.theme.CarraraBase
import com.example.ui.theme.CarraraVeinDark
import com.example.ui.theme.CarraraVeinSoft
import com.example.ui.theme.EmeraldFeltBase
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.EmeraldFeltLight
import com.example.ui.theme.WalnutBase
import com.example.ui.theme.WalnutGrainDark
import com.example.ui.theme.WalnutGrainLight
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates and caches procedural physical tabletop textures (Walnut Burl wood grain,
 * Emerald Baize felt weave, and Carrara Marble veining) rendered full-bleed behind the game.
 */
@Composable
fun TableSurfaceBackdrop(
    surface: TableSurface,
    modifier: Modifier = Modifier
) {
    val tileBitmap: ImageBitmap = remember(surface) {
        buildProceduralTile(surface)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Tile texture seamlessly across viewport
        val tileW = tileBitmap.width
        val tileH = tileBitmap.height
        var y = 0
        while (y < size.height.toInt() + tileH) {
            var x = 0
            while (x < size.width.toInt() + tileW) {
                drawImage(
                    image = tileBitmap,
                    dstOffset = androidx.compose.ui.unit.IntOffset(x, y),
                    dstSize = IntSize(tileW, tileH)
                )
                x += tileW
            }
            y += tileH
        }

        // Studio overhead softbox lighting & warm perimeter vignette for 3D depth
        val center = Offset(size.width * 0.5f, size.height * 0.36f)
        val spotlightRadius = maxOf(size.width, size.height) * 0.85f
        val vignetteColor = when (surface) {
            TableSurface.WALNUT -> Color(0xCC0A0501)
            TableSurface.EMERALD_FELT -> Color(0xCC02110B)
            TableSurface.IVORY_MARBLE -> Color(0xAA261D12)
        }
        val highlightColor = when (surface) {
            TableSurface.WALNUT -> Color(0x28F3D06B)
            TableSurface.EMERALD_FELT -> Color(0x2253E69A)
            TableSurface.IVORY_MARBLE -> Color(0x38FFFFFF)
        }

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(highlightColor, Color.Transparent, vignetteColor),
                center = center,
                radius = spotlightRadius
            )
        )
    }
}

private fun buildProceduralTile(surface: TableSurface): ImageBitmap {
    val size = 320
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val rng = Random(surface.ordinal * 919 + 42)

    when (surface) {
        TableSurface.WALNUT -> {
            canvas.drawColor(WalnutBase.toArgb())
            // Organic flowing hardwood grain waves
            for (row in 0 until size step 2) {
                val wave = sin(row * 0.045) * 14.0 + sin(row * 0.11) * 5.0
                val shade = if ((row / 4) % 3 == 0) WalnutGrainDark else WalnutGrainLight
                paint.color = shade.copy(alpha = 0.28f + rng.nextFloat() * 0.18f).toArgb()
                paint.strokeWidth = (1.2f + rng.nextFloat() * 1.4f)
                canvas.drawLine(0f, row.toFloat(), size.toFloat(), (row + wave).toFloat(), paint)
            }
            // Fine wood pores
            paint.strokeWidth = 1f
            for (i in 0 until 450) {
                val px = rng.nextFloat() * size
                val py = rng.nextFloat() * size
                val len = 6f + rng.nextFloat() * 22f
                paint.color = WalnutGrainDark.copy(alpha = 0.34f).toArgb()
                canvas.drawLine(px, py, px + len, py + 0.5f, paint)
            }
        }

        TableSurface.EMERALD_FELT -> {
            canvas.drawColor(EmeraldFeltBase.toArgb())
            // Woven wool baize micro-fibers
            paint.strokeWidth = 1f
            for (i in 0 until 1800) {
                val px = rng.nextFloat() * size
                val py = rng.nextFloat() * size
                val angle = rng.nextFloat() * 3.14f
                val dx = kotlin.math.cos(angle.toDouble()).toFloat() * 4f
                val dy = kotlin.math.sin(angle.toDouble()).toFloat() * 4f
                paint.color = (if (i % 2 == 0) EmeraldFeltLight else EmeraldFeltDark)
                    .copy(alpha = 0.24f)
                    .toArgb()
                canvas.drawLine(px, py, px + dx, py + dy, paint)
            }
        }

        TableSurface.IVORY_MARBLE -> {
            // Subtle warm mineral base tinted darkly enough around edges by vignette
            canvas.drawColor(CarraraBase.toArgb())
            // Soft cloudy mineral washes
            for (i in 0 until 18) {
                paint.color = CarraraVeinSoft.copy(alpha = 0.22f).toArgb()
                canvas.drawCircle(
                    rng.nextFloat() * size,
                    rng.nextFloat() * size,
                    24f + rng.nextFloat() * 46f,
                    paint
                )
            }
            // Diagonal crystalline marble veins
            paint.style = Paint.Style.STROKE
            for (v in 0 until 9) {
                var cx = rng.nextFloat() * size
                var cy = 0f
                paint.strokeWidth = 0.9f + rng.nextFloat() * 1.6f
                paint.color = CarraraVeinDark.copy(alpha = 0.35f).toArgb()
                while (cy < size) {
                    val nx = cx + (rng.nextFloat() - 0.38f) * 18f
                    val ny = cy + 14f + rng.nextFloat() * 12f
                    canvas.drawLine(cx, cy, nx, ny, paint)
                    cx = nx
                    cy = ny
                }
            }
        }
    }

    return bmp.asImageBitmap()
}

/**
 * Vibrant Emerald Arcade backdrop with radial spotlight and subtle diamond lattice
 * for the Home Lobby and main navigation shell.
 */
@Composable
fun ArcadeEmeraldBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        // Base deep-to-mid vertical emerald gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    com.example.ui.theme.ArcadeEmeraldTop,
                    com.example.ui.theme.ArcadeEmeraldMid,
                    com.example.ui.theme.ArcadeEmeraldDeep
                )
            )
        )

        // Subtle diagonal diamond lattice pattern
        val step = 56f
        val lineColor = Color(0x10FFFFFF)
        var x = -size.height
        while (x < size.width + size.height) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x + size.height, size.height),
                strokeWidth = 1.2f
            )
            drawLine(
                color = lineColor,
                start = Offset(x + size.height, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.2f
            )
            x += step
        }

        // Top-center emerald aura spotlight behind the LUDO logo
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x4545F096),
                    Color(0x1825C470),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.25f),
                radius = maxOf(size.width, size.height) * 0.55f
            )
        )

        // Bottom emerald glow above the navigation bar
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x302EE070),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.92f),
                radius = size.width * 0.75f
            )
        )
    }
}
