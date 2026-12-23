package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OpeningLine
import com.example.data.OpeningStartGroup
import com.example.data.RepertoireRepository
import com.example.domain.RuleVariant
import com.example.ui.DamaUiState
import com.example.ui.OpeningExplorerState
import com.example.ui.components.CheckersBoard
import com.example.ui.components.RuleTagChip
import com.example.ui.components.variantAccentColor
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.CinnabarGlow
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.IvoryAlabaster
import com.example.ui.theme.TrapAlert
import com.example.ui.theme.TrapSuccess
import com.example.ui.theme.WalnutBorder
import com.example.ui.theme.WalnutElevated
import com.example.ui.theme.WalnutSurface

@Composable
fun OpeningsScreen(
    uiState: DamaUiState,
    onSelectStartGroup: (OpeningStartGroup?) -> Unit,
    onSelectOpening: (OpeningLine) -> Unit,
    onCloseExplorer: () -> Unit,
    onSetMistakeMode: (Boolean) -> Unit,
    onStepTo: (Int) -> Unit,
    onFlipBoard: () -> Unit,
    onToggleMastered: (String) -> Unit,
    onPracticeFromHere: () -> Unit,
    modifier: Modifier = Modifier
) {
    val explorer = uiState.openingExplorer
    if (explorer != null) {
        BackHandler(onBack = onCloseExplorer)
        OpeningExplorerView(
            explorer = explorer,
            isMastered = explorer.opening.id in uiState.prefs.masteredOpenings,
            showSquareNumbers = uiState.prefs.showSquareNumbers,
            onBack = onCloseExplorer,
            onSetMistakeMode = onSetMistakeMode,
            onStepTo = onStepTo,
            onFlipBoard = onFlipBoard,
            onToggleMastered = { onToggleMastered(explorer.opening.id) },
            onPracticeFromHere = onPracticeFromHere,
            modifier = modifier
        )
        return
    }

    val allOpenings = RepertoireRepository.openings
    val selectedGroup = uiState.openingFilterStartGroup
    val groupsToShow = if (selectedGroup != null) listOf(selectedGroup) else OpeningStartGroup.entries

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EspressoVoid)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "7 Opening Starts",
                    style = MaterialTheme.typography.headlineLarge,
                    color = IvoryAlabaster
                )
                Text(
                    text = "${allOpenings.size} variations across all 7 legal first moves · ${allOpenings.count { it.mistake != null }} mistakes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            RuleTagChip("ዳማ", BrassGold)
        }
        Spacer(Modifier.height(12.dp))

        // Horizontal 7-Opening Start Category Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StartGroupFilterPill(
                label = "All (${allOpenings.size})",
                selected = selectedGroup == null,
                onClick = { onSelectStartGroup(null) },
                testTag = "opening_group_all"
            )
            OpeningStartGroup.entries.forEach { group ->
                val count = allOpenings.count { it.startGroup == group }
                StartGroupFilterPill(
                    label = "${group.notation} ($count)",
                    selected = selectedGroup == group,
                    onClick = { onSelectStartGroup(group) },
                    testTag = "opening_group_${group.notation.replace("-", "_")}"
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            groupsToShow.forEach { group ->
                val variations = allOpenings.filter { it.startGroup == group }
                item(key = "header_${group.name}") {
                    OpeningGroupHeader(group = group, count = variations.size)
                }
                items(variations, key = { it.id }) { opening ->
                    val mastered = opening.id in uiState.prefs.masteredOpenings
                    OpeningCard(
                        opening = opening,
                        mastered = mastered,
                        onClick = { onSelectOpening(opening) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StartGroupFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) BrassGold else WalnutSurface)
            .border(
                width = 1.dp,
                color = if (selected) BrassGold else WalnutBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (selected) EspressoVoid else IvoryAlabaster,
            maxLines = 1
        )
    }
}

@Composable
private fun OpeningGroupHeader(
    group: OpeningStartGroup,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = BrassLight
            )
            Text(
                text = group.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        RuleTagChip("$count var.", BrassGold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpeningCard(
    opening: OpeningLine,
    mastered: Boolean,
    onClick: () -> Unit
) {
    val accent = variantAccentColor(opening.variant)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WalnutSurface)
            .border(
                width = 1.dp,
                color = if (mastered) TrapSuccess.copy(alpha = 0.55f) else WalnutBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("opening_card_${opening.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RuleTagChip(opening.startGroup.notation, accent)
                RuleTagChip(opening.variationLabel, BrassLight)
                if (opening.mistake != null) {
                    RuleTagChip("Mistake", CinnabarGlow)
                }
            }
            if (mastered) {
                Spacer(Modifier.width(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Mastered", tint = TrapSuccess, modifier = Modifier.size(16.dp))
                    Text("Mastered", style = MaterialTheme.typography.labelSmall, color = TrapSuccess)
                }
            }
        }
        Text(
            text = opening.name,
            style = MaterialTheme.typography.headlineMedium,
            color = IvoryAlabaster
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(WalnutElevated)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = opening.fullNotation,
                style = MaterialTheme.typography.labelMedium,
                color = BrassLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = opening.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OpeningExplorerView(
    explorer: OpeningExplorerState,
    isMastered: Boolean,
    showSquareNumbers: Boolean,
    onBack: () -> Unit,
    onSetMistakeMode: (Boolean) -> Unit,
    onStepTo: (Int) -> Unit,
    onFlipBoard: () -> Unit,
    onToggleMastered: () -> Unit,
    onPracticeFromHere: () -> Unit,
    modifier: Modifier = Modifier
) {
    val opening = explorer.opening
    val accent = variantAccentColor(opening.variant)
    val mistake = opening.mistake
    val activeCount = explorer.activeStates.size
    val activeIndex = explorer.activeStepIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EspressoVoid)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("opening_explorer_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = IvoryAlabaster)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = opening.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryAlabaster,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${opening.variant.displayName} · ${opening.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
            }
            IconButton(onClick = onToggleMastered, modifier = Modifier.testTag("opening_master_toggle")) {
                Icon(
                    imageVector = if (isMastered) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Mark opening mastered",
                    tint = if (isMastered) TrapSuccess else BrassLight
                )
            }
        }

        // Main Line vs Common Mistake Toggle
        if (mistake != null && explorer.mistakeMoves.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WalnutSurface)
                    .border(1.dp, WalnutBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (!explorer.showingMistake) BrassGold else Color.Transparent)
                        .clickable { onSetMistakeMode(false) }
                        .testTag("opening_mode_main"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Main Line",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (!explorer.showingMistake) EspressoVoid else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (explorer.showingMistake) CinnabarGlow.copy(alpha = 0.24f) else Color.Transparent)
                        .border(
                            width = if (explorer.showingMistake) 1.dp else 0.dp,
                            color = if (explorer.showingMistake) CinnabarGlow else Color.Transparent,
                            shape = RoundedCornerShape(9.dp)
                        )
                        .clickable { onSetMistakeMode(true) }
                        .testTag("opening_mode_mistake"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (explorer.showingMistake) CinnabarGlow else TrapAlert,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "Show Mistake",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (explorer.showingMistake) CinnabarGlow else TrapAlert
                        )
                    }
                }
            }
        }

        // Interactive Board
        CheckersBoard(
            state = explorer.currentBoard,
            selectedSquare = null,
            legalMovesForSelected = emptyList(),
            mandatoryOriginSquares = emptySet(),
            lastMove = explorer.lastMove,
            mistakeMove = explorer.mistakeMoveHighlight,
            hintMove = null,
            showSquareNumbers = showSquareNumbers,
            flipped = explorer.flipped,
            onSquareTap = {},
            interactive = false,
            modifier = Modifier.fillMaxWidth()
        )

        // Move Step Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(WalnutSurface)
                .border(1.dp, if (explorer.showingMistake) CinnabarGlow.copy(alpha = 0.5f) else WalnutBorder, RoundedCornerShape(12.dp))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (explorer.showingMistake && mistake != null) {
                StepChip("Before", active = activeIndex == 0, onClick = { onStepTo(0) })
                StepChip(
                    label = "?? ${mistake.blunderNotation}",
                    active = activeIndex == 1,
                    accentOverride = CinnabarGlow,
                    onClick = { onStepTo(1) }
                )
                mistake.punishLine.forEachIndexed { pIdx, pStep ->
                    val target = pIdx + 2
                    if (target < activeCount) {
                        StepChip(
                            label = "Punish ${pIdx + 1}: ${pStep.notation}",
                            active = activeIndex == target,
                            accentOverride = TrapAlert,
                            onClick = { onStepTo(target) }
                        )
                    }
                }
            } else {
                StepChip("Start", active = activeIndex == 0, onClick = { onStepTo(0) })
                opening.steps.forEachIndexed { idx, step ->
                    val targetStep = idx + 1
                    if (targetStep < activeCount) {
                        StepChip(
                            label = "${idx + 1}. ${step.notation}",
                            active = activeIndex == targetStep,
                            onClick = { onStepTo(targetStep) }
                        )
                    }
                }
            }
        }

        // Playback Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onStepTo(0) },
                enabled = activeIndex > 0,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(WalnutSurface)
                    .border(1.dp, WalnutBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = stringResource(R.string.cd_reset_line), tint = BrassLight)
            }
            OutlinedButton(
                onClick = { onStepTo(activeIndex - 1) },
                enabled = activeIndex > 0,
                border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("opening_prev_step")
            ) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = stringResource(R.string.cd_step_back))
                Spacer(Modifier.width(4.dp))
                Text("Prev")
            }
            Button(
                onClick = { onStepTo(activeIndex + 1) },
                enabled = activeIndex < activeCount - 1,
                colors = ButtonDefaults.buttonColors(containerColor = if (explorer.showingMistake) CinnabarGlow else BrassGold, contentColor = EspressoVoid),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("opening_next_step")
            ) {
                Text("Next", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Rounded.ChevronRight, contentDescription = stringResource(R.string.cd_step_forward))
            }
            IconButton(
                onClick = onFlipBoard,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(WalnutSurface)
                    .border(1.dp, WalnutBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Rounded.FlipCameraAndroid, contentDescription = stringResource(R.string.cd_flip_board), tint = IvoryAlabaster)
            }
        }

        // Commentary Box
        val boxAccent = if (explorer.showingMistake) CinnabarGlow else accent
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (explorer.showingMistake) CinnabarGlow.copy(alpha = 0.12f) else WalnutSurface)
                .border(1.dp, boxAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = when {
                    explorer.showingMistake && mistake != null -> "Common Mistake · ${mistake.title}"
                    activeIndex == 0 -> "Opening Overview"
                    else -> "Move $activeIndex · ${opening.steps[activeIndex - 1].notation}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = boxAccent
            )
            Text(
                text = explorer.currentCommentary,
                style = MaterialTheme.typography.bodyMedium,
                color = IvoryAlabaster
            )
            if (explorer.showingMistake && mistake != null) {
                Text(
                    text = "Lesson: ${mistake.takeaway}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = BrassLight
                )
            }
        }

        // Key Idea & Danger Warning
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TipBox(
                title = "Key Plan",
                body = opening.keyIdea,
                accent = TrapSuccess,
                icon = Icons.Rounded.Lightbulb,
                modifier = Modifier.weight(1f)
            )
            TipBox(
                title = "Watch Out",
                body = opening.dangerWarning,
                accent = TrapAlert,
                icon = Icons.Rounded.WarningAmber,
                modifier = Modifier.weight(1f)
            )
        }

        // Practice From Position CTA
        Button(
            onClick = onPracticeFromHere,
            colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EspressoVoid),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("opening_practice_button")
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Play From This Position", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun StepChip(
    label: String,
    active: Boolean,
    accentOverride: Color? = null,
    onClick: () -> Unit
) {
    val activeAccent = accentOverride ?: BrassGold
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) activeAccent.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                width = if (active) 1.dp else 0.dp,
                color = if (active) activeAccent else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = when {
                active && accentOverride != null -> accentOverride
                active -> BrassLight
                accentOverride != null -> accentOverride.copy(alpha = 0.8f)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1
        )
    }
}

@Composable
private fun TipBox(
    title: String,
    body: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WalnutSurface)
            .border(1.dp, WalnutBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = accent)
        }
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
