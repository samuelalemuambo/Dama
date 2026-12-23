package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RepertoireRepository
import com.example.data.TrapPuzzle
import com.example.domain.RuleVariant
import com.example.ui.DamaUiState
import com.example.ui.FeedbackTone
import com.example.ui.TrapTrainerState
import com.example.ui.components.CheckersBoard
import com.example.ui.components.RuleTagChip
import com.example.ui.components.VariantPillSelector
import com.example.ui.components.variantAccentColor
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.IvoryAlabaster
import com.example.ui.theme.TrapAlert
import com.example.ui.theme.TrapSuccess
import com.example.ui.theme.WalnutBorder
import com.example.ui.theme.WalnutSurface

@Composable
fun TrapsScreen(
    uiState: DamaUiState,
    onFilterVariant: (RuleVariant?) -> Unit,
    onSelectTrap: (TrapPuzzle) -> Unit,
    onCloseTrap: () -> Unit,
    onSquareTap: (Int) -> Unit,
    onHint: () -> Unit,
    onReset: () -> Unit,
    onFlip: () -> Unit,
    onNextTrap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trainer = uiState.trapTrainer
    if (trainer != null) {
        BackHandler(onBack = onCloseTrap)
        TrapTrainerView(
            trainer = trainer,
            showSquareNumbers = uiState.prefs.showSquareNumbers,
            onBack = onCloseTrap,
            onSquareTap = onSquareTap,
            onHint = onHint,
            onReset = onReset,
            onFlip = onFlip,
            onNextTrap = onNextTrap,
            modifier = modifier
        )
        return
    }

    val traps = RepertoireRepository.traps
    val solvedSet = uiState.prefs.solvedTraps

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EspressoVoid)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ethiopian Dama Traps",
                    style = MaterialTheme.typography.headlineLarge,
                    color = IvoryAlabaster
                )
                Text(
                    text = "Double-corner pitches, backward snaps, flying kings & multi-jump tactics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            RuleTagChip(
                text = "${solvedSet.size}/${traps.size}",
                accent = TrapSuccess
            )
        }
        Spacer(Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(traps, key = { it.id }) { trap ->
                TrapCard(
                    trap = trap,
                    solved = trap.id in solvedSet,
                    onClick = { onSelectTrap(trap) }
                )
            }
        }
    }
}

@Composable
private fun TrapCard(
    trap: TrapPuzzle,
    solved: Boolean,
    onClick: () -> Unit
) {
    val accent = variantAccentColor(trap.variant)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WalnutSurface)
            .border(
                width = 1.dp,
                color = if (solved) TrapSuccess.copy(alpha = 0.55f) else WalnutBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("trap_card_${trap.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RuleTagChip(trap.motif, TrapAlert)
                RuleTagChip(trap.difficulty.label, accent)
            }
            if (solved) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Solved", tint = TrapSuccess, modifier = Modifier.size(18.dp))
            } else {
                Text(trap.difficulty.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = trap.title,
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryAlabaster,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = accent)
        }
        Text(
            text = trap.prompt,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TrapTrainerView(
    trainer: TrapTrainerState,
    showSquareNumbers: Boolean,
    onBack: () -> Unit,
    onSquareTap: (Int) -> Unit,
    onHint: () -> Unit,
    onReset: () -> Unit,
    onFlip: () -> Unit,
    onNextTrap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trap = trainer.trap
    val accent = variantAccentColor(trap.variant)
    val haptics = LocalHapticFeedback.current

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("trap_trainer_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = IvoryAlabaster)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trap.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryAlabaster,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${trap.variant.displayName} · ${trap.motif}",
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
            }
            IconButton(onClick = onFlip) {
                Icon(Icons.Rounded.FlipCameraAndroid, contentDescription = stringResource(R.string.cd_flip_board), tint = IvoryAlabaster)
            }
        }

        // Feedback Banner
        val bannerAccent = when (trainer.feedbackTone) {
            FeedbackTone.SUCCESS -> TrapSuccess
            FeedbackTone.ERROR -> TrapAlert
            FeedbackTone.NEUTRAL -> accent
        }
        val bannerIcon = when (trainer.feedbackTone) {
            FeedbackTone.SUCCESS -> Icons.Rounded.AutoAwesome
            FeedbackTone.ERROR -> Icons.Rounded.ErrorOutline
            FeedbackTone.NEUTRAL -> Icons.Rounded.Lightbulb
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(bannerAccent.copy(alpha = 0.14f))
                .border(1.dp, bannerAccent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(bannerIcon, contentDescription = null, tint = bannerAccent, modifier = Modifier.size(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = when {
                        trainer.isCompleted -> "Trap Solved!"
                        trainer.feedbackTone == FeedbackTone.ERROR -> "Try Again"
                        trainer.feedbackTone == FeedbackTone.SUCCESS -> "Great Move!"
                        else -> "Your Turn (${trap.playerColor.displayName})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = bannerAccent
                )
                Text(
                    text = trainer.feedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryAlabaster
                )
            }
        }

        // Board
        CheckersBoard(
            state = trainer.board,
            selectedSquare = trainer.selectedSquare,
            legalMovesForSelected = trainer.legalMovesForSelected,
            mandatoryOriginSquares = trainer.mandatoryOrigins,
            lastMove = trainer.lastMove,
            hintMove = trainer.hintMove,
            showSquareNumbers = showSquareNumbers,
            flipped = trainer.flipped,
            onSquareTap = { sq ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSquareTap(sq)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trap_board")
        )

        // Hint card
        AnimatedVisibility(visible = trainer.showHintText && !trainer.isCompleted) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WalnutSurface)
                    .border(1.dp, BrassGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = BrassLight, modifier = Modifier.size(18.dp))
                Text(trap.hint, style = MaterialTheme.typography.bodySmall, color = BrassLight)
            }
        }

        // Controls
        if (!trainer.isCompleted) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("trap_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset")
                }
                Button(
                    onClick = onHint,
                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EspressoVoid),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("trap_hint_button")
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Show Hint", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(WalnutSurface)
                    .border(1.dp, TrapSuccess.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Why It Works", style = MaterialTheme.typography.labelLarge, color = TrapSuccess)
                Text(trap.conclusion, style = MaterialTheme.typography.bodySmall, color = IvoryAlabaster)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onReset,
                        border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Replay")
                    }
                    Button(
                        onClick = onNextTrap,
                        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EspressoVoid),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("trap_next_button")
                    ) {
                        Text("Next Trap", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}
