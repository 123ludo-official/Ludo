package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WorkspacePremium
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProfile
import com.example.engine.VipTier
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
fun VipScreen(
    profile: PlayerProfile,
    onSelectVipTier: (VipTier) -> Unit,
    onClaimDailyVipBonus: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val activeTier = VipTier.fromKey(profile.vipTier)
    val today = PlayerProfile.currentDayKey()
    val dailyBonusClaimed = profile.vipDailyClaimDate == today

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("vip_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.close_cd),
                        tint = ChampagneGold
                    )
                }
                Text(
                    text = stringResource(R.string.vip_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CurrencyPill(isGems = false, amount = profile.coins)
                CurrencyPill(isGems = true, amount = profile.gems)
            }
        }

        // Active Membership Status Card + Daily Bonus Claim
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.94f)),
            border = BorderStroke(1.5.dp, if (activeTier != VipTier.NONE) ChampagneGold else LeatherBorder),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkspacePremium,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = "Current Status: ${activeTier.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvory
                        )
                        Text(
                            text = if (activeTier == VipTier.NONE) {
                                "Upgrade for daily coin stipends, royal badges, and exclusive salons."
                            } else {
                                "Daily stipend ready: +${activeTier.dailyBonusCoins} Coins & +${activeTier.dailyBonusGems} Diamonds"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSand
                        )
                    }
                }

                if (activeTier != VipTier.NONE) {
                    Button(
                        onClick = onClaimDailyVipBonus,
                        enabled = !dailyBonusClaimed,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = WalnutDark,
                            disabledContainerColor = EspressoCard,
                            disabledContentColor = WarmSand.copy(alpha = 0.55f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_vip_daily_btn")
                    ) {
                        Text(
                            text = if (dailyBonusClaimed) {
                                "Today's ${activeTier.title} Bonus Claimed"
                            } else {
                                "Claim Daily ${activeTier.title} Bonus"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // VIP Knight Plan
        VipPlanCard(
            tier = VipTier.KNIGHT,
            isActive = activeTier == VipTier.KNIGHT,
            perks = listOf(
                "Exclusive daily VIP rewards (+1,500 Coins & +5 Gems daily)",
                "Special VIP Knight gold crest in matches & chat salons",
                "Priority daily stipend & seasonal Pakistan Grand Prix boost",
                "Additional tabletop social privileges"
            ),
            onActivate = { onSelectVipTier(VipTier.KNIGHT) },
            onDeactivate = { onSelectVipTier(VipTier.NONE) }
        )

        // VIP Baron Plan
        VipPlanCard(
            tier = VipTier.BARON,
            isActive = activeTier == VipTier.BARON,
            perks = listOf(
                "All VIP Knight benefits included",
                "Expanded daily stipend (+4,500 Coins & +15 Gems daily)",
                "Exclusive access to Baron Suite 50K tables & VIP Voice Salons",
                "Expanded entry coin tiers & private friend invite priority"
            ),
            onActivate = { onSelectVipTier(VipTier.BARON) },
            onDeactivate = { onSelectVipTier(VipTier.NONE) }
        )

        // Subscription Store Management & Transparent Terms Disclosure
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.90f)),
            border = BorderStroke(1.dp, LeatherBorder),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.vip_disclosure),
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSand
                )
                OutlinedButton(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/account/subscriptions")
                        )
                        try {
                            context.startActivity(intent)
                        } catch (_: Throwable) {
                        }
                    },
                    border = BorderStroke(1.dp, BurnishedGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("vip_manage_store_btn")
                ) {
                    Text(
                        text = stringResource(R.string.vip_manage_store),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun VipPlanCard(
    tier: VipTier,
    isActive: Boolean,
    perks: List<String>,
    onActivate: () -> Unit,
    onDeactivate: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) BurnishedOak.copy(alpha = 0.95f) else EspressoSurface.copy(alpha = 0.92f)
        ),
        border = BorderStroke(if (isActive) 2.dp else 1.2.dp, if (isActive) ChampagneGold else BurnishedGold.copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tier.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = BurnishedGold,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = tier.monthlyPricePkr,
                        style = MaterialTheme.typography.labelMedium,
                        color = WalnutDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            perks.forEach { perk ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldSeat,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = perk,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmIvory
                    )
                }
            }

            Button(
                onClick = if (isActive) onDeactivate else onActivate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) EspressoCard else EmeraldSeat,
                    contentColor = WarmIvory
                ),
                border = BorderStroke(1.dp, ChampagneGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("vip_select_${tier.key}")
            ) {
                Text(
                    text = if (isActive) "Active Pass (Tap to Cancel Preview)" else "Activate ${tier.title} Club Pass",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
