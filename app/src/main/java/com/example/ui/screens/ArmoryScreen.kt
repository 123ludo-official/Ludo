package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerProfile
import com.example.engine.BoardTheme
import com.example.engine.CosmeticCatalog
import com.example.engine.CosmeticCategory
import com.example.engine.DiceSkin
import com.example.engine.TokenSkin
import com.example.ui.components.CurrencyPill
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedOak
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSeat
import com.example.ui.theme.DiamondSapphire
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand

@Composable
fun ArmoryScreen(
    profile: PlayerProfile,
    onExchangeCoins: () -> Unit,
    onBuyOrEquip: (category: String, id: String, priceGems: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var category by remember { mutableStateOf(CosmeticCategory.DICE) }
    val ownedSet = profile.ownedCosmetics.toSet()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.armory_title),
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CurrencyPill(isGems = false, amount = profile.coins)
                CurrencyPill(isGems = true, amount = profile.gems)
            }
        }

        // Coins -> Diamonds Exchange Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, DiamondSapphire.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mint Treasury Exchange",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory
                    )
                    Text(
                        text = "Convert surplus club coins into Diamonds",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSand
                    )
                }
                Button(
                    onClick = onExchangeCoins,
                    enabled = profile.coins >= 1000,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiamondSapphire,
                        contentColor = WalnutDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("exchange_coins_btn")
                ) {
                    Text(text = "1K -> 10 Gems", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Category Tabs
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CosmeticCategory.entries.forEach { cat ->
                val active = cat == category
                Surface(
                    color = if (active) BurnishedGold else EspressoCard,
                    border = BorderStroke(1.dp, if (active) ChampagneGold else LeatherBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("armory_tab_${cat.name.lowercase()}")
                        .clickable { category = cat }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) WalnutDark else WarmIvory,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Items Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f).widthIn(max = 620.dp)
        ) {
            when (category) {
                CosmeticCategory.DICE -> {
                    items(CosmeticCatalog.diceSkins, key = { it.id }) { item ->
                        val owned = item.id in ownedSet || item.priceGems == 0
                        val equipped = profile.equippedDice == item.id
                        ArmoryItemCard(
                            id = item.id,
                            name = item.name,
                            tag = item.materialTag,
                            priceGems = item.priceGems,
                            owned = owned,
                            equipped = equipped,
                            canAfford = profile.gems >= item.priceGems,
                            onAction = { onBuyOrEquip("dice", item.id, item.priceGems) },
                            preview = { DicePreviewCanvas(item) }
                        )
                    }
                }
                CosmeticCategory.TOKEN -> {
                    items(CosmeticCatalog.tokenSkins, key = { it.id }) { item ->
                        val owned = item.id in ownedSet || item.priceGems == 0
                        val equipped = profile.equippedToken == item.id
                        ArmoryItemCard(
                            id = item.id,
                            name = item.name,
                            tag = item.finishTag,
                            priceGems = item.priceGems,
                            owned = owned,
                            equipped = equipped,
                            canAfford = profile.gems >= item.priceGems,
                            onAction = { onBuyOrEquip("token", item.id, item.priceGems) },
                            preview = { TokenPreviewCanvas(item) }
                        )
                    }
                }
                CosmeticCategory.THEME -> {
                    items(CosmeticCatalog.boardThemes, key = { it.id }) { item ->
                        val owned = item.id in ownedSet || item.priceGems == 0
                        val equipped = profile.equippedTheme == item.id
                        ArmoryItemCard(
                            id = item.id,
                            name = item.name,
                            tag = "Artisan Wood",
                            priceGems = item.priceGems,
                            owned = owned,
                            equipped = equipped,
                            canAfford = profile.gems >= item.priceGems,
                            onAction = { onBuyOrEquip("theme", item.id, item.priceGems) },
                            preview = { BoardPreviewCanvas(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArmoryItemCard(
    id: String,
    name: String,
    tag: String,
    priceGems: Int,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit,
    preview: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (equipped) BurnishedOak.copy(alpha = 0.94f) else EspressoSurface.copy(alpha = 0.92f)
        ),
        border = BorderStroke(if (equipped) 1.6.dp else 1.dp, if (equipped) ChampagneGold else LeatherBorder),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            preview()
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = WarmIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = WarmSand
            )
            Spacer(modifier = Modifier.height(2.dp))
            Button(
                onClick = onAction,
                enabled = !equipped && (owned || canAfford),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        equipped -> EmeraldSeat
                        owned -> BurnishedGold
                        else -> DiamondSapphire
                    },
                    contentColor = WalnutDark,
                    disabledContainerColor = if (equipped) EmeraldSeat.copy(alpha = 0.85f) else EspressoCard,
                    disabledContentColor = if (equipped) WarmIvory else WarmSand.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("armory_btn_$id")
            ) {
                Text(
                    text = when {
                        equipped -> stringResource(R.string.armory_equipped)
                        owned -> stringResource(R.string.armory_equip)
                        else -> "$priceGems Gems"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DicePreviewCanvas(skin: DiceSkin) {
    Canvas(modifier = Modifier.size(64.dp)) {
        val w = size.minDimension
        drawRoundRect(
            brush = Brush.linearGradient(listOf(skin.faceLight, skin.faceDark)),
            topLeft = Offset(4f, 4f),
            size = Size(w - 8f, w - 8f),
            cornerRadius = CornerRadius(14f)
        )
        drawRoundRect(
            color = skin.bevelColor,
            topLeft = Offset(4f, 4f),
            size = Size(w - 8f, w - 8f),
            cornerRadius = CornerRadius(14f),
            style = Stroke(width = 2.4f)
        )
        val c = w / 2f
        val d = w * 0.22f
        listOf(
            Offset(c - d, c - d),
            Offset(c + d, c - d),
            Offset(c - d, c + d),
            Offset(c + d, c + d)
        ).forEach { drawCircle(skin.pipColor, radius = w * 0.068f, center = it) }
        drawCircle(skin.centerPipColor, radius = w * 0.085f, center = Offset(c, c))
    }
}

@Composable
private fun TokenPreviewCanvas(skin: TokenSkin) {
    Canvas(modifier = Modifier.size(64.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.38f
        drawCircle(Brush.verticalGradient(listOf(skin.rimColor, WalnutDark)), radius = r, center = c)
        drawCircle(
            Brush.radialGradient(listOf(Color.White.copy(alpha = 0.35f), CrimsonSeat, WalnutDark)),
            radius = r * 0.84f,
            center = c
        )
        drawCircle(skin.rimColor, radius = r * 0.56f, center = c, style = Stroke(2f))
        drawCircle(skin.rimColor, radius = r * 0.22f, center = c)
    }
}

@Composable
private fun BoardPreviewCanvas(theme: BoardTheme) {
    Canvas(modifier = Modifier.size(64.dp)) {
        val w = size.minDimension
        drawRoundRect(
            brush = Brush.linearGradient(listOf(theme.frameLight, theme.frameDark)),
            topLeft = Offset.Zero,
            size = Size(w, w),
            cornerRadius = CornerRadius(10f)
        )
        val pad = 7f
        val q = (w - pad * 2f) * 0.38f
        drawRect(theme.ivoryTileTop, Offset(pad, pad), Size(w - pad * 2f, w - pad * 2f))
        drawRect(theme.seatColors[0], Offset(pad, pad), Size(q, q))
        drawRect(theme.seatColors[1], Offset(w - pad - q, pad), Size(q, q))
        drawRect(theme.seatColors[2], Offset(w - pad - q, w - pad - q), Size(q, q))
        drawRect(theme.seatColors[3], Offset(pad, w - pad - q), Size(q, q))
        drawRoundRect(theme.trimBrass, Offset(3f, 3f), Size(w - 6f, w - 6f), CornerRadius(8f), style = Stroke(2f))
    }
}
