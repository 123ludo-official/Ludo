package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.engine.GameVariant
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedOak
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSeat
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.SaffronSeat
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand

@Composable
fun RulesDialog(
    initialVariant: GameVariant,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var tab by remember { mutableStateOf(initialVariant) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = EspressoSurface),
            border = BorderStroke(1.5.dp, BurnishedGold.copy(alpha = 0.6f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tabletop Rulebook",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("rules_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.close_cd),
                            tint = WarmSand
                        )
                    }
                }

                // Variant Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameVariant.entries.forEach { v ->
                        val active = v == tab
                        Surface(
                            color = if (active) BurnishedOak else EspressoCard,
                            border = BorderStroke(1.dp, if (active) ChampagneGold else LeatherBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("rules_tab_${v.key}")
                                .clickable { tab = v }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = v.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ChampagneGold else WarmSand,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Visual Tactile Diagram
                Surface(
                    color = EspressoCard,
                    border = BorderStroke(1.dp, LeatherBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .padding(14.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        when (tab) {
                            GameVariant.CLASSIC -> {
                                // Die showing 6 -> Pawn leaves nest to Start Star
                                drawRoundRect(
                                    color = WarmIvory,
                                    topLeft = Offset(10f, h * 0.2f),
                                    size = Size(54f, 54f),
                                    cornerRadius = CornerRadius(12f)
                                )
                                drawCircle(WalnutDark, 5f, Offset(25f, h * 0.2f + 16f))
                                drawCircle(WalnutDark, 5f, Offset(49f, h * 0.2f + 16f))
                                drawCircle(WalnutDark, 5f, Offset(25f, h * 0.2f + 27f))
                                drawCircle(WalnutDark, 5f, Offset(49f, h * 0.2f + 27f))
                                drawCircle(WalnutDark, 5f, Offset(25f, h * 0.2f + 38f))
                                drawCircle(WalnutDark, 5f, Offset(49f, h * 0.2f + 38f))

                                drawLine(ChampagneGold, Offset(78f, h * 0.5f), Offset(w * 0.48f, h * 0.5f), 4f, cap = StrokeCap.Round)
                                drawCircle(CrimsonSeat, 22f, Offset(w * 0.62f, h * 0.5f))
                                drawCircle(ChampagneGold, 22f, Offset(w * 0.62f, h * 0.5f), style = Stroke(3f))
                                drawLine(ChampagneGold, Offset(w * 0.72f, h * 0.5f), Offset(w - 40f, h * 0.5f), 4f, cap = StrokeCap.Round)
                                drawCircle(EmeraldSeat, 18f, Offset(w - 22f, h * 0.5f))
                            }
                            GameVariant.ARROW -> {
                                // Track squares + +1 / +4 slide arc
                                val cell = 48f
                                val startX = (w - cell * 5) / 2f
                                val y = h * 0.35f
                                for (i in 0..4) {
                                    drawRoundRect(
                                        color = if (i == 0 || i == 4) BurnishedGold.copy(alpha = 0.28f) else WarmIvory.copy(alpha = 0.14f),
                                        topLeft = Offset(startX + i * (cell + 6f), y),
                                        size = Size(cell, cell),
                                        cornerRadius = CornerRadius(8f)
                                    )
                                }
                                drawCircle(CrimsonSeat, 14f, Offset(startX + cell * 0.5f, y + cell * 0.5f))
                                drawLine(
                                    color = ChampagneGold,
                                    start = Offset(startX + cell * 0.9f, y + 6f),
                                    end = Offset(startX + 4 * (cell + 6f) + cell * 0.3f, y + 6f),
                                    strokeWidth = 4.5f,
                                    cap = StrokeCap.Round
                                )
                                drawCircle(ChampagneGold, 10f, Offset(startX + 4 * (cell + 6f) + cell * 0.5f, y + cell * 0.5f))
                            }
                            GameVariant.QUICK -> {
                                // 1 Pawn pre-deployed + Capture -> Home Unlocked
                                drawCircle(CrimsonSeat, 20f, Offset(w * 0.22f, h * 0.5f))
                                drawLine(ChampagneGold, Offset(w * 0.30f, h * 0.5f), Offset(w * 0.46f, h * 0.5f), 4f)
                                drawCircle(SaffronSeat, 20f, Offset(w * 0.52f, h * 0.5f))
                                drawCircle(Color(0x88FF5252), 28f, Offset(w * 0.52f, h * 0.5f), style = Stroke(3f))
                                drawLine(ChampagneGold, Offset(w * 0.62f, h * 0.5f), Offset(w * 0.78f, h * 0.5f), 4f)
                                drawRoundRect(EmeraldSeat, Offset(w * 0.82f, h * 0.28f), Size(38f, 38f), CornerRadius(8f))
                            }
                            GameVariant.MASTER -> {
                                // 4 Pawns + Capture required for Home Lock
                                for (i in 0..3) {
                                    drawCircle(CrimsonSeat, 12f, Offset(24f + i * 28f, h * 0.5f))
                                }
                                drawLine(ChampagneGold, Offset(138f, h * 0.5f), Offset(w * 0.62f, h * 0.5f), 4f)
                                drawCircle(SaffronSeat, 18f, Offset(w * 0.68f, h * 0.5f))
                                drawCircle(ChampagneGold, 24f, Offset(w * 0.68f, h * 0.5f), style = Stroke(2.5f))
                                drawRoundRect(BurnishedGold, Offset(w - 50f, h * 0.30f), Size(36f, 36f), CornerRadius(8f))
                            }
                        }
                    }
                }

                HorizontalDivider(color = LeatherBorder)

                val bullets = when (tab) {
                    GameVariant.CLASSIC -> listOf(
                        "Roll a 6 to deploy a pawn onto your starting star.",
                        "Rolling 6 grants a bonus cast (three consecutive 6s forfeit all three rolls).",
                        "Safe stars protect all pawns from capture.",
                        "Reach exact count 56 in the center court with all 4 pawns to win."
                    )
                    GameVariant.ARROW -> listOf(
                        "Corner Arrows propel pawns +1 tile forward with a bonus cast.",
                        "Mid-Track Shortcut Arrows launch pawns +4 tiles forward.",
                        "Arrival Arrow at step 48 guides pawns straight into the home lane.",
                        "Temporary Shield: 2 or more opponent pawns stacked on an arrow cell cannot be captured."
                    )
                    GameVariant.QUICK -> listOf(
                        "One pawn starts deployed on your opening star for rapid matches.",
                        "Capture at least one opponent pawn to unlock your home stretch.",
                        "First player to bring 1 pawn cleanly to the center court wins."
                    )
                    GameVariant.MASTER -> listOf(
                        "Full 4-pawn tactical marathon with locked home lanes.",
                        "You must record at least one capture before entering your home lane.",
                        "All 4 pawns must reach the center court by exact count to claim victory."
                    )
                }

                bullets.forEach { line ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("◆", color = BurnishedGold, style = MaterialTheme.typography.labelMedium)
                        Text(line, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = WalnutDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(text = stringResource(R.string.close_cd), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
