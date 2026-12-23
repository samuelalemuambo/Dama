package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BotDifficulty
import com.example.domain.GameAnalyzer
import com.example.domain.GameMode
import com.example.domain.GameStatus
import com.example.domain.PlayerColor
import com.example.domain.RuleVariant
import com.example.ui.DamaUiState
import com.example.ui.components.CheckersBoard
import com.example.ui.components.EvalBar
import com.example.ui.components.PieceChipDot
import com.example.ui.components.RuleTagChip
import com.example.ui.components.variantAccentColor
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.IvoryAlabaster
import com.example.ui.theme.TrapAlert
import com.example.ui.theme.TrapSuccess
import com.example.ui.theme.WalnutBorder
import com.example.ui.theme.WalnutElevated
import com.example.ui.theme.WalnutSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayScreen(
    uiState: DamaUiState,
    onSquareTap: (Int) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onFlip: () -> Unit,
    onToggleNumbers: () -> Unit,
    onAnalyze: () -> Unit,
    onToggleLiveAnalysis: () -> Unit,
    onShowBestMove: () -> Unit,
    onNewGame: (RuleVariant, GameMode, BotDifficulty, PlayerColor) -> Unit,
    onOpenOpenings: (RuleVariant) -> Unit,
    modifier: Modifier = Modifier
) {
    val play = uiState.play
    val board = play.board
    val accent = variantAccentColor(board.variant)
    val haptics = LocalHapticFeedback.current
    var showSettingsSheet by remember { mutableStateOf(false) }

    val topColor = if (play.flipped) PlayerColor.LIGHT else PlayerColor.DARK
    val bottomColor = topColor.opposite

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EspressoVoid)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ethiopian Dama · ዳማ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryAlabaster,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val originText = play.customOriginTitle?.let { "From: $it" }
                    ?: "${play.gameMode.label}${if (play.gameMode == GameMode.VS_BOT) " · ${play.botDifficulty.label}" else ""}"
                Text(
                    text = originText,
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleLiveAnalysis,
                    modifier = Modifier.testTag("play_toggle_eval_bar")
                ) {
                    Icon(
                        Icons.Rounded.Analytics,
                        contentDescription = if (play.showLiveAnalysis) "Hide evaluation bar" else "Show evaluation bar",
                        tint = if (play.showLiveAnalysis) BrassGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { showSettingsSheet = true },
                    modifier = Modifier.testTag("play_settings_button")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Match settings", tint = BrassLight)
                }
                IconButton(
                    onClick = {
                        onNewGame(board.variant, play.gameMode, play.botDifficulty, play.humanColor)
                    },
                    modifier = Modifier.testTag("play_restart_button")
                ) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_restart_game),
                        tint = IvoryAlabaster
                    )
                }
            }
        }

        // Top Player Bar
        PlayerStatusBar(
            color = topColor,
            variant = board.variant,
            label = playerLabel(topColor, board.variant, play.gameMode, play.humanColor),
            piecesLeft = board.countPieces(topColor),
            kingsCount = board.countKings(topColor),
            isActive = board.turn == topColor && play.status == GameStatus.InProgress,
            isThinking = play.isBotThinking && board.turn == topColor
        )

        // Mandatory Capture Alert Banner
        AnimatedVisibility(visible = play.mandatoryOrigins.isNotEmpty() && play.status == GameStatus.InProgress) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TrapAlert.copy(alpha = 0.16f))
                    .border(1.dp, TrapAlert.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = TrapAlert, modifier = Modifier.size(18.dp))
                val msg = if (board.variant.majorityCapture && play.maxCaptures > 1) {
                    "Majority rule: must capture ${play.maxCaptures} pieces!"
                } else if (play.maxCaptures > 1) {
                    "Mandatory jump! Capture up to ${play.maxCaptures} pieces."
                } else {
                    "Mandatory capture available for ${board.turn.labelFor(board.variant)}."
                }
                Text(msg, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = IvoryAlabaster)
            }
        }

        // Live Analysis Bar Readout Strip
        AnimatedVisibility(visible = play.showLiveAnalysis) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WalnutSurface)
                    .border(1.dp, WalnutBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val evalLabel = GameAnalyzer.formatSignedEval(play.liveEvalDark)
                    val leader = when {
                        play.liveEvalDark > 10 -> "Black $evalLabel"
                        play.liveEvalDark < -10 -> "White ${GameAnalyzer.formatSignedEval(-play.liveEvalDark)}"
                        else -> "Equal 0.0"
                    }
                    RuleTagChip(
                        text = leader,
                        accent = if (play.liveEvalDark >= 0) BrassGold else Color(0xFFE0D7C8)
                    )
                    if (play.isEvalUpdating) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.6.dp, color = BrassLight)
                    }
                }
                val best = play.liveBestMove
                if (best != null && play.status == GameStatus.InProgress && !play.isBotThinking) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onShowBestMove)
                            .testTag("play_live_best_chip"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(TrapSuccess.copy(alpha = 0.14f))
                                .border(1.dp, TrapSuccess.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = TrapSuccess, modifier = Modifier.size(13.dp))
                            Text(
                                text = "Best: ${best.notation}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TrapSuccess
                            )
                        }
                    }
                }
            }
        }

        // Centerpiece Board + Vertical Chess-Style Eval Bar
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val showBar = play.showLiveAnalysis
            val boardSide = if (showBar) (maxWidth - 34.dp).coerceAtLeast(200.dp) else maxWidth
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBar) {
                    EvalBar(
                        evalDark = play.liveEvalDark,
                        flipped = play.flipped,
                        modifier = Modifier.height(boardSide)
                    )
                }
                CheckersBoard(
                    state = board,
                    selectedSquare = play.selectedSquare,
                    legalMovesForSelected = play.legalMovesForSelected,
                    mandatoryOriginSquares = play.mandatoryOrigins,
                    lastMove = play.lastMove,
                    hintMove = play.hintMove,
                    showSquareNumbers = uiState.prefs.showSquareNumbers,
                    flipped = play.flipped,
                    onSquareTap = { sq ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSquareTap(sq)
                    },
                    modifier = Modifier
                        .width(boardSide)
                        .testTag("play_checkers_board")
                )
            }
        }

        // Bottom Player Bar
        PlayerStatusBar(
            color = bottomColor,
            variant = board.variant,
            label = playerLabel(bottomColor, board.variant, play.gameMode, play.humanColor),
            piecesLeft = board.countPieces(bottomColor),
            kingsCount = board.countKings(bottomColor),
            isActive = board.turn == bottomColor && play.status == GameStatus.InProgress,
            isThinking = play.isBotThinking && board.turn == bottomColor
        )

        // Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WalnutSurface)
                .border(1.dp, WalnutBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoardControlButton(
                icon = Icons.AutoMirrored.Rounded.Undo,
                label = "Undo",
                enabled = play.history.size > 1,
                onClick = onUndo,
                testTag = "play_undo_button",
                modifier = Modifier.weight(1f)
            )
            BoardControlButton(
                icon = Icons.Rounded.Lightbulb,
                label = "Hint",
                enabled = play.status == GameStatus.InProgress && !play.isBotThinking,
                onClick = onHint,
                testTag = "play_hint_button",
                modifier = Modifier.weight(1f)
            )
            BoardControlButton(
                icon = Icons.Rounded.Analytics,
                label = "Analyze",
                enabled = play.moveLog.isNotEmpty(),
                onClick = onAnalyze,
                testTag = "play_analyze_button",
                modifier = Modifier.weight(1f)
            )
            BoardControlButton(
                icon = Icons.Rounded.Numbers,
                label = if (uiState.prefs.showSquareNumbers) "Hide #" else "Show #",
                enabled = true,
                onClick = onToggleNumbers,
                testTag = "play_numbers_button",
                modifier = Modifier.weight(1f)
            )
            BoardControlButton(
                icon = Icons.Rounded.FlipCameraAndroid,
                label = "Flip",
                enabled = true,
                onClick = onFlip,
                testTag = "play_flip_button",
                modifier = Modifier.weight(1f)
            )
        }

        // Move Notation Tape
        if (play.moveLog.isNotEmpty()) {
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WalnutSurface)
                    .border(1.dp, WalnutBorder, RoundedCornerShape(12.dp))
                    .horizontalScroll(scrollState)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                play.moveLog.forEachIndexed { index, move ->
                    val moveNum = index / 2 + 1
                    val isRed = index % 2 == 0
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (index == play.moveLog.lastIndex) accent.copy(alpha = 0.2f) else Color.Transparent)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isRed) {
                            Text(
                                text = "$moveNum. ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = move.notation,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (index == play.moveLog.lastIndex) BrassLight else IvoryAlabaster
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    // Match Settings Sheet
    if (showSettingsSheet) {
        var draftMode by remember { mutableStateOf(play.gameMode) }
        var draftDiff by remember { mutableStateOf(play.botDifficulty) }
        var draftColor by remember { mutableStateOf(play.humanColor) }

        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WalnutSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Match Setup · Ethiopian Dama", style = MaterialTheme.typography.headlineMedium, color = IvoryAlabaster)
                Text(
                    text = RuleVariant.ETHIOPIAN.ruleSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Mode", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        GameMode.entries.forEach { mode ->
                            val selected = draftMode == mode
                            SelectableOptionPill(
                                text = mode.label,
                                selected = selected,
                                onClick = { draftMode = mode },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (draftMode == GameMode.VS_BOT) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Computer Strength", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            BotDifficulty.entries.forEach { diff ->
                                SelectableOptionPill(
                                    text = diff.label,
                                    selected = draftDiff == diff,
                                    onClick = { draftDiff = diff },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Play As", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            PlayerColor.entries.forEach { color ->
                                SelectableOptionPill(
                                    text = "${color.displayName} (${if (color == PlayerColor.DARK) "1st" else "2nd"})",
                                    selected = draftColor == color,
                                    onClick = { draftColor = color },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        showSettingsSheet = false
                        onNewGame(RuleVariant.ETHIOPIAN, draftMode, draftDiff, draftColor)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EspressoVoid),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("apply_match_settings_button")
                ) {
                    Text("Start New Match", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Game Over Dialog
    if (play.status != GameStatus.InProgress) {
        val title = when (val s = play.status) {
            is GameStatus.Won -> "${s.winner.labelFor(board.variant)} Wins!"
            is GameStatus.Draw -> "Match Drawn"
            GameStatus.InProgress -> ""
        }
        val subtitle = when (val s = play.status) {
            is GameStatus.Won -> s.reason
            is GameStatus.Draw -> s.reason
            GameStatus.InProgress -> ""
        }
        AlertDialog(
            onDismissRequest = { },
            containerColor = WalnutSurface,
            icon = {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrassLight, modifier = Modifier.size(36.dp))
            },
            title = {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = IvoryAlabaster)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${play.moveLog.size} plies played under ${board.variant.displayName} rules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = accent
                    )
                    if (play.moveLog.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onAnalyze,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Analytics, contentDescription = null, tint = BrassLight, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Analyze Game", color = BrassLight)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onNewGame(board.variant, play.gameMode, play.botDifficulty, play.humanColor) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EspressoVoid)
                ) {
                    Text("Rematch")
                }
            },
            dismissButton = {
                TextButton(onClick = { onOpenOpenings(board.variant) }) {
                    Text("Study Openings", color = BrassLight)
                }
            }
        )
    }
}

private fun playerLabel(
    color: PlayerColor,
    variant: RuleVariant,
    mode: GameMode,
    humanColor: PlayerColor
): String {
    val name = color.labelFor(variant)
    return if (mode == GameMode.PASS_AND_PLAY) {
        name
    } else {
        if (color == humanColor) "You · $name" else "Club AI · $name"
    }
}

@Composable
private fun PlayerStatusBar(
    color: PlayerColor,
    variant: RuleVariant,
    label: String,
    piecesLeft: Int,
    kingsCount: Int,
    isActive: Boolean,
    isThinking: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) WalnutElevated else WalnutSurface)
            .border(
                width = if (isActive) 1.dp else 0.75.dp,
                color = if (isActive) BrassGold.copy(alpha = 0.75f) else WalnutBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PieceChipDot(color = color, size = 20.dp, variant = variant)
            Column {
                Text(label, style = MaterialTheme.typography.titleSmall, color = IvoryAlabaster)
                Text(
                    text = "$piecesLeft left" + if (kingsCount > 0) " · $kingsCount king${if (kingsCount > 1) "s" else ""}" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (isThinking) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = BrassLight)
                Text("Thinking", style = MaterialTheme.typography.labelSmall, color = BrassLight)
            }
        } else if (isActive) {
            RuleTagChip("TO MOVE", BrassGold)
        }
    }
}

@Composable
private fun BoardControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) BrassLight else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) IvoryAlabaster else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SelectableOptionPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) BrassGold.copy(alpha = 0.18f) else WalnutElevated)
            .border(
                width = 1.dp,
                color = if (selected) BrassGold else WalnutBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) BrassLight else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
