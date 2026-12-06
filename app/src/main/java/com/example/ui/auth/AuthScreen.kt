package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.TableSurface
import com.example.ui.game.TableSurfaceBackdrop
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand

@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        TableSurfaceBackdrop(surface = TableSurface.WALNUT)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 460.dp)
            ) {
                // Handcrafted ivory & brass emblem
                Canvas(modifier = Modifier.size(104.dp)) {
                    val w = size.width
                    val pad = w * 0.14f
                    val die = w - pad * 2f
                    drawRoundRect(
                        color = Color(0x66000000),
                        topLeft = Offset(pad + 4f, pad + 7f),
                        size = Size(die, die),
                        cornerRadius = CornerRadius(die * 0.24f)
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(ChampagneGold, AntiqueBrass)),
                        topLeft = Offset(pad, pad),
                        size = Size(die, die),
                        cornerRadius = CornerRadius(die * 0.24f)
                    )
                    val inset = die * 0.08f
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFFFFFDF7), Color(0xFFE3D2AF))),
                        topLeft = Offset(pad + inset, pad + inset),
                        size = Size(die - inset * 2f, die - inset * 2f),
                        cornerRadius = CornerRadius(die * 0.18f)
                    )
                    drawRoundRect(
                        color = BurnishedGold.copy(alpha = 0.55f),
                        topLeft = Offset(pad + inset, pad + inset),
                        size = Size(die - inset * 2f, die - inset * 2f),
                        cornerRadius = CornerRadius(die * 0.18f),
                        style = Stroke(width = 1.6f)
                    )
                    val p = die * 0.24f
                    val cx = w / 2f
                    val cy = w / 2f
                    listOf(
                        Offset(cx - p, cy - p),
                        Offset(cx + p, cy - p),
                        Offset(cx - p, cy + p),
                        Offset(cx + p, cy + p)
                    ).forEach {
                        drawCircle(WalnutDark, radius = die * 0.078f, center = it)
                    }
                    drawCircle(BurnishedGold, radius = die * 0.115f, center = Offset(cx, cy))
                    drawCircle(CrimsonSeat, radius = die * 0.088f, center = Offset(cx, cy))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.auth_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.auth_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = BurnishedGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.auth_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = WarmSand,
                    textAlign = TextAlign.Center
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = EspressoCard.copy(alpha = 0.94f)),
                border = BorderStroke(1.2.dp, LeatherBorder),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFFF8A80),
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = onGoogleSignInClick,
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = WalnutDark,
                            disabledContainerColor = AntiqueBrass.copy(alpha = 0.55f),
                            disabledContentColor = WarmIvory
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = WalnutDark,
                                    strokeWidth = 2.2.dp
                                )
                                Text(
                                    text = stringResource(R.string.auth_signing_in),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Canvas(modifier = Modifier.size(22.dp)) {
                                    val c = Offset(size.width / 2f, size.height / 2f)
                                    val r = size.minDimension * 0.46f
                                    drawCircle(Color.White, radius = r + 2f, center = c)
                                    val stroke = Stroke(width = r * 0.42f)
                                    val arcR = r * 0.68f
                                    val topLeft = Offset(c.x - arcR, c.y - arcR)
                                    val arcSize = Size(arcR * 2f, arcR * 2f)
                                    drawArc(Color(0xFFEA4335), -145f, 95f, false, topLeft, arcSize, style = stroke)
                                    drawArc(Color(0xFFFBBC05), 145f, 70f, false, topLeft, arcSize, style = stroke)
                                    drawArc(Color(0xFF34A853), 42f, 103f, false, topLeft, arcSize, style = stroke)
                                    drawArc(Color(0xFF4285F4), -12f, 54f, false, topLeft, arcSize, style = stroke)
                                    drawLine(
                                        color = Color(0xFF4285F4),
                                        start = Offset(c.x, c.y),
                                        end = Offset(c.x + arcR + r * 0.16f, c.y),
                                        strokeWidth = r * 0.36f
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.auth_sign_in_google),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.auth_cloud_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSand.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
