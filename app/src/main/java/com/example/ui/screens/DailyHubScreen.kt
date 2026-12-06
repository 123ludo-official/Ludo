package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProfile
import com.example.engine.ProgressionCatalog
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

@Composable
fun DailyHubScreen(
    profile: PlayerProfile,
    onClaimDailyReward: () -> Unit,
    onClaimDailyTask: (String) -> Unit,
    onClaimCompleteAll: () -> Unit,
    onClaimAchievement: (String) -> Unit,
    onGoPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = PlayerProfile.currentDayKey()
    val month = PlayerProfile.currentMonthKey()
    val claimedToday = profile.dailyRewardLastDate == today
    val rewardDayCount = if (profile.dailyRewardMonthKey == month) profile.dailyRewardDay else 0
    val nextDayNumber = (rewardDayCount % 7) + 1

    val sameTaskDay = profile.dailyTaskDate == today
    val claimedTasks = if (sameTaskDay) profile.dailyTaskClaimedIds.toSet() else emptySet()
    val allTasksClaimed = ProgressionCatalog.dailyTasks.all { it.id in claimedTasks }
    val allBonusDone = sameTaskDay && profile.dailyTaskAllClaimed

    val totalSeasonalWins = profile.wins + profile.jackarooWins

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
                text = stringResource(R.string.daily_title),
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CurrencyPill(isGems = false, amount = profile.coins)
                CurrencyPill(isGems = true, amount = profile.gems)
            }
        }

        // Seasonal Event Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = BurnishedOak.copy(alpha = 0.94f)),
            border = BorderStroke(1.5.dp, ChampagneGold),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.StarOutline, contentDescription = null, tint = ChampagneGold)
                    Text(
                        text = "Seasonal Event: Pakistan Grand Prix",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Earn Ludo & Jackaroo victories this season to unlock prestige honors & Arrival Chest bonuses.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmIvory
                )
                LinearProgressIndicator(
                    progress = { (totalSeasonalWins.toFloat() / 20f).coerceIn(0f, 1f) },
                    color = ChampagneGold,
                    trackColor = WalnutDark,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = "Season Progress: $totalSeasonalWins / 20 Total Victories",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
            }
        }

        // 7-Day Streak & Arrival Chest Card
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.92f)),
            border = BorderStroke(1.2.dp, BurnishedGold.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CardGiftcard,
                        contentDescription = null,
                        tint = ChampagneGold
                    )
                    Text(
                        text = stringResource(R.string.daily_streak_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProgressionCatalog.dailyRewards.take(4).forEach { step ->
                            StreakTile(
                                label = step.label,
                                rewardText = if (step.gems > 0) "${step.gems} Gems" else "${step.coins}",
                                collected = step.day <= rewardDayCount,
                                isNext = !claimedToday && step.day == nextDayNumber,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProgressionCatalog.dailyRewards.drop(4).forEach { step ->
                            StreakTile(
                                label = step.label,
                                rewardText = buildString {
                                    if (step.coins > 0) append("${step.coins} ")
                                    if (step.gems > 0) append("+${step.gems} Gems")
                                }.trim(),
                                collected = step.day <= rewardDayCount,
                                isNext = !claimedToday && step.day == nextDayNumber,
                                modifier = Modifier.weight(if (step.day == 7) 1.5f else 1f)
                            )
                        }
                    }
                }

                Button(
                    onClick = onClaimDailyReward,
                    enabled = !claimedToday,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = WalnutDark,
                        disabledContainerColor = EspressoCard,
                        disabledContentColor = WarmSand.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("claim_daily_reward_btn")
                ) {
                    Text(
                        text = if (claimedToday) stringResource(R.string.daily_claimed_today)
                        else stringResource(R.string.daily_claim_day, nextDayNumber),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Daily Missions Card
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.daily_tasks_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )

                ProgressionCatalog.dailyTasks.forEach { task ->
                    val current = when (task.id) {
                        "t_play" -> if (sameTaskDay) profile.dailyTaskPlayed else 0
                        "t_cq" -> if (sameTaskDay) profile.dailyTaskClassicQuick else 0
                        "t_kill" -> if (sameTaskDay) profile.dailyTaskKills else 0
                        "t_undo" -> if (sameTaskDay) profile.dailyTaskUndo else 0
                        "t_win" -> if (sameTaskDay) profile.dailyTaskWins else 0
                        else -> 0
                    }.coerceAtMost(task.target)
                    val claimed = task.id in claimedTasks
                    val ready = current >= task.target && !claimed

                    Surface(
                        color = EspressoCard,
                        border = BorderStroke(1.dp, if (ready) ChampagneGold else LeatherBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "+${task.rewardCoins} Coins  •  $current / ${task.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                                LinearProgressIndicator(
                                    progress = { (current.toFloat() / task.target.toFloat()).coerceIn(0f, 1f) },
                                    color = if (claimed || ready) EmeraldSeat else BurnishedGold,
                                    trackColor = WalnutDark,
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                                )
                            }

                            Button(
                                onClick = {
                                    if (ready) onClaimDailyTask(task.id) else if (!claimed) onGoPlay()
                                },
                                enabled = !claimed,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        claimed -> EspressoSurface
                                        ready -> BurnishedGold
                                        else -> BurnishedOak
                                    },
                                    contentColor = if (ready) WalnutDark else WarmIvory
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp).testTag("task_btn_${task.id}")
                            ) {
                                Text(
                                    text = when {
                                        claimed -> stringResource(R.string.daily_claimed)
                                        ready -> stringResource(R.string.daily_claim)
                                        else -> stringResource(R.string.daily_play)
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onClaimCompleteAll,
                    enabled = allTasksClaimed && !allBonusDone,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSeat,
                        contentColor = WarmIvory,
                        disabledContainerColor = EspressoCard,
                        disabledContentColor = WarmSand.copy(alpha = 0.55f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("claim_all_tasks_btn")
                ) {
                    Text(
                        text = if (allBonusDone) "All-Complete Chest Claimed" else stringResource(R.string.daily_complete_all),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Grand Achievements Ledger
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = ChampagneGold)
                    Text(
                        text = stringResource(R.string.daily_achievements_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold
                    )
                }

                ProgressionCatalog.achievements.forEach { ach ->
                    val progress = when (ach.id) {
                        "ach_first_win", "ach_ludo_10" -> profile.wins
                        "ach_jack_1", "ach_jack_5" -> profile.jackarooWins
                        "ach_gift_3" -> profile.giftsSent
                        else -> 0
                    }.coerceAtMost(ach.target)
                    val claimed = ach.id in profile.claimedAchievements
                    val ready = progress >= ach.target && !claimed

                    Surface(
                        color = EspressoCard,
                        border = BorderStroke(1.dp, if (ready) ChampagneGold else LeatherBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(ach.title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = WarmSand)
                                Text(
                                    text = "+${ach.rewardCoins} Coins  +${ach.rewardGems} Gems  •  $progress / ${ach.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                            Button(
                                onClick = { if (ready) onClaimAchievement(ach.id) },
                                enabled = ready,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurnishedGold,
                                    contentColor = WalnutDark,
                                    disabledContainerColor = EspressoSurface,
                                    disabledContentColor = if (claimed) EmeraldSeat else WarmSand.copy(alpha = 0.55f)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp).testTag("ach_btn_${ach.id}")
                            ) {
                                Text(
                                    text = when {
                                        claimed -> "Claimed"
                                        ready -> "Claim"
                                        else -> "$progress/${ach.target}"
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
}

@Composable
private fun StreakTile(
    label: String,
    rewardText: String,
    collected: Boolean,
    isNext: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = when {
            collected -> EmeraldSeat.copy(alpha = 0.25f)
            isNext -> BurnishedOak
            else -> EspressoCard
        },
        border = BorderStroke(
            width = if (isNext) 1.5.dp else 1.dp,
            color = when {
                collected -> EmeraldSeat
                isNext -> ChampagneGold
                else -> LeatherBorder
            }
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isNext) ChampagneGold else WarmSand,
                maxLines = 1
            )
            if (collected) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Claimed",
                    tint = EmeraldSeat,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = rewardText,
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmIvory,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
