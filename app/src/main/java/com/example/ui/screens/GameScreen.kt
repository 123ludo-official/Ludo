package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoMode
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProfile
import com.example.engine.CosmeticCatalog
import com.example.engine.GameVariant
import com.example.engine.LudoState
import com.example.engine.MagicToolType
import com.example.engine.MatchType
import com.example.engine.TableSurface
import com.example.engine.TurnPhase
import com.example.engine.VoiceEffect
import com.example.ui.BoardBurst
import com.example.ui.PawnHopAnim
import com.example.ui.VictorySummary
import com.example.ui.components.CurrencyPill
import com.example.ui.components.InMatchVoiceBar
import com.example.ui.game.InteractiveDice3D
import com.example.ui.game.LudoBoardCanvas
import com.example.ui.game.TableSurfaceBackdrop
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedOak
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerRuby
import com.example.ui.theme.DiamondSapphire
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand

@Composable
fun GameScreen(
    state: LudoState,
    profile: PlayerProfile,
    hopAnim: PawnHopAnim?,
    diceRollSeq: Int,
    boardShakeSeq: Int,
    burst: BoardBurst?,
    elapsedSec: Int,
    turnProgress: Float,
    undoSecondsLeft: Int,
    autoPlay: Boolean,
    victorySummary: VictorySummary?,
    isMicLive: Boolean,
    micLevel: Float,
    activeEffect: VoiceEffect,
    latestReaction: Pair<String, Int>?,
    onRollDice: () -> Unit,
    onSelectQueueRoll: (Int) -> Unit,
    onTapPawn: (Int, Int) -> Unit,
    onUndoDice: () -> Unit,
    onUseMagicTool: (MagicToolType) -> Unit,
    onToggleAutoPlay: () -> Unit,
    onToggleMic: (Boolean) -> Unit,
    onSelectEffect: (VoiceEffect) -> Unit,
    onSendReaction: (String) -> Unit,
    onMicPermissionDenied: () -> Unit,
    onCycleSurface: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleMusic: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit,
    onRematch: () -> Unit,
    onExitToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLeaveDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (victorySummary != null) {
            onExitToLobby()
        } else {
            showLeaveDialog = true
        }
    }

    val surface = TableSurface.fromKey(profile.tableSurface)
    val boardTheme = CosmeticCatalog.themeById(profile.equippedTheme)
    val diceSkin = CosmeticCatalog.diceById(profile.equippedDice)
    val tokenSkin = CosmeticCatalog.tokenById(profile.equippedToken)

    Box(modifier = modifier.fillMaxSize()) {
        TableSurfaceBackdrop(surface = surface)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility & Wallet Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { showLeaveDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(EspressoCard.copy(alpha = 0.85f))
                            .testTag("game_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.game_back_cd),
                            tint = WarmIvory
                        )
                    }
                    Surface(
                        color = EspressoCard.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, LeatherBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = buildString {
                                append(state.variant.label.uppercase())
                                if (state.matchType == MatchType.TEAM_2V2) append(" • 2v2")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurrencyPill(isGems = false, amount = profile.coins)
                    CurrencyPill(isGems = true, amount = profile.gems)
                    IconButton(
                        onClick = onOpenRules,
                        modifier = Modifier.size(44.dp).testTag("game_rules_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = stringResource(R.string.game_rules_cd),
                            tint = ChampagneGold
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(44.dp).testTag("game_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.game_settings_cd),
                            tint = WarmIvory
                        )
                    }
                }
            }

            // Live Tabletop Telemetry Bar
            Surface(
                color = EspressoSurface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, LeatherBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val mins = elapsedSec / 60
                    val secs = elapsedSec % 60
                    Text(
                        text = "%02d:%02d  •  Rolls %d  •  Hits %d".format(mins, secs, state.rollCount, state.totalHumanCaptures),
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmSand
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onCycleSurface,
                            modifier = Modifier.size(38.dp).testTag("telemetry_surface_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Layers,
                                contentDescription = stringResource(R.string.game_surface_cd),
                                tint = ChampagneGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onToggleHaptics,
                            modifier = Modifier.size(38.dp).testTag("telemetry_haptics_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Vibration,
                                contentDescription = stringResource(R.string.game_haptics_cd),
                                tint = if (profile.hapticsEnabled) ChampagneGold else WarmSand.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onToggleMusic,
                            modifier = Modifier.size(38.dp).testTag("telemetry_music_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MusicNote,
                                contentDescription = stringResource(R.string.game_music_cd),
                                tint = if (profile.musicEnabled) ChampagneGold else WarmSand.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Opponent / Active Seat Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.activeSeats.forEach { seat ->
                    val isTurn = seat == state.activeSeat && state.phase != TurnPhase.GAME_OVER
                    val seatColor = boardTheme.seatColors[seat]
                    val finishedCount = state.positions[seat].count { it == 56 }
                    val shielded = seat in state.shieldedSeats
                    Surface(
                        color = if (isTurn) BurnishedOak.copy(alpha = 0.94f) else EspressoCard.copy(alpha = 0.80f),
                        border = BorderStroke(
                            width = if (isTurn) 1.6.dp else 1.dp,
                            color = if (shielded) DiamondSapphire else if (isTurn) ChampagneGold else LeatherBorder
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(seatColor)
                                        .border(1.dp, ChampagneGold, CircleShape)
                                )
                                Text(
                                    text = state.seatNames[seat] ?: "S${seat + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isTurn) ChampagneGold else WarmIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (shielded) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = "Protected",
                                        tint = DiamondSapphire,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text(
                                text = "$finishedCount/${if (state.variant == GameVariant.QUICK) 1 else 4} • ${state.killsBySeat[seat]}H",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSand
                            )
                            if (isTurn && state.isHumanTurn) {
                                Spacer(modifier = Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { turnProgress.coerceIn(0f, 1f) },
                                    color = ChampagneGold,
                                    trackColor = WalnutDark,
                                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
                                )
                            }
                        }
                    }
                }
            }

            // Centerpiece 60fps Ludo Board
            LudoBoardCanvas(
                state = state,
                theme = boardTheme,
                tokenSkin = tokenSkin,
                hopAnim = hopAnim,
                shakeSeq = boardShakeSeq,
                burst = burst,
                onPawnTapped = onTapPawn,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 480.dp)
            )

            // In-Match Voice Chat & 3D Reactions Bar
            InMatchVoiceBar(
                isMicLive = isMicLive,
                micLevel = micLevel,
                activeEffect = activeEffect,
                latestReaction = latestReaction,
                onToggleMic = onToggleMic,
                onSelectEffect = onSelectEffect,
                onSendReaction = onSendReaction,
                onPermissionDenied = onMicPermissionDenied,
                modifier = Modifier.widthIn(max = 620.dp)
            )

            // Magic Tools Row + Banked Queue + Status
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp)
            ) {
                val canMagic = state.isHumanTurn && state.phase == TurnPhase.ROLL && !autoPlay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val luckyReady = canMagic && state.luckySixLeft > 0 && state.forcedNextRoll != 6 && profile.coins >= MagicToolType.LUCKY_SIX.costCoins
                    Surface(
                        color = if (state.forcedNextRoll == 6) BurnishedGold else EspressoCard,
                        border = BorderStroke(1.dp, if (luckyReady) ChampagneGold else LeatherBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clickable(enabled = luckyReady) { onUseMagicTool(MagicToolType.LUCKY_SIX) }
                            .testTag("tool_lucky_six_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = if (state.forcedNextRoll == 6) WalnutDark else ChampagneGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(
                                text = "${stringResource(R.string.tool_lucky_six)} (${state.luckySixLeft})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.forcedNextRoll == 6) WalnutDark else if (luckyReady) WarmIvory else WarmSand.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    val isShielded = state.activeSeat in state.shieldedSeats
                    val shieldReady = canMagic && state.shieldLeft > 0 && !isShielded && profile.coins >= MagicToolType.SANCTUARY_SHIELD.costCoins
                    Surface(
                        color = if (isShielded) DiamondSapphire else EspressoCard,
                        border = BorderStroke(1.dp, if (shieldReady || isShielded) DiamondSapphire else LeatherBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clickable(enabled = shieldReady) { onUseMagicTool(MagicToolType.SANCTUARY_SHIELD) }
                            .testTag("tool_shield_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = if (isShielded) WalnutDark else DiamondSapphire,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(
                                text = "${stringResource(R.string.tool_shield)} (${state.shieldLeft})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isShielded) WalnutDark else if (shieldReady) WarmIvory else WarmSand.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                val activeQueue = if (state.pendingRolls.isNotEmpty()) state.pendingRolls else state.bankedSixes
                if (activeQueue.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        activeQueue.forEachIndexed { idx, value ->
                            val isSelected = state.pendingRolls.isNotEmpty() && idx == state.selectedRollIndex
                            Surface(
                                color = if (isSelected) BurnishedGold else EspressoCard,
                                border = BorderStroke(1.dp, ChampagneGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .size(width = 44.dp, height = 34.dp)
                                    .testTag("queue_roll_$idx")
                                    .clickable(enabled = state.phase == TurnPhase.PICK_PAWN && state.isHumanTurn) {
                                        onSelectQueueRoll(idx)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = value.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) WalnutDark else ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = state.statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom Control Dock: Auto-Play | 3D Die | Tactical Undo
            Surface(
                color = EspressoSurface.copy(alpha = 0.92f),
                border = BorderStroke(1.2.dp, BurnishedGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onToggleAutoPlay,
                        border = BorderStroke(1.dp, if (autoPlay) ChampagneGold else LeatherBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (autoPlay) BurnishedOak else Color.Transparent,
                            contentColor = if (autoPlay) ChampagneGold else WarmSand
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("auto_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoMode,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                            text = if (autoPlay) stringResource(R.string.game_auto_on) else stringResource(R.string.game_auto_off),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    InteractiveDice3D(
                        value = state.lastDie,
                        skin = diceSkin,
                        isRolling = state.phase == TurnPhase.ROLLING,
                        isReadyToRoll = state.phase == TurnPhase.ROLL && state.isHumanTurn && !autoPlay,
                        rollSeq = diceRollSeq,
                        onClick = onRollDice,
                        size = 62.dp
                    )

                    val undoReady = state.undoAvailable && undoSecondsLeft > 0 && state.undoLeft > 0 && profile.gems >= 2
                    Button(
                        onClick = onUndoDice,
                        enabled = undoReady,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DiamondSapphire,
                            contentColor = WalnutDark,
                            disabledContainerColor = EspressoCard,
                            disabledContentColor = WarmSand.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("undo_dice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = if (undoReady) "${undoSecondsLeft}s • 2 Gems" else "Undo (${state.undoLeft})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Victory Podium Overlay
        if (victorySummary != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB0A0502)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = EspressoSurface),
                    border = BorderStroke(2.dp, ChampagneGold),
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .widthIn(max = 420.dp)
                        .testTag("victory_podium_card")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EmojiEvents,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = if (victorySummary.humanWon) stringResource(R.string.victory_title) else stringResource(R.string.defeat_title),
                            style = MaterialTheme.typography.displayLarge,
                            color = ChampagneGold
                        )
                        Text(
                            text = "${victorySummary.winnerName} ${stringResource(R.string.victory_winner_suffix)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvory,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            color = EspressoCard,
                            border = BorderStroke(1.dp, LeatherBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatPair("Turns", victorySummary.turns.toString())
                                StatPair("Rolls", victorySummary.rolls.toString())
                                StatPair("Captures", victorySummary.captures.toString())
                                StatPair("Coins", "+${victorySummary.coinsEarned}")
                                StatPair("EXP", "+${victorySummary.xpEarned}")
                            }
                        }

                        Button(
                            onClick = onRematch,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSeat, contentColor = WarmIvory),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("victory_rematch_btn")
                        ) {
                            Text(text = stringResource(R.string.victory_rematch), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onExitToLobby,
                            border = BorderStroke(1.dp, BurnishedGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("victory_lobby_btn")
                        ) {
                            Text(text = stringResource(R.string.victory_lobby), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            containerColor = EspressoSurface,
            titleContentColor = ChampagneGold,
            textContentColor = WarmIvory,
            title = { Text(text = stringResource(R.string.leave_match_title)) },
            text = { Text(text = stringResource(R.string.leave_match_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveDialog = false
                        onExitToLobby()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRuby, contentColor = WarmIvory),
                    modifier = Modifier.testTag("confirm_leave_match")
                ) {
                    Text(stringResource(R.string.leave_match_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLeaveDialog = false },
                    modifier = Modifier.testTag("cancel_leave_match")
                ) {
                    Text(stringResource(R.string.leave_match_stay), color = ChampagneGold)
                }
            }
        )
    }
}

@Composable
private fun StatPair(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = WarmSand)
    }
}
