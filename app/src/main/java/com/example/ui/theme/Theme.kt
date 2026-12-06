package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalDarkColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = ArcadeEmeraldDeep,
    primaryContainer = BurnishedOak,
    onPrimaryContainer = ChampagneGold,
    secondary = EmeraldSeatGlow,
    onSecondary = ArcadeEmeraldDeep,
    secondaryContainer = EmeraldFeltBase,
    onSecondaryContainer = WarmIvory,
    tertiary = DiamondSapphire,
    onTertiary = EspressoAbyss,
    background = ArcadeEmeraldDeep,
    onBackground = WarmIvory,
    surface = ArcadeEmeraldNav,
    onSurface = WarmIvory,
    surfaceVariant = EspressoCard,
    onSurfaceVariant = WarmSand,
    outline = LeatherBorder,
    outlineVariant = AntiqueBrass,
    error = DangerRuby,
    onError = WarmIvory
)

private val RoyalShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LudoRoyalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoyalDarkColorScheme,
        typography = LudoTypography,
        shapes = RoyalShapes,
        content = content
    )
}
