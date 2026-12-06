package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProfile
import com.example.engine.EntryStake
import com.example.engine.GameVariant
import com.example.engine.JackarooMode
import com.example.engine.MatchType
import com.example.engine.TableSurface
import com.example.ui.components.ArcadeCurrencyPill
import com.example.ui.theme.ArcadeBlueEnd
import com.example.ui.theme.ArcadeBlueStart
import com.example.ui.theme.ArcadeGoldEnd
import com.example.ui.theme.ArcadeGoldStart
import com.example.ui.theme.ArcadeGreenEnd
import com.example.ui.theme.ArcadeGreenStart
import com.example.ui.theme.ArcadePurpleEnd
import com.example.ui.theme.ArcadePurpleStart
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand

@Composable
fun GameHubScreen(
    profile: PlayerProfile,
    onLaunchLudo: (GameVariant, MatchType, EntryStake) -> Unit,
    onLaunchJackaroo: (JackarooMode, EntryStake) -> Unit,
    onSelectSurface: (TableSurface) -> Unit,
    onOpenArmory: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSurface = TableSurface.fromKey(profile.tableSurface)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Game Hub",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Quick Launch • Modes & Skins",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSand
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ArcadeCurrencyPill(isGems = false, amount = profile.coins, onAddClick = onOpenArmory)
                ArcadeCurrencyPill(isGems = true, amount = profile.gems, onAddClick = onOpenArmory)
            }
        }

        // Armory & Skins Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.92f)),
            border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clickable(onClick = onOpenArmory)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.verticalGradient(listOf(ArcadeGoldStart, ArcadeGoldEnd)))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = "Armory",
                            tint = Color(0xFF3E2200),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Royal Armory & Collection",
                            color = WarmIvory,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Custom Dice, Pawns, Boards & Gem Exchange",
                            color = WarmSand,
                            fontSize = 12.sp
                        )
                    }
                }
                Surface(
                    color = ChampagneGold,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "OPEN",
                        color = Color(0xFF06301D),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Quick-Play Ludo Variants
        Text(
            text = "LUDO MODES",
            color = ChampagneGold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickModeTile(
                title = "Classic 1v1",
                subtitle = "Traditional Rules",
                startColor = ArcadeGreenStart,
                endColor = ArcadeGreenEnd,
                onClick = { onLaunchLudo(GameVariant.CLASSIC, MatchType.BOT_1V1, EntryStake.PRACTICE) },
                modifier = Modifier.weight(1f)
            )
            QuickModeTile(
                title = "Quick Blitz",
                subtitle = "Fast 1-Capture",
                startColor = ArcadeBlueStart,
                endColor = ArcadeBlueEnd,
                onClick = { onLaunchLudo(GameVariant.QUICK, MatchType.BOT_1V1, EntryStake.PRACTICE) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickModeTile(
                title = "Arrow Boost",
                subtitle = "Shortcut Slides",
                startColor = ArcadeGoldStart,
                endColor = ArcadeGoldEnd,
                onClick = { onLaunchLudo(GameVariant.ARROW, MatchType.BOT_1V1, EntryStake.PRACTICE) },
                modifier = Modifier.weight(1f)
            )
            QuickModeTile(
                title = "Master Pro",
                subtitle = "4 Pawns • Kill Lock",
                startColor = ArcadePurpleStart,
                endColor = ArcadePurpleEnd,
                onClick = { onLaunchLudo(GameVariant.MASTER, MatchType.BOT_1V1, EntryStake.PRACTICE) },
                modifier = Modifier.weight(1f)
            )
        }

        // Jackaroo & Domino
        Text(
            text = "MORE TABLETOP GAMES",
            color = ChampagneGold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Style, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(30.dp))
                    Column {
                        Text("Jackaroo 2v2", color = WarmIvory, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Card-driven partner strategy on royal board", color = WarmSand, fontSize = 12.sp)
                    }
                }
                Button(
                    onClick = { onLaunchJackaroo(JackarooMode.TEAM_2V2_BOT, EntryStake.PRACTICE) },
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = Color(0xFF06301D)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Play", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.75f)),
            border = BorderStroke(1.dp, LeatherBorder.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clickable { onShowToast("Domino Club is launching in the next season update!") }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.Casino, contentDescription = null, tint = WarmSand, modifier = Modifier.size(28.dp))
                    Column {
                        Text("Domino Arena", color = WarmIvory, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Classic Draw & All-Fives", color = WarmSand, fontSize = 12.sp)
                    }
                }
                Surface(color = Color(0x44FFFFFF), shape = RoundedCornerShape(50)) {
                    Text(
                        text = "SOON",
                        color = ChampagneGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Tabletop Material Selector
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.9f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("In-Match Board Surface", color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TableSurface.entries.forEach { surface ->
                        val selected = activeSurface == surface
                        Surface(
                            color = if (selected) BurnishedGold else Color(0x55042616),
                            border = BorderStroke(1.dp, if (selected) ChampagneGold else LeatherBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectSurface(surface) }
                        ) {
                            Text(
                                text = surface.label,
                                color = if (selected) Color(0xFF06301D) else WarmIvory,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun QuickModeTile(
    title: String,
    subtitle: String,
    startColor: Color,
    endColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(startColor, endColor)))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Text(subtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(22.dp)
        )
    }
}
