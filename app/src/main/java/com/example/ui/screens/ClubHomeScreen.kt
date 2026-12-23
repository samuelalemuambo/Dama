package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RepertoireRepository
import com.example.domain.RuleVariant
import com.example.ui.DamaUiState
import com.example.ui.components.BrassHairline
import com.example.ui.components.RuleTagChip
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.CinnabarGlow
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.EthiopianGold
import com.example.ui.theme.IvoryAlabaster
import com.example.ui.theme.TrapAlert
import com.example.ui.theme.TrapSuccess
import com.example.ui.theme.WalnutBorder
import com.example.ui.theme.WalnutElevated
import com.example.ui.theme.WalnutSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClubHomeScreen(
    uiState: DamaUiState,
    onPlayVariant: (RuleVariant) -> Unit,
    onOpenOpenings: (RuleVariant) -> Unit,
    onOpenTraps: (RuleVariant) -> Unit,
    onOpenAllTraps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalOpenings = RepertoireRepository.openings.size
    val masteredCount = uiState.prefs.masteredOpenings.size
    val mistakeCount = RepertoireRepository.openings.count { it.mistake != null }
    val totalTraps = RepertoireRepository.traps.size
    val solvedCount = uiState.prefs.solvedTraps.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(EspressoVoid),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_salon),
                    contentDescription = "Handcrafted wooden Ethiopian Dama board",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    EspressoVoid.copy(alpha = 0.25f),
                                    EspressoVoid.copy(alpha = 0.62f),
                                    EspressoVoid
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    RuleTagChip(
                        text = "ETHIOPIAN DAMA · ዳማ",
                        accent = EthiopianGold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Dama Club",
                        style = MaterialTheme.typography.displayLarge,
                        color = IvoryAlabaster
                    )
                    Text(
                        text = "Classic double-corner-left Dama with openings, mistake lessons, traps & game analysis.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryAlabaster.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onPlayVariant(RuleVariant.ETHIOPIAN) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassGold,
                                contentColor = EspressoVoid
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hero_play_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Play Dama", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                        OutlinedButton(
                            onClick = onOpenAllTraps,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BrassLight.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryAlabaster),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hero_traps_button")
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, modifier = Modifier.size(17.dp), tint = BrassLight)
                            Spacer(Modifier.width(6.dp))
                            Text("Traps", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Mastery Progress Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MasteryStatCard(
                    title = "Openings",
                    value = "$masteredCount / $totalOpenings",
                    subtitle = "$mistakeCount with mistakes",
                    progress = if (totalOpenings > 0) masteredCount.toFloat() / totalOpenings else 0f,
                    accent = BrassGold,
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    onClick = { onOpenOpenings(RuleVariant.ETHIOPIAN) },
                    modifier = Modifier.weight(1f).testTag("stat_openings_card")
                )
                MasteryStatCard(
                    title = "Traps",
                    value = "$solvedCount / $totalTraps",
                    subtitle = "Solved shots",
                    progress = if (totalTraps > 0) solvedCount.toFloat() / totalTraps else 0f,
                    accent = TrapSuccess,
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = onOpenAllTraps,
                    modifier = Modifier.weight(1f).testTag("stat_traps_card")
                )
            }
        }

        // Featured Ethiopian Dama Heritage Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(WalnutSurface)
                    .border(1.dp, EthiopianGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    .clickable { onPlayVariant(RuleVariant.ETHIOPIAN) }
                    .testTag("ethiopian_showcase_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_variant_ethiopian),
                        contentDescription = "Hand-carved Ethiopian wooden Dama pieces",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, WalnutSurface.copy(alpha = 0.9f))
                                )
                            )
                    )
                    Text(
                        text = "ዳማ · Tankegna Rules",
                        style = MaterialTheme.typography.labelMedium,
                        color = EthiopianGold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ethiopian Dama Board & Rules",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryAlabaster
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RuleTagChip("Double Corner Left", EthiopianGold)
                        RuleTagChip("Flying Kings", BrassLight)
                        RuleTagChip("No Majority Rule", CinnabarGlow)
                    }
                    RuleVariant.ETHIOPIAN.keyRules.forEach { rule ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("•", color = EthiopianGold, style = MaterialTheme.typography.bodySmall)
                            Text(rule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    BrassHairline()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenOpenings(RuleVariant.ETHIOPIAN) },
                            border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("$totalOpenings Openings", style = MaterialTheme.typography.labelLarge, color = IvoryAlabaster, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onOpenTraps(RuleVariant.ETHIOPIAN) },
                            border = androidx.compose.foundation.BorderStroke(1.dp, EthiopianGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("$totalTraps Traps", style = MaterialTheme.typography.labelLarge, color = EthiopianGold, maxLines = 1)
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = EthiopianGold, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MasteryStatCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(WalnutSurface)
            .border(1.dp, WalnutBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Text(value, style = MaterialTheme.typography.headlineLarge, color = IvoryAlabaster)
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = accent,
            trackColor = WalnutElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
        )
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
