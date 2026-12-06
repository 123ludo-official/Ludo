package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MatchRecord
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.engine.ProgressionCatalog
import com.example.engine.VipTier
import com.example.ui.components.AvatarCrest
import com.example.ui.components.CurrencyPill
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
fun ProfileScreen(
    profile: PlayerProfile,
    matchesState: UiState<List<MatchRecord>>,
    onUpdateIdentity: (name: String, avatarId: Int) -> Unit,
    onOpenVip: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val royalTier = ProgressionCatalog.royalTier(profile.wins)
    val vipTier = VipTier.fromKey(profile.vipTier)
    val neededXp = ProgressionCatalog.xpNeededForLevel(profile.level)
    val xpFrac = (profile.xp.toFloat() / neededXp.toFloat()).coerceIn(0f, 1f)
    val totalWins = profile.wins + profile.jackarooWins
    val winRate = if (profile.games > 0) (totalWins * 100) / profile.games else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CurrencyPill(isGems = false, amount = profile.coins)
                CurrencyPill(isGems = true, amount = profile.gems)
            }
        }

        // Player Identity Card
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.92f)),
            border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AvatarCrest(avatarId = profile.avatarId, size = 64.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Royal R$royalTier • ${ProgressionCatalog.royalTierTitle(royalTier)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                    }
                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.size(48.dp).testTag("profile_edit_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.profile_edit),
                            tint = ChampagneGold
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Level ${profile.level}", style = MaterialTheme.typography.labelMedium, color = WarmIvory)
                        Text("${profile.xp} / $neededXp EXP", style = MaterialTheme.typography.labelSmall, color = WarmSand)
                    }
                    LinearProgressIndicator(
                        progress = { xpFrac },
                        color = ChampagneGold,
                        trackColor = WalnutDark,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                }

                Surface(
                    color = EspressoCard,
                    border = BorderStroke(1.dp, LeatherBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat("Matches", profile.games.toString())
                        ProfileStat("Ludo Wins", profile.wins.toString())
                        ProfileStat("Jackaroo", "${profile.jackarooWins}/${profile.jackarooGames}")
                        ProfileStat("Win Rate", "$winRate%")
                    }
                }
            }
        }

        // VIP Membership Banner Card
        Card(
            colors = CardDefaults.cardColors(containerColor = BurnishedOak.copy(alpha = 0.94f)),
            border = BorderStroke(1.5.dp, ChampagneGold),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clickable(onClick = onOpenVip)
                .testTag("profile_vip_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkspacePremium,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = if (vipTier == VipTier.NONE) "123 Ludo VIP Plans" else "Active: ${vipTier.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "VIP Knight (PKR 1,699/mo) & VIP Baron (PKR 5,599/mo)",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvory
                        )
                    }
                }
                Surface(
                    color = BurnishedGold,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (vipTier == VipTier.NONE) "Explore" else "Manage",
                        style = MaterialTheme.typography.labelLarge,
                        color = WalnutDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Level Reward Road
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.90f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.profile_road_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )
                ProgressionCatalog.levelRewards.entries.forEach { (lv, pair) ->
                    val unlocked = profile.level >= lv
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Level $lv Milestone",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (unlocked) ChampagneGold else WarmSand
                        )
                        Text(
                            text = buildString {
                                append("+${pair.first} Coins")
                                if (pair.second > 0) append(" • +${pair.second} Gems")
                                if (unlocked) append("  ✓")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) EmeraldSeat else WarmIvory
                        )
                    }
                }
            }
        }

        // Recent Cloud Match History
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.90f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.profile_history_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )

                when (matchesState) {
                    UiState.Loading -> {
                        Text("Loading match ledger…", style = MaterialTheme.typography.bodyMedium, color = WarmSand)
                    }
                    is UiState.Error -> {
                        Text(matchesState.message, style = MaterialTheme.typography.bodyMedium, color = DangerRuby)
                    }
                    is UiState.Success -> {
                        val list = matchesState.data
                        if (list.isEmpty()) {
                            Text(
                                text = stringResource(R.string.profile_no_history),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmSand
                            )
                        } else {
                            list.take(10).forEachIndexed { idx, rec ->
                                if (idx > 0) HorizontalDivider(color = LeatherBorder)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${rec.mode.replace('_', ' ').uppercase()} • ${if (rec.won) "Victory" else "Completed"}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (rec.won) EmeraldSeat else WarmIvory
                                        )
                                        Text(
                                            text = "${rec.turns} turns • ${rec.captures} hits • ${rec.durationSec}s",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmSand
                                        )
                                    }
                                    Text(
                                        text = "+${rec.coinsDelta} Coins  +${rec.xpDelta}XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sign Out CTA
        OutlinedButton(
            onClick = onSignOut,
            border = BorderStroke(1.dp, DangerRuby.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRuby),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .height(50.dp)
                .testTag("sign_out_button")
        ) {
            Icon(imageVector = Icons.AutoMirrored.Outlined.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.size(8.dp))
            Text(text = stringResource(R.string.profile_sign_out), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showEditDialog) {
        var draftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
        var draftAvatar by remember(profile.avatarId) { mutableIntStateOf(profile.avatarId) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = EspressoSurface,
            titleContentColor = ChampagneGold,
            textContentColor = WarmIvory,
            title = { Text(stringResource(R.string.profile_edit)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { if (it.length <= 32) draftName = it },
                        label = { Text(stringResource(R.string.profile_name_label)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = LeatherBorder,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_name_input")
                    )
                    Text("Select Club Crest", style = MaterialTheme.typography.labelMedium, color = WarmSand)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (i in 0..3) {
                            Box(
                                modifier = Modifier
                                    .clickable { draftAvatar = i }
                                    .testTag("avatar_pick_$i")
                            ) {
                                AvatarCrest(
                                    avatarId = i,
                                    size = 46.dp,
                                    borderColor = if (draftAvatar == i) ChampagneGold else LeatherBorder
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (i in 4..7) {
                            Box(
                                modifier = Modifier
                                    .clickable { draftAvatar = i }
                                    .testTag("avatar_pick_$i")
                            ) {
                                AvatarCrest(
                                    avatarId = i,
                                    size = 46.dp,
                                    borderColor = if (draftAvatar == i) ChampagneGold else LeatherBorder
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftName.trim().isNotEmpty()) {
                            onUpdateIdentity(draftName.trim(), draftAvatar)
                            showEditDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = WalnutDark),
                    modifier = Modifier.testTag("save_profile_btn")
                ) {
                    Text(stringResource(R.string.profile_save), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(stringResource(R.string.close_cd), color = WarmSand)
                }
            }
        )
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = WarmSand)
    }
}
