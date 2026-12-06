package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerProfile
import com.example.engine.EntryStake
import com.example.engine.GameVariant
import com.example.engine.JackarooMode
import com.example.engine.MatchType
import com.example.engine.TableSurface
import com.example.engine.VipTier
import com.example.ui.components.ArcadeCurrencyPill
import com.example.ui.components.ArcadeModeCard
import com.example.ui.components.AvatarCrest
import com.example.ui.components.CollectionBadge
import com.example.ui.components.Dice24Illustration
import com.example.ui.components.LeagueRankBanner
import com.example.ui.components.LudoArcadeLogo
import com.example.ui.components.PrivateLocalIllustration
import com.example.ui.components.TeamVsIllustration
import com.example.ui.components.TournamentTrophyIllustration
import com.example.ui.components.VipCrownIllustration
import com.example.ui.theme.ArcadeBlueBorder
import com.example.ui.theme.ArcadeBlueEnd
import com.example.ui.theme.ArcadeBlueStart
import com.example.ui.theme.ArcadeEmeraldGlass
import com.example.ui.theme.ArcadeGoldBorder
import com.example.ui.theme.ArcadeGoldEnd
import com.example.ui.theme.ArcadeGoldStart
import com.example.ui.theme.ArcadeGreenBorder
import com.example.ui.theme.ArcadeGreenEnd
import com.example.ui.theme.ArcadeGreenStart
import com.example.ui.theme.ArcadeOrangeBorder
import com.example.ui.theme.ArcadeOrangeEnd
import com.example.ui.theme.ArcadeOrangeStart
import com.example.ui.theme.ArcadePurpleBorder
import com.example.ui.theme.ArcadePurpleEnd
import com.example.ui.theme.ArcadePurpleStart
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand
import kotlin.random.Random

