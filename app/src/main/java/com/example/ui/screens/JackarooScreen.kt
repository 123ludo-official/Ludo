package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.engine.CardRank
import com.example.engine.CosmeticCatalog
import com.example.engine.JackarooActionOption
import com.example.engine.JackarooEngine
import com.example.engine.JackarooMoveKind
import com.example.engine.JackarooState
import com.example.engine.PlayingCard
import com.example.engine.TableSurface
import com.example.engine.VoiceEffect
import com.example.ui.JackarooVictorySummary
import com.example.ui.components.CurrencyPill
import com.example.ui.components.InMatchVoiceBar
import com.example.ui.game.JackarooBoardCanvas
import com.example.ui.game.TableSurfaceBackdrop
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedOak
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerRuby
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand

@Composable
fun JackarooScreen(
    state: JackarooState,
    profile: PlayerProfile,
    elapsedSec: Int,
    victorySummary: JackarooVictorySummary?,
    isMicLive: Boolean,
    micLevel: Float,
    activeEffect: VoiceEffect,
    latestReaction: Pair<String, Int>?,
    onSelectCard: (Int) -> Unit,
    onExecuteOption: (JackarooActionOption) -> Unit,
    onTapMarble: (seat: Int, marbleIndex: Int) -> Unit,
    onBurnSelectedCard: () -> Unit,
    onToggleMic: (Boolean) -> Unit,
    onSelectEffect: (VoiceEffect) -> Unit,
    onSendReaction: (String) -> Unit,
    onMicPermissionDenied: () -> Unit,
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
    val targetHome = JackarooEngine.targetFinishCount(state.mode)

    val t1Home = state.positions[3].count { it >= 68 } + state.positions[1].count { it >= 68 }
    val t2Home = state.positions[0].count { it >= 68 } + state.positions[2].count { it >= 68 }

    Box(modifier = modifier.fillMaxSize()) {
        TableSurfaceBackdrop(surface = surface)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { showLeaveDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(EspressoCard.copy(alpha = 0.85f))
                            .testTag("jackaroo_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.game_back_cd),
                            tint = WarmIvory
                        )
                    }
                    Surface(
                        color = EspressoCard.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "JACKAROO • ${state.mode.label.substringBefore(" ").uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CurrencyPill(isGems = false, amount = profile.coins)
                    CurrencyPill(isGems = true, amount = profile.gems)
                }
            }

            // Team Scoreboard Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val t1Active = state.activeSeat == 3 || state.activeSeat == 1
                Surface(
                    color = if (t1Active) BurnishedOak.copy(alpha = 0.94f) else EspressoCard.copy(alpha = 0.82f),
                    border = BorderStroke(if (t1Active) 1.5.dp else 1.dp, if (t1Active) ChampagneGold else LeatherBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(
                            text = "Team 1 (You & Partner)",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$t1Home / ${targetHome * 2} Home  •  ${if (state.activeSeat == 3) "Your Turn" else if (state.activeSeat == 1) "Partner" else "Wait"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSand
                        )
                    }
                }

                val t2Active = state.activeSeat == 0 || state.activeSeat == 2
                Surface(
                    color = if (t2Active) BurnishedOak.copy(alpha = 0.94f) else EspressoCard.copy(alpha = 0.82f),
                    border = BorderStroke(if (t2Active) 1.5.dp else 1.dp, if (t2Active) ChampagneGold else LeatherBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(
                            text = "Team 2 (Tariq & Elena)",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val mins = elapsedSec / 60
                        val secs = elapsedSec % 60
                        Text(
                            text = "$t2Home / ${targetHome * 2} Home  •  %02d:%02d".format(mins, secs),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSand
                        )
                    }
                }
            }

            // Centerpiece 68-Hole Jackaroo Board
            JackarooBoardCanvas(
                state = state,
                theme = boardTheme,
                onMarbleTapped = onTapMarble,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 460.dp)
            )

            // In-Match Voice Chat + 3D Reactions Bar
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

            // Status Message + Legal Action Pills
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = state.statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (state.isHumanTurn && state.selectedCardIndex != null && !state.isGameOver) {
                    if (state.availableOptions.isEmpty()) {
                        Button(
                            onClick = onBurnSelectedCard,
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRuby, contentColor = WarmIvory),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp).testTag("jackaroo_burn_btn")
                        ) {
                            Text(
                                text = stringResource(R.string.jackaroo_burn_card),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.availableOptions.forEachIndexed { idx, opt ->
                                Surface(
                                    color = if (opt.kind == JackarooMoveKind.ENTER || opt.kind == JackarooMoveKind.SWAP) {
                                        BurnishedGold
                                    } else {
                                        EmeraldSeat
                                    },
                                    border = BorderStroke(1.dp, ChampagneGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(42.dp)
                                        .clickable { onExecuteOption(opt) }
                                        .testTag("jackaroo_opt_$idx")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = opt.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (opt.kind == JackarooMoveKind.ENTER || opt.kind == JackarooMoveKind.SWAP) {
                                                WalnutDark
                                            } else {
                                                WarmIvory
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Human Playing Cards Hand
            Surface(
                color = EspressoSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.2.dp, BurnishedGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val hand = state.hands[3]
                    if (hand.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Style, contentDescription = null, tint = ChampagneGold)
                            Text("Waiting for next deal…", color = WarmSand, style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        hand.forEachIndexed { idx, card ->
                            val selected = state.selectedCardIndex == idx
                            JackarooCardTile(
                                card = card,
                                selected = selected,
                                enabled = state.isHumanTurn && !state.isGameOver,
                                onClick = { onSelectCard(idx) },
                                modifier = Modifier.testTag("jackaroo_card_$idx")
                            )
                        }
                    }
                }
            }
        }

        // Jackaroo Victory Overlay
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
                        .testTag("jackaroo_victory_card")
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
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            text = if (victorySummary.humanWon) stringResource(R.string.victory_title) else stringResource(R.string.defeat_title),
                            style = MaterialTheme.typography.displayLarge,
                            color = ChampagneGold
                        )
                        Text(
                            text = "${victorySummary.winnerName} Wins Jackaroo",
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
                                JackStat("Turns", victorySummary.turns.toString())
                                JackStat("Captures", victorySummary.captures.toString())
                                JackStat("Coins", "+${victorySummary.coinsEarned}")
                                JackStat("EXP", "+${victorySummary.xpEarned}")
                            }
                        }
                        Button(
                            onClick = onRematch,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSeat, contentColor = WarmIvory),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text(text = stringResource(R.string.victory_rematch), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onExitToLobby,
                            border = BorderStroke(1.dp, BurnishedGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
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
            title = { Text(stringResource(R.string.leave_match_title)) },
            text = { Text(stringResource(R.string.leave_match_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveDialog = false
                        onExitToLobby()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRuby, contentColor = WarmIvory)
                ) {
                    Text(stringResource(R.string.leave_match_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text(stringResource(R.string.leave_match_stay), color = ChampagneGold)
                }
            }
        )
    }
}

@Composable
private fun JackarooCardTile(
    card: PlayingCard,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (card.suit.isRed) Color(0xFFB71C1C) else Color(0xFF1F140D)
    val hint = when (card.rank) {
        CardRank.ACE -> "Enter/1/11"
        CardRank.KING -> "Enter/13"
        CardRank.FOUR -> "Back 4"
        CardRank.JACK -> "Swap/11"
        CardRank.JOKER -> "Wild 13"
        else -> "+${card.rank.steps}"
    }
    Surface(
        color = if (selected) ChampagneGold else Color(0xFFFAF3E3),
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) EmeraldSeat else BurnishedGold),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .width(68.dp)
            .height(90.dp)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = card.rank.label,
                style = MaterialTheme.typography.titleLarge,
                color = tint,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = card.suit.symbol,
                style = MaterialTheme.typography.headlineSmall,
                color = tint
            )
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall,
                color = WalnutDark.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun JackStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = WarmSand)
    }
}
