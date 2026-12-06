package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.MusicOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProfile
import com.example.engine.EntryStake
import com.example.engine.GameVariant
import com.example.engine.JackarooMode
import com.example.engine.MatchType
import com.example.engine.ProgressionCatalog
import com.example.engine.TableSurface
import com.example.engine.VipTier
import com.example.ui.components.AvatarCrest
import com.example.ui.components.CurrencyPill
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedOak
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand

private enum class LobbyBoardTab { LUDO, JACKAROO }

@Composable
fun LobbyScreen(
    profile: PlayerProfile,
    selectedVariant: GameVariant,
    selectedMatchType: MatchType,
    selectedEntryStake: EntryStake,
    selectedJackarooMode: JackarooMode,
    onSelectVariant: (GameVariant) -> Unit,
    onSelectMatchType: (MatchType) -> Unit,
    onSelectEntryStake: (EntryStake) -> Unit,
    onSelectJackarooMode: (JackarooMode) -> Unit,
    onSelectSurface: (TableSurface) -> Unit,
    onStartMatch: () -> Unit,
    onStartJackaroo: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenVip: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSurface = TableSurface.fromKey(profile.tableSurface)
    val royalTier = ProgressionCatalog.royalTier(profile.wins)
    val vipTier = VipTier.fromKey(profile.vipTier)
    var boardTab by remember { mutableStateOf(LobbyBoardTab.LUDO) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Player Header & Currency Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenProfile)
                    .testTag("lobby_profile_btn")
            ) {
                AvatarCrest(avatarId = profile.avatarId, size = 46.dp)
                Column {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append("Lv ${profile.level} • ${ProgressionCatalog.royalTierTitle(royalTier)}")
                            if (vipTier != VipTier.NONE) append(" • ${vipTier.title}")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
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

        // Brand Crest & VIP Shortcut + Audio Bar
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.88f)),
            border = BorderStroke(1.2.dp, BurnishedGold.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.auth_title),
                        style = MaterialTheme.typography.displayLarge,
                        color = ChampagneGold
                    )
                    Text(
                        text = stringResource(R.string.lobby_brand_sub),
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmSand
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenVip,
                        modifier = Modifier.size(48.dp).testTag("lobby_vip_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WorkspacePremium,
                            contentDescription = stringResource(R.string.vip_title),
                            tint = if (vipTier != VipTier.NONE) ChampagneGold else WarmSand
                        )
                    }
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier.size(48.dp).testTag("lobby_music_btn")
                    ) {
                        Icon(
                            imageVector = if (profile.musicEnabled) Icons.Outlined.MusicNote else Icons.Outlined.MusicOff,
                            contentDescription = stringResource(R.string.game_music_cd),
                            tint = if (profile.musicEnabled) ChampagneGold else WarmSand.copy(alpha = 0.5f)
                        )
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.size(48.dp).testTag("lobby_sfx_btn")
                    ) {
                        Icon(
                            imageVector = if (profile.soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                            contentDescription = stringResource(R.string.game_sfx_cd),
                            tint = if (profile.soundEnabled) ChampagneGold else WarmSand.copy(alpha = 0.5f)
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(48.dp).testTag("lobby_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.lobby_settings_cd),
                            tint = WarmIvory
                        )
                    }
                }
            }
        }

        // Ludo vs Jackaroo Top Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(
                LobbyBoardTab.LUDO to "123 Ludo",
                LobbyBoardTab.JACKAROO to "Jackaroo 2v2"
            ).forEach { (tab, label) ->
                val active = boardTab == tab
                Surface(
                    color = if (active) BurnishedGold else EspressoCard.copy(alpha = 0.90f),
                    border = BorderStroke(1.2.dp, if (active) ChampagneGold else LeatherBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lobby_game_tab_${tab.name.lowercase()}")
                        .clickable { boardTab = tab }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (tab == LobbyBoardTab.LUDO) Icons.Outlined.Casino else Icons.Outlined.Style,
                            contentDescription = null,
                            tint = if (active) WalnutDark else ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (active) WalnutDark else WarmIvory,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (boardTab == LobbyBoardTab.LUDO) {
            // Ludo Match Format Selector Cards (1v1 Bot, 2P, 4P, Team 2v2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchType.entries.forEach { type ->
                    val selected = type == selectedMatchType
                    val icon = when (type) {
                        MatchType.BOT_1V1 -> Icons.Outlined.SmartToy
                        MatchType.LOCAL_2P -> Icons.Outlined.Casino
                        MatchType.LOCAL_4P -> Icons.Outlined.Groups
                        MatchType.TEAM_2V2 -> Icons.Outlined.Diversity3
                    }
                    val subtitle = when (type) {
                        MatchType.BOT_1V1 -> stringResource(R.string.lobby_play_bot_desc)
                        MatchType.LOCAL_2P -> stringResource(R.string.lobby_play_local2_desc)
                        MatchType.LOCAL_4P -> stringResource(R.string.lobby_play_local4_desc)
                        MatchType.TEAM_2V2 -> stringResource(R.string.lobby_play_team_desc)
                    }
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) BurnishedOak.copy(alpha = 0.94f) else EspressoCard.copy(alpha = 0.88f)
                        ),
                        border = BorderStroke(
                            width = if (selected) 1.8.dp else 1.dp,
                            color = if (selected) ChampagneGold else LeatherBorder
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("match_type_${type.key}")
                            .clickable { onSelectMatchType(type) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = if (selected) BurnishedGold else EspressoSurface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) WalnutDark else ChampagneGold
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = type.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) ChampagneGold else WarmIvory
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmSand
                                )
                            }
                        }
                    }
                }
            }

            // Ludo Variant Selector (Classic, Arrow, Quick, Master)
            Card(
                colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.90f)),
                border = BorderStroke(1.dp, LeatherBorder),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.lobby_variant_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                        IconButton(
                            onClick = onOpenRules,
                            modifier = Modifier.size(48.dp).testTag("lobby_rules_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = stringResource(R.string.lobby_rules_cd),
                                tint = ChampagneGold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameVariant.entries.forEach { variant ->
                            val active = variant == selectedVariant
                            Surface(
                                color = if (active) BurnishedGold else EspressoSurface,
                                border = BorderStroke(1.dp, if (active) ChampagneGold else LeatherBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("variant_${variant.key}")
                                    .clickable { onSelectVariant(variant) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text(
                                        text = variant.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) WalnutDark else WarmIvory,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = when (selectedVariant) {
                            GameVariant.CLASSIC -> stringResource(R.string.variant_classic_desc)
                            GameVariant.ARROW -> stringResource(R.string.variant_arrow_desc)
                            GameVariant.QUICK -> stringResource(R.string.variant_quick_desc)
                            GameVariant.MASTER -> stringResource(R.string.variant_master_desc)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSand
                    )
                }
            }
        } else {
            // Jackaroo Mode Selector Cards (Basic, Complex, Quick)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JackarooMode.entries.forEach { mode ->
                    val selected = mode == selectedJackarooMode
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) BurnishedOak.copy(alpha = 0.94f) else EspressoCard.copy(alpha = 0.88f)
                        ),
                        border = BorderStroke(
                            width = if (selected) 1.8.dp else 1.dp,
                            color = if (selected) ChampagneGold else LeatherBorder
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("jackaroo_mode_${mode.key}")
                            .clickable { onSelectJackarooMode(mode) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) ChampagneGold else WarmIvory
                            )
                            Text(
                                text = mode.desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSand
                            )
                        }
                    }
                }
            }
        }

        // Entry Coins / VIP Room Stakes Strip
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.90f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.lobby_stake_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (selectedEntryStake.coins == 0) "Free Club" else "2× Pot Prize",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSeat
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EntryStake.entries.forEach { stake ->
                        val active = stake == selectedEntryStake
                        val locked = stake.requiresBaron && vipTier != VipTier.BARON
                        Surface(
                            color = if (active) BurnishedGold else EspressoSurface,
                            border = BorderStroke(1.dp, if (active) ChampagneGold else LeatherBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("stake_${stake.name.lowercase()}")
                                .clickable { onSelectEntryStake(stake) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = if (locked) "${stake.label} (VIP)" else stake.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) WalnutDark else if (locked) WarmSand.copy(alpha = 0.65f) else WarmIvory,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tabletop Material Selector
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.90f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                        val active = surf == activeSurface
                        Surface(
                            color = if (active) BurnishedOak else EspressoSurface,
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) ChampagneGold else LeatherBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lobby_surface_${surf.key}")
                                .clickable { onSelectSurface(surf) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                Text(
                                    text = surf.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ChampagneGold else WarmSand,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary Start CTA
        Button(
            onClick = if (boardTab == LobbyBoardTab.LUDO) onStartMatch else onStartJackaroo,
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldSeat,
                contentColor = WarmIvory
            ),
            border = BorderStroke(1.5.dp, ChampagneGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .height(58.dp)
                .testTag(if (boardTab == LobbyBoardTab.LUDO) "start_match_button" else "start_jackaroo_button")
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = if (boardTab == LobbyBoardTab.LUDO) {
                    stringResource(R.string.lobby_launch_match)
                } else {
                    stringResource(R.string.lobby_launch_jackaroo)
                },
                style = MaterialTheme.typography.titleLarge,
                color = WarmIvory,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