private enum class SwitcherGame(val label: String) {
    LUDO("Ludo"),
    JACKAROO("Jackaroo"),
    DOMINO("Domino")
}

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
    onOpenArmory: () -> Unit,
    onShowToast: (String) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vipTier = VipTier.fromKey(profile.vipTier)
    var activeSwitcher by remember { mutableStateOf(SwitcherGame.LUDO) }

    // Interactive Modal States
    var showPlayersModal by remember { mutableStateOf(false) }
    var showTeamModal by remember { mutableStateOf(false) }
    var showTournamentModal by remember { mutableStateOf(false) }
    var showPrivateLocalModal by remember { mutableStateOf(false) }
    var showLeaderboardModal by remember { mutableStateOf(false) }

    val totalWins = profile.wins + profile.jackarooWins
    val leagueRank = (50 - totalWins).coerceIn(1, 50)
    val globalRankText = if (totalWins >= 25) "No.${(120 - totalWins).coerceAtLeast(1)}" else "No.1000+"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. TOP HEADER BAR (Avatar + Level Badge, Coins+, Gems+, Cart, Settings)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Avatar with Level Badge
            Box(
                modifier = Modifier
                    .clickable(onClick = onOpenProfile)
                    .testTag("lobby_profile_btn")
            ) {
                AvatarCrest(avatarId = profile.avatarId, size = 44.dp)
                Surface(
                    color = Color(0xFF4C1D95),
                    border = BorderStroke(1.dp, ChampagneGold),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 2.dp)
                ) {
                    Text(
                        text = "${profile.level}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            // Coins & Gems Pills
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ArcadeCurrencyPill(
                    isGems = false,
                    amount = profile.coins,
                    onAddClick = onOpenArmory
                )
                ArcadeCurrencyPill(
                    isGems = true,
                    amount = profile.gems,
                    onAddClick = onOpenArmory
                )
            }

            // Cart (Armory) & Settings Gear
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onOpenArmory,
                    modifier = Modifier.size(36.dp).testTag("lobby_shop_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "Shop",
                        tint = ChampagneGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(36.dp).testTag("lobby_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = Color(0xFFE2ECF2),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2. LEAGUE & GLOBAL RANK SUB-BANNER
        LeagueRankBanner(
            leagueRank = leagueRank,
            globalRankText = globalRankText,
            onClick = { showLeaderboardModal = true },
            modifier = Modifier.widthIn(max = 600.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 3. FLOATING COLLECTION BADGE + CRESCENT LUDO LOGO
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            CollectionBadge(
                onClick = onOpenArmory,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 4.dp)
            )
            LudoArcadeLogo(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. MAIN 2+3 GLOSSY ARCADE MODE GRID
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: 2&4 Players (Gold) + Team (Purple)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ArcadeModeCard(
                    title = "2&4 Players",
                    gradientStart = ArcadeGoldStart,
                    gradientEnd = ArcadeGoldEnd,
                    borderColor = ArcadeGoldBorder,
                    onClick = { showPlayersModal = true },
                    height = 134.dp,
                    titleSize = 16,
                    modifier = Modifier.weight(1f).testTag("mode_2_4_players")
                ) {
                    Dice24Illustration()
                }

                ArcadeModeCard(
                    title = "Team",
                    gradientStart = ArcadePurpleStart,
                    gradientEnd = ArcadePurpleEnd,
                    borderColor = ArcadePurpleBorder,
                    onClick = { showTeamModal = true },
                    height = 134.dp,
                    titleSize = 16,
                    modifier = Modifier.weight(1f).testTag("mode_team")
                ) {
                    TeamVsIllustration()
                }
            }

            // Bottom Row: Tournament (Green) + Private&Local (Blue) + VIP Room (Orange)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArcadeModeCard(
                    title = "Tournament",
                    gradientStart = ArcadeGreenStart,
                    gradientEnd = ArcadeGreenEnd,
                    borderColor = ArcadeGreenBorder,
                    onClick = { showTournamentModal = true },
                    height = 114.dp,
                    titleSize = 13,
                    modifier = Modifier.weight(1f).testTag("mode_tournament")
                ) {
                    TournamentTrophyIllustration()
                }

                ArcadeModeCard(
                    title = "Private&Local",
                    gradientStart = ArcadeBlueStart,
                    gradientEnd = ArcadeBlueEnd,
                    borderColor = ArcadeBlueBorder,
                    onClick = { showPrivateLocalModal = true },
                    height = 114.dp,
                    titleSize = 13,
                    modifier = Modifier.weight(1f).testTag("mode_private_local")
                ) {
                    PrivateLocalIllustration()
                }

                ArcadeModeCard(
                    title = "VIP Room",
                    gradientStart = ArcadeOrangeStart,
                    gradientEnd = ArcadeOrangeEnd,
                    borderColor = ArcadeOrangeBorder,
                    onClick = onOpenVip,
                    height = 114.dp,
                    titleSize = 13,
                    modifier = Modifier.weight(1f).testTag("lobby_vip_btn")
                ) {
                    VipCrownIllustration()
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 5. BOTTOM GAME SWITCHER PILL (Ludo | Jackaroo | Domino) + Pagination Dots
        Surface(
            color = ArcadeEmeraldGlass,
            border = BorderStroke(1.dp, Color(0x4467E8A5)),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SwitcherGame.entries.forEach { game ->
                    val selected = activeSwitcher == game
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                activeSwitcher = game
                                when (game) {
                                    SwitcherGame.LUDO -> Unit
                                    SwitcherGame.JACKAROO -> {
                                        onSelectJackarooMode(JackarooMode.TEAM_2V2_BOT)
                                        onStartJackaroo()
                                    }
                                    SwitcherGame.DOMINO -> {
                                        onShowToast("Domino Arena is coming in the next update!")
                                        activeSwitcher = SwitcherGame.LUDO
                                    }
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) Color(0xFF47E598) else Color(0x33FFFFFF)
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 0.dp,
                                    color = if (selected) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = when (game) {
                                    SwitcherGame.LUDO -> Icons.Filled.Casino
                                    SwitcherGame.JACKAROO -> Icons.Outlined.Style
                                    SwitcherGame.DOMINO -> Icons.Outlined.Casino
                                },
                                contentDescription = game.label,
                                tint = if (selected) Color(0xFF042616) else Color(0xAAFFFFFF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = game.label,
                            color = if (selected) Color.White else Color(0xAAFFFFFF),
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Pagination dots
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            SwitcherGame.entries.forEach { game ->
                val selected = activeSwitcher == game
                Box(
                    modifier = Modifier
                        .size(if (selected) 7.dp else 5.dp)
                        .clip(CircleShape)
                        .background(if (selected) Color.White else Color(0x55FFFFFF))
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }

    // --- MODALS FOR THE 5 ARCADE CARDS + LEADERBOARD ---

    if (showPlayersModal) {
        PlayersSetupDialog(
            selectedVariant = selectedVariant,
            selectedMatchType = selectedMatchType,
            selectedEntryStake = selectedEntryStake,
            vipTier = vipTier,
            onSelectVariant = onSelectVariant,
            onSelectMatchType = onSelectMatchType,
            onSelectEntryStake = onSelectEntryStake,
            onOpenRules = onOpenRules,
            onDismiss = { showPlayersModal = false },
            onStart = {
                showPlayersModal = false
                onStartMatch()
            }
        )
    }

    if (showTeamModal) {
        TeamSetupDialog(
            selectedEntryStake = selectedEntryStake,
            vipTier = vipTier,
            onSelectEntryStake = onSelectEntryStake,
            onDismiss = { showTeamModal = false },
            onStartLudoTeam = {
                showTeamModal = false
                onSelectMatchType(MatchType.TEAM_2V2)
                onStartMatch()
            },
            onStartJackarooTeam = {
                showTeamModal = false
                onSelectJackarooMode(JackarooMode.TEAM_2V2_BOT)
                onStartJackaroo()
            }
        )
    }

    if (showTournamentModal) {
        TournamentDialog(
            onDismiss = { showTournamentModal = false },
            onEnterTournament = { stake ->
                showTournamentModal = false
                onSelectVariant(GameVariant.CLASSIC)
                onSelectMatchType(MatchType.BOT_1V1)
                onSelectEntryStake(stake)
                onStartMatch()
            }
        )
    }

    if (showPrivateLocalModal) {
        PrivateAndLocalDialog(
            onDismiss = { showPrivateLocalModal = false },
            onShowToast = onShowToast,
            onStartLocal = { matchType ->
                showPrivateLocalModal = false
                onSelectMatchType(matchType)
                onStartMatch()
            }
        )
    }

    if (showLeaderboardModal) {
        LeagueLeaderboardDialog(
            profile = profile,
            leagueRank = leagueRank,
            globalRankText = globalRankText,
            onDismiss = { showLeaderboardModal = false }
        )
    }
}

@Composable
private fun PlayersSetupDialog(
    selectedVariant: GameVariant,
    selectedMatchType: MatchType,
    selectedEntryStake: EntryStake,
    vipTier: VipTier,
    onSelectVariant: (GameVariant) -> Unit,
    onSelectMatchType: (MatchType) -> Unit,
    onSelectEntryStake: (EntryStake) -> Unit,
    onOpenRules: () -> Unit,
    onDismiss: () -> Unit,
    onStart: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface),
            border = BorderStroke(1.5.dp, ChampagneGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("2&4 Players Match", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Row {
                        IconButton(onClick = onOpenRules, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = "Rules", tint = ChampagneGold)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = WarmSand)
                        }
                    }
                }

                Text("Select Mode", color = WarmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val modes = listOf(MatchType.BOT_1V1, MatchType.LOCAL_2P, MatchType.LOCAL_4P)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    modes.forEach { mode ->
                        val active = selectedMatchType == mode
                        Surface(
                            color = if (active) BurnishedGold else EspressoCard,
                            border = BorderStroke(1.dp, if (active) ChampagneGold else LeatherBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).clickable { onSelectMatchType(mode) }
                        ) {
                            Text(
                                text = when (mode) {
                                    MatchType.BOT_1V1 -> "1v1 Bot"
                                    MatchType.LOCAL_2P -> "2 Players"
                                    MatchType.LOCAL_4P -> "4 Players"
                                    else -> mode.label
                                },
                                color = if (active) Color(0xFF06301D) else WarmIvory,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }

                Text("Game Rules", color = WarmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameVariant.entries.forEach { variant ->
                        val active = selectedVariant == variant
                        Surface(
                            color = if (active) Color(0xFF2EE070) else EspressoCard,
                            border = BorderStroke(1.dp, if (active) Color.White else LeatherBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).clickable { onSelectVariant(variant) }
                        ) {
                            Text(
                                text = variant.label,
                                color = if (active) Color(0xFF042616) else WarmIvory,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }

                Text("Entry Coins", color = WarmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(EntryStake.PRACTICE, EntryStake.LAHORE, EntryStake.KARACHI, EntryStake.ISLAMABAD).forEach { stake ->
                        val active = selectedEntryStake == stake
                        Surface(
                            color = if (active) BurnishedGold else EspressoCard,
                            border = BorderStroke(1.dp, if (active) ChampagneGold else LeatherBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).clickable { onSelectEntryStake(stake) }
                        ) {
                            Text(
                                text = if (stake.coins == 0) "Free" else "${stake.coins}",
                                color = if (active) Color(0xFF06301D) else WarmIvory,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2CE058), contentColor = Color(0xFF042616)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("START MATCH", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun TeamSetupDialog(
    selectedEntryStake: EntryStake,
    vipTier: VipTier,
    onSelectEntryStake: (EntryStake) -> Unit,
    onDismiss: () -> Unit,
    onStartLudoTeam: () -> Unit,
    onStartJackarooTeam: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface),
            border = BorderStroke(1.5.dp, ArcadePurpleBorder),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Team 2v2 Battle", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = WarmSand)
                    }
                }
                Text(
                    text = "Partner across diagonal corners for shared team victory!",
                    color = WarmSand,
                    fontSize = 13.sp
                )
                Button(
                    onClick = onStartLudoTeam,
                    colors = ButtonDefaults.buttonColors(containerColor = ArcadePurpleStart, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Outlined.Groups, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Play Ludo Team (2v2)", fontWeight = FontWeight.ExtraBold)
                }
                Button(
                    onClick = onStartJackarooTeam,
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = Color(0xFF06301D)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Outlined.Style, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Play Jackaroo Team (2v2)", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun TournamentDialog(
    onDismiss: () -> Unit,
    onEnterTournament: (EntryStake) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface),
            border = BorderStroke(1.5.dp, ArcadeGreenBorder),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ChampagneGold)
                        Text("Championship Cups", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = WarmSand)
                    }
                }

                listOf(
                    Triple("Lahore Bronze Cup", "Entry: 500 • Prize: 2,000 Coins", EntryStake.LAHORE),
                    Triple("Karachi Silver Cup", "Entry: 2,500 • Prize: 10,000 Coins", EntryStake.KARACHI),
                    Triple("Pakistan Royal Cup", "Entry: 10,000 • Prize: 40,000 Coins", EntryStake.ISLAMABAD)
                ).forEach { (title, sub, stake) ->
                    Surface(
                        color = EspressoCard,
                        border = BorderStroke(1.dp, LeatherBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onEnterTournament(stake) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(title, color = WarmIvory, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(sub, color = ChampagneGold, fontSize = 11.sp)
                            }
                            Surface(color = Color(0xFF2CE058), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "JOIN",
                                    color = Color(0xFF042616),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateAndLocalDialog(
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit,
    onStartLocal: (MatchType) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var roomCode by remember { mutableStateOf("LD-${Random.nextInt(1000, 9999)}") }
    var joinInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface),
            border = BorderStroke(1.5.dp, ArcadeBlueBorder),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Private & Local Play", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = WarmSand)
                    }
                }

                // Create Private Room
                Surface(
                    color = EspressoCard,
                    border = BorderStroke(1.dp, LeatherBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Your Private Room Code", color = WarmSand, fontSize = 11.sp)
                            Text(roomCode, color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(roomCode))
                                    onShowToast("Room code $roomCode copied!")
                                }
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = ChampagneGold)
                            }
                            Button(
                                onClick = { onStartLocal(MatchType.LOCAL_2P) },
                                colors = ButtonDefaults.buttonColors(containerColor = ArcadeBlueStart, contentColor = Color(0xFF042616)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Open", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // Join Room
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = joinInput,
                        onValueChange = { joinInput = it.uppercase().take(8) },
                        placeholder = { Text("Enter Room Code", color = WarmSand.copy(alpha = 0.6f), fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory,
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = LeatherBorder
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (joinInput.isBlank()) {
                                onShowToast("Please enter a room code first")
                            } else {
                                onShowToast("Joining table $joinInput…")
                                onStartLocal(MatchType.LOCAL_2P)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = Color(0xFF06301D)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Join", fontWeight = FontWeight.ExtraBold)
                    }
                }

                HorizontalDivider(color = LeatherBorder)
                Text("Local Pass & Play", color = WarmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onStartLocal(MatchType.LOCAL_2P) },
                        border = BorderStroke(1.dp, ChampagneGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("2P Local", color = WarmIvory, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onStartLocal(MatchType.LOCAL_4P) },
                        border = BorderStroke(1.dp, ChampagneGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("4P Local", color = WarmIvory, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LeagueLeaderboardDialog(
    profile: PlayerProfile,
    leagueRank: Int,
    globalRankText: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface),
            border = BorderStroke(1.5.dp, ChampagneGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("League & Global Rank", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = WarmSand)
                    }
                }

                Surface(
                    color = EspressoCard,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("You (${profile.displayName})", color = WarmIvory, fontWeight = FontWeight.Bold)
                        Text("League No.$leagueRank • $globalRankText", color = ChampagneGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }

                listOf(
                    Triple("1. Hamza_PK", "Emerald Master", "142 Wins"),
                    Triple("2. Zara_LudoQueen", "Royal Grand", "118 Wins"),
                    Triple("3. Bilal_786", "Gold Baron", "96 Wins"),
                    Triple("4. Ayesha_Pro", "Silver Knight", "74 Wins")
                ).forEach { (name, tier, wins) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(name, color = WarmIvory, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(tier, color = WarmSand, fontSize = 11.sp)
                        }
                        Text(wins, color = Color(0xFF47E598), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
