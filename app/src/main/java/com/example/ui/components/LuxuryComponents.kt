package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.PlayerProfile
import com.example.engine.TableSurface
import com.example.ui.theme.AmethystSeat
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedOak
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSeat
import com.example.ui.theme.DiamondSapphire
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.SaffronSeat
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun formatCompactCount(n: Int): String = NumberFormat.getNumberInstance(Locale.US).format(n)

@Composable
fun CurrencyPill(
    isGems: Boolean,
    amount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = EspressoCard.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, if (isGems) DiamondSapphire.copy(alpha = 0.45f) else BurnishedGold.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = if (isGems) Icons.Outlined.Diamond else Icons.Outlined.MonetizationOn,
                contentDescription = if (isGems) "Diamonds" else "Coins",
                tint = if (isGems) DiamondSapphire else ChampagneGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = formatCompactCount(amount),
                style = MaterialTheme.typography.labelMedium,
                color = WarmIvory,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AvatarCrest(
    avatarId: Int,
    size: Dp = 44.dp,
    borderColor: Color = BurnishedGold,
    modifier: Modifier = Modifier
) {
    val palette = when (avatarId % 8) {
        0 -> CrimsonSeat to ChampagneGold
        1 -> EmeraldSeat to ChampagneGold
        2 -> AmethystSeat to WarmIvory
        3 -> SaffronSeat to WalnutDark
        4 -> Color(0xFF1565C0) to WarmIvory
        5 -> Color(0xFF6A1B9A) to ChampagneGold
        6 -> Color(0xFF00695C) to ChampagneGold
        else -> Color(0xFF4E342E) to ChampagneGold
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(palette.first, WalnutDark)))
            .border(2.dp, borderColor, CircleShape)
    ) {
        Canvas(modifier = Modifier.size(size * 0.64f)) {
            val r = this.size.minDimension * 0.44f
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val sides = when (avatarId % 4) {
                0 -> 6
                1 -> 4
                2 -> 8
                else -> 5
            }
            val path = Path()
            for (i in 0 until sides) {
                val ang = (-90.0 + i * (360.0 / sides)) * PI / 180.0
                val pt = Offset(c.x + (cos(ang) * r).toFloat(), c.y + (sin(ang) * r).toFloat())
                if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            path.close()
            drawPath(path, color = palette.second.copy(alpha = 0.22f))
            drawPath(path, color = palette.second, style = Stroke(width = 2.4f))
            drawCircle(color = palette.second, radius = r * 0.28f, center = c)
        }
    }
}

@Composable
fun SettingsDialog(
    profile: PlayerProfile,
    onDismiss: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSelectSurface: (TableSurface) -> Unit,
    onSaveBotSettings: (botSpeedMs: Int, smartBot: Boolean, undoEnabled: Boolean) -> Unit
) {
    BackHandler(onBack = onDismiss)
    var botSpeed by remember(profile.botSpeedMs) { mutableFloatStateOf(profile.botSpeedMs.toFloat()) }
    var smartBot by remember(profile.smartBot) { mutableStateOf(profile.smartBot) }
    var undoEnabled by remember(profile.undoEnabled) { mutableStateOf(profile.undoEnabled) }
    val activeSurface = TableSurface.fromKey(profile.tableSurface)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface),
            border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("settings_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.close_cd),
                            tint = WarmSand
                        )
                    }
                }

                HorizontalDivider(color = LeatherBorder)

                SettingToggleRow(
                    label = stringResource(R.string.settings_sfx),
                    checked = profile.soundEnabled,
                    tag = "toggle_sfx",
                    onToggle = onToggleSound
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_music),
                    checked = profile.musicEnabled,
                    tag = "toggle_music",
                    onToggle = onToggleMusic
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_haptics),
                    checked = profile.hapticsEnabled,
                    tag = "toggle_haptics",
                    onToggle = onToggleHaptics
                )

                HorizontalDivider(color = LeatherBorder)

                Text(
                    text = stringResource(R.string.lobby_surface_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TableSurface.entries.forEach { surf ->
                        val selected = surf == activeSurface
                        Surface(
                            color = if (selected) BurnishedOak else EspressoCard,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) ChampagneGold else LeatherBorder
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("setting_surface_${surf.key}")
                                .clickable { onSelectSurface(surf) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                Text(
                                    text = surf.label.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ChampagneGold else WarmSand,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = LeatherBorder)

                SettingToggleRow(
                    label = stringResource(R.string.settings_smart_bot),
                    checked = smartBot,
                    tag = "toggle_smart_bot",
                    onToggle = {
                        smartBot = !smartBot
                        onSaveBotSettings(botSpeed.toInt(), smartBot, undoEnabled)
                    }
                )
                SettingToggleRow(
                    label = stringResource(R.string.settings_undo_toggle),
                    checked = undoEnabled,
                    tag = "toggle_undo_setting",
                    onToggle = {
                        undoEnabled = !undoEnabled
                        onSaveBotSettings(botSpeed.toInt(), smartBot, undoEnabled)
                    }
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.settings_bot_speed),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmIvory
                        )
                        Text(
                            text = "${botSpeed.toInt()} ms",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                    }
                    Slider(
                        value = botSpeed,
                        onValueChange = { botSpeed = it },
                        onValueChangeFinished = {
                            onSaveBotSettings(botSpeed.toInt(), smartBot, undoEnabled)
                        },
                        valueRange = 200f..1100f,
                        colors = SliderDefaults.colors(
                            thumbColor = ChampagneGold,
                            activeTrackColor = BurnishedGold,
                            inactiveTrackColor = LeatherBorder
                        )
                    )
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = WalnutDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(text = stringResource(R.string.close_cd), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    tag: String,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onToggle() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = WarmIvory,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = WalnutDark,
                checkedTrackColor = ChampagneGold,
                uncheckedThumbColor = WarmSand,
                uncheckedTrackColor = BurnishedOak
            )
        )
    }
}
