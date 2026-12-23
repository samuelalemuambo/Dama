package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AnalyzedMove
import com.example.domain.GameAnalyzer
import com.example.domain.MoveQuality
import com.example.domain.PlayerAccuracyStats
import com.example.domain.PlayerColor
import com.example.domain.RuleVariant
import com.example.ui.AnalysisUiState
import com.example.ui.components.CheckersBoard
import com.example.ui.components.EvalBar
import com.example.ui.components.PieceChipDot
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

fun moveQualityColor(quality: MoveQuality): Color = when (quality) {
    MoveQuality.BEST -> TrapSuccess
    MoveQuality.GOOD -> BrassLight
    MoveQuality.INACCURACY -> Color(0xFFE8B84A)
    MoveQuality.MISTAKE -> TrapAlert
    MoveQuality.BLUNDER -> CinnabarGlow
}

@Composable
fun GameAnalysisScreen(
    analysis: AnalysisUiState,
    showSquareNumbers: Boolean,
    onBack: () -> Unit,
    onSelectPly: (Int) -> Unit,
    onToggleBestArrow: () -> Unit,
    onFlip: () -> Unit,
    onNextMistake: () -> Unit,
    onRetryFromHere: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val report = analysis.report
    val variant = report?.variant ?: RuleVariant.ETHIOPIAN
    val accent = variantAccentColor(variant)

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("analysis_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = IvoryAlabaster)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Game Analysis", style = MaterialTheme.typography.headlineMedium, color = IvoryAlabaster)
                Text(
                    text = "${variant.displayName} · ${report?.analyzedMoves?.size ?: 0} plies evaluated",
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
            }
            IconButton(onClick = onFlip) {
                Icon(Icons.Rounded.FlipCameraAndroid, contentDescription = stringResource(R.string.cd_flip_board), tint = IvoryAlabaster)
            }
        }

        if (analysis.isAnalyzing || report == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(WalnutSurface)
                    .border(1.dp, WalnutBorder, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = BrassGold)
                    Text("Evaluating every move...", style = MaterialTheme.typography.titleMedium, color = IvoryAlabaster)
                    Text("Scanning for inaccuracies, mistakes & best lines.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            return@Column
        }

        // Accuracy Cards Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AccuracyCard(
                stats = report.redStats,
                variant = variant,
                modifier = Modifier.weight(1f)
            )
            AccuracyCard(
                stats = report.ivoryStats,
                variant = variant,
                modifier = Modifier.weight(1f)
            )
        }

        // Interactive Advantage Curve
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(WalnutSurface)
                .border(1.dp, WalnutBorder, RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Advantage Graph", style = MaterialTheme.typography.labelLarge, color = IvoryAlabaster)
                val evalStr = GameAnalyzer.formatSignedEval(analysis.currentEvalRed)
                RuleTagChip(
                    text = "${PlayerColor.DARK.labelFor(variant)} $evalStr",
                    accent = if (analysis.currentEvalRed >= 0) BrassLight else Color(0xFFCCCCCC)
                )
            }
            EvaluationChart(
                evals = report.evalCurveRed,
                selectedIndex = analysis.selectedPlyIndex + 1,
                mistakes = report.keyMistakes.map { it.plyIndex + 1 }.toSet(),
                onSelectIndex = { idx -> onSelectPly(idx - 1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            )
        }

        // Live Board with Mistake & Best-Move Overlays
        val activeMove = analysis.activeAnalyzedMove
        val boardToShow = analysis.currentBoard ?: report.analyzedMoves.first().stateBefore
        val isMistakeOrBlunder = activeMove != null && (
            activeMove.quality == MoveQuality.INACCURACY ||
                activeMove.quality == MoveQuality.MISTAKE ||
                activeMove.quality == MoveQuality.BLUNDER
            )
        val bestArrow = if (analysis.showBestMoveArrow && isMistakeOrBlunder) activeMove.bestMove else null
        val boardForArrow = if (bestArrow != null && activeMove != null) activeMove.stateBefore else boardToShow

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val boardSide = (maxWidth - 34.dp).coerceAtLeast(200.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EvalBar(
                    evalDark = analysis.currentEvalRed,
                    flipped = analysis.flipped,
                    modifier = Modifier.height(boardSide)
                )
                CheckersBoard(
                    state = boardForArrow,
                    selectedSquare = null,
                    legalMovesForSelected = emptyList(),
                    mandatoryOriginSquares = emptySet(),
                    lastMove = if (bestArrow != null) null else activeMove?.move,
                    mistakeMove = if (isMistakeOrBlunder) activeMove.move else null,
                    bestMoveArrow = bestArrow,
                    hintMove = null,
                    showSquareNumbers = showSquareNumbers,
                    flipped = analysis.flipped,
                    onSquareTap = {},
                    interactive = false,
                    modifier = Modifier.width(boardSide).testTag("analysis_board")
                )
            }
        }

        if (bestArrow != null) {
            Text(
                text = "Red arrow: played move (${activeMove?.move?.notation}) · Green arrow: stronger choice (${bestArrow.notation})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Move Navigation Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onSelectPly(analysis.selectedPlyIndex - 1) },
                enabled = analysis.selectedPlyIndex >= 0,
                border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(0.9f).heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Prev", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            Button(
                onClick = { onSelectPly(analysis.selectedPlyIndex + 1) },
                enabled = analysis.selectedPlyIndex < report.analyzedMoves.lastIndex,
                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EspressoVoid),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(0.9f).heightIn(min = 48.dp)
            ) {
                Text("Next", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            OutlinedButton(
                onClick = onNextMistake,
                enabled = report.keyMistakes.isNotEmpty(),
                border = androidx.compose.foundation.BorderStroke(1.dp, TrapAlert.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(1.35f).heightIn(min = 48.dp).testTag("analysis_next_mistake")
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = TrapAlert, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Mistake (${report.keyMistakes.size})", color = TrapAlert, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }

        // Active Move Verdict Card
        if (activeMove != null) {
            val qColor = moveQualityColor(activeMove.quality)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(qColor.copy(alpha = 0.12f))
                    .border(1.dp, qColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RuleTagChip("${activeMove.quality.shortLabel} ${activeMove.quality.label}", qColor)
                        Text(
                            text = "${activeMove.plyIndex + 1}. ${activeMove.move.notation}",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryAlabaster
                        )
                    }
                    Text(
                        text = activeMove.mover.labelFor(variant),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(activeMove.note, style = MaterialTheme.typography.bodySmall, color = IvoryAlabaster)

                if (isMistakeOrBlunder && activeMove.bestMove != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onToggleBestArrow,
                            border = androidx.compose.foundation.BorderStroke(1.dp, TrapSuccess.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = TrapSuccess, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (analysis.showBestMoveArrow) "Hide Best" else "Show Best", color = TrapSuccess, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = onRetryFromHere,
                            colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = EspressoVoid),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("analysis_retry_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Retry", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // Full Move-by-Move Breakdown
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WalnutSurface)
                .border(1.dp, WalnutBorder, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Move Breakdown", style = MaterialTheme.typography.titleMedium, color = IvoryAlabaster)
            report.analyzedMoves.forEach { entry ->
                AnalysisMoveRow(
                    entry = entry,
                    variant = variant,
                    selected = entry.plyIndex == analysis.selectedPlyIndex,
                    onClick = { onSelectPly(entry.plyIndex) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun AccuracyCard(
    stats: PlayerAccuracyStats,
    variant: RuleVariant,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(WalnutSurface)
            .border(1.dp, WalnutBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PieceChipDot(color = stats.color, size = 16.dp, variant = variant)
            Text(stats.color.labelFor(variant), style = MaterialTheme.typography.labelLarge, color = IvoryAlabaster)
        }
        Text(
            text = "${stats.accuracyPercent}%",
            style = MaterialTheme.typography.headlineLarge,
            color = if (stats.accuracyPercent >= 80) TrapSuccess else if (stats.accuracyPercent >= 60) BrassLight else TrapAlert
        )
        Text(
            text = "★${stats.bestCount}  ?!${stats.inaccuracyCount}  ?${stats.mistakeCount}  ??${stats.blunderCount}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EvaluationChart(
    evals: List<Int>,
    selectedIndex: Int,
    mistakes: Set<Int>,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (evals.size < 2) return
    val maxRange = 600f

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WalnutElevated)
            .pointerInput(evals.size) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width).coerceIn(0f, 1f)
                    val idx = (frac * (evals.size - 1)).toInt().coerceIn(0, evals.size - 1)
                    onSelectIndex(idx)
                }
            }
    ) {
        val midY = size.height / 2f
        // Zero midline
        drawLine(
            color = WalnutBorder,
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 2f
        )

        val stepX = size.width / (evals.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path().apply { moveTo(0f, midY) }

        evals.forEachIndexed { idx, value ->
            val clamped = value.toFloat().coerceIn(-maxRange, maxRange)
            val x = idx * stepX
            val y = midY - (clamped / maxRange) * (size.height * 0.42f)
            if (idx == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
            fillPath.lineTo(x, y)
        }
        fillPath.lineTo(size.width, midY)
        fillPath.close()

        drawPath(fillPath, color = BrassGold.copy(alpha = 0.22f))
        drawPath(linePath, color = BrassLight, style = Stroke(width = 3f, cap = StrokeCap.Round))

        // Mistake markers
        mistakes.forEach { idx ->
            if (idx in evals.indices) {
                val x = idx * stepX
                val clamped = evals[idx].toFloat().coerceIn(-maxRange, maxRange)
                val y = midY - (clamped / maxRange) * (size.height * 0.42f)
                drawCircle(color = CinnabarGlow, radius = 6f, center = Offset(x, y))
            }
        }

        // Selected ply marker
        if (selectedIndex in evals.indices) {
            val x = selectedIndex * stepX
            val clamped = evals[selectedIndex].toFloat().coerceIn(-maxRange, maxRange)
            val y = midY - (clamped / maxRange) * (size.height * 0.42f)
            drawLine(color = IvoryAlabaster.copy(alpha = 0.45f), start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = 2f)
            drawCircle(color = IvoryAlabaster, radius = 7.5f, center = Offset(x, y))
        }
    }
}

@Composable
private fun AnalysisMoveRow(
    entry: AnalyzedMove,
    variant: RuleVariant,
    selected: Boolean,
    onClick: () -> Unit
) {
    val qColor = moveQualityColor(entry.quality)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) WalnutElevated else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) qColor.copy(alpha = 0.65f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${entry.plyIndex + 1}.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp))
            PieceChipDot(color = entry.mover, size = 13.dp, variant = variant)
            Text(entry.move.notation, style = MaterialTheme.typography.labelMedium, color = IvoryAlabaster)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (entry.evalLoss > 12) {
                Text("-${GameAnalyzer.formatEval(entry.evalLoss)}", style = MaterialTheme.typography.labelSmall, color = qColor)
            }
            RuleTagChip("${entry.quality.shortLabel} ${entry.quality.label}", qColor)
        }
    }
}
