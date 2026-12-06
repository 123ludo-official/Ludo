package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddReaction
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.engine.ReactionCatalog
import com.example.engine.VoiceEffect
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedOak
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand

@Composable
fun InMatchVoiceBar(
    isMicLive: Boolean,
    micLevel: Float,
    activeEffect: VoiceEffect,
    latestReaction: Pair<String, Int>?,
    onToggleMic: (Boolean) -> Unit,
    onSelectEffect: (VoiceEffect) -> Unit,
    onSendReaction: (String) -> Unit,
    onPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showEffectsMenu by remember { mutableStateOf(false) }
    var showReactionSheet by remember { mutableStateOf(false) }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleMic(true) else onPermissionDenied()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AnimatedVisibility(
            visible = latestReaction != null,
            enter = scaleIn(initialScale = 0.4f) + fadeIn(),
            exit = scaleOut(targetScale = 0.5f) + fadeOut(),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            val reactionId = latestReaction?.first ?: "wink"
            val label = ReactionCatalog.byId(reactionId)?.label ?: ""
            Surface(
                color = BurnishedOak.copy(alpha = 0.95f),
                border = BorderStroke(1.2.dp, ChampagneGold),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    ReactionEmojiArt(reactionId = reactionId, size = 34.dp, animate = true)
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Surface(
            color = EspressoSurface.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        if (isMicLive) {
                            onToggleMic(false)
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onToggleMic(true)
                            } else {
                                permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isMicLive) EmeraldSeat else EspressoCard)
                        .testTag("inmatch_mic_btn")
                ) {
                    Icon(
                        imageVector = if (isMicLive) Icons.Filled.Mic else Icons.Filled.MicOff,
                        contentDescription = if (isMicLive) stringResource(R.string.voice_mic_on) else stringResource(R.string.voice_mic_off),
                        tint = if (isMicLive) WarmIvory else WarmSand,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Voice Effect Picker
                Box {
                    Surface(
                        color = EspressoCard,
                        border = BorderStroke(1.dp, if (activeEffect != VoiceEffect.NATURAL) ChampagneGold else LeatherBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .clickable { showEffectsMenu = true }
                            .testTag("inmatch_fx_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (isMicLive) Icons.Filled.GraphicEq else Icons.Outlined.AutoAwesome,
                                contentDescription = "Voice FX",
                                tint = ChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = activeEffect.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmIvory
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showEffectsMenu,
                        onDismissRequest = { showEffectsMenu = false },
                        containerColor = EspressoSurface
                    ) {
                        VoiceEffect.entries.forEach { fx ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = fx.label,
                                        color = if (fx == activeEffect) ChampagneGold else WarmIvory,
                                        fontWeight = if (fx == activeEffect) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    showEffectsMenu = false
                                    onSelectEffect(fx)
                                }
                            )
                        }
                    }
                }

                if (isMicLive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        listOf(0.4f, 0.85f, 1.0f, 0.7f).forEach { scale ->
                            val barH = (6f + micLevel * 16f * scale).coerceIn(6f, 22f)
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(barH.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (micLevel > 0.1f) EmeraldSeat else BurnishedGold.copy(alpha = 0.5f))
                            )
                        }
                    }
                }

                // Quick 3D Animated Emoji strip + Full Picker button
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReactionCatalog.quickInMatchIds.forEachIndexed { idx, id ->
                        Surface(
                            color = EspressoCard,
                            border = BorderStroke(1.dp, LeatherBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { onSendReaction(id) }
                                .testTag("reaction_quick_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ReactionEmojiArt(reactionId = id, size = 28.dp, animate = false)
                            }
                        }
                    }
                }

                IconButton(
                    onClick = { showReactionSheet = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(EspressoCard)
                        .testTag("inmatch_emoji_sheet_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddReaction,
                        contentDescription = "All Reactions",
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showReactionSheet) {
        ReactionPickerSheet(
            onSelect = { emoji -> onSendReaction(emoji.id) },
            onDismiss = { showReactionSheet = false }
        )
    }
}
