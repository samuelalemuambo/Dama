package com.example.domain

import kotlin.math.exp

enum class MoveQuality(val label: String, val shortLabel: String) {
    BEST("Best", "★"),
    GOOD("Good", "✓"),
    INACCURACY("Inaccuracy", "?!"),
    MISTAKE("Mistake", "?"),
    BLUNDER("Blunder", "??")
}

data class AnalyzedMove(
    val plyIndex: Int, // 0-based index into moveLog
    val mover: PlayerColor,
    val move: Move,
    val stateBefore: BoardState,
    val stateAfter: BoardState,
    val evalBefore: Int, // from Red (DARK) perspective
    val evalAfter: Int,  // from Red (DARK) perspective
    val bestMove: Move?,
    val bestEval: Int,   // from mover perspective
    val actualEval: Int, // from mover perspective
    val evalLoss: Int,   // >= 0, from mover perspective
    val quality: MoveQuality,
    val note: String
)

data class PlayerAccuracyStats(
    val color: PlayerColor,
    val accuracyPercent: Int,
    val bestCount: Int,
    val goodCount: Int,
    val inaccuracyCount: Int,
    val mistakeCount: Int,
    val blunderCount: Int
)

data class GameAnalysisReport(
    val variant: RuleVariant,
    val analyzedMoves: List<AnalyzedMove>,
    val evalCurveRed: List<Int>, // size == history.size (index 0 = start)
    val redStats: PlayerAccuracyStats,
    val ivoryStats: PlayerAccuracyStats
) {
    val keyMistakes: List<AnalyzedMove>
        get() = analyzedMoves.filter {
            it.quality == MoveQuality.MISTAKE || it.quality == MoveQuality.BLUNDER
        }
}

object GameAnalyzer {

    private const val INF = 1_000_000
    private const val EVAL_CAP = 900

    fun analyzeGame(
        history: List<BoardState>,
        moveLog: List<Move>,
        searchDepth: Int = 3
    ): GameAnalysisReport {
        val variant = history.firstOrNull()?.variant ?: RuleVariant.ETHIOPIAN
        val analyzed = mutableListOf<AnalyzedMove>()
        val evalCurve = mutableListOf<Int>()

        if (history.isEmpty()) {
            return GameAnalysisReport(
                variant = variant,
                analyzedMoves = emptyList(),
                evalCurveRed = listOf(0),
                redStats = emptyStats(PlayerColor.DARK),
                ivoryStats = emptyStats(PlayerColor.LIGHT)
            )
        }

        // Initial board eval
        evalCurve.add(clampEval(evaluatePosition(history.first(), PlayerColor.DARK, depth = 2)))

        for (i in moveLog.indices) {
            val stateBefore = history.getOrNull(i) ?: break
            val stateAfter = history.getOrNull(i + 1) ?: break
            val playedMove = moveLog[i]
            val mover = stateBefore.turn

            val legal = CheckersEngine.legalMoves(stateBefore)
            val evalBeforeRed = evalCurve.last()

            if (legal.size <= 1) {
                val forcedEvalRed = clampEval(evaluatePosition(stateAfter, PlayerColor.DARK, depth = 2))
                evalCurve.add(forcedEvalRed)
                analyzed.add(
                    AnalyzedMove(
                        plyIndex = i,
                        mover = mover,
                        move = playedMove,
                        stateBefore = stateBefore,
                        stateAfter = stateAfter,
                        evalBefore = evalBeforeRed,
                        evalAfter = forcedEvalRed,
                        bestMove = playedMove,
                        bestEval = if (mover == PlayerColor.DARK) forcedEvalRed else -forcedEvalRed,
                        actualEval = if (mover == PlayerColor.DARK) forcedEvalRed else -forcedEvalRed,
                        evalLoss = 0,
                        quality = MoveQuality.BEST,
                        note = if (playedMove.isCapture) "Forced capture (${playedMove.notation})." else "Only legal move."
                    )
                )
                continue
            }

            // Score all candidate legal moves quickly from mover's perspective
            val candidateDepth = (searchDepth - 1).coerceAtLeast(1)
            val scored = legal.map { candidate ->
                val next = CheckersEngine.applyMove(stateBefore, candidate)
                val sc = alphaBeta(next, candidateDepth, -INF, INF, mover)
                candidate to sc
            }

            val bestEntry = scored.maxByOrNull { it.second }!!
            val playedEntry = scored.firstOrNull {
                it.first.from == playedMove.from &&
                    it.first.to == playedMove.to &&
                    it.first.captures.toSet() == playedMove.captures.toSet()
            } ?: (playedMove to alphaBeta(stateAfter, candidateDepth, -INF, INF, mover))

            val bestEval = bestEntry.second.coerceIn(-EVAL_CAP, EVAL_CAP)
            val actualEval = playedEntry.second.coerceIn(-EVAL_CAP, EVAL_CAP)
            val rawLoss = (bestEntry.second - playedEntry.second).coerceAtLeast(0)
            val evalLoss = rawLoss.coerceAtMost(900)
            val evalAfterRed = if (mover == PlayerColor.DARK) actualEval else -actualEval
            evalCurve.add(evalAfterRed)

            val matchedBest = bestEntry.first.from == playedMove.from &&
                bestEntry.first.to == playedMove.to &&
                bestEntry.first.captures.toSet() == playedMove.captures.toSet()

            val quality = when {
                matchedBest || evalLoss <= 12 -> MoveQuality.BEST
                evalLoss <= 45 -> MoveQuality.GOOD
                evalLoss <= 105 -> MoveQuality.INACCURACY
                evalLoss <= 210 -> MoveQuality.MISTAKE
                else -> MoveQuality.BLUNDER
            }

            val note = buildNote(quality, playedMove, bestEntry.first, evalLoss, stateBefore.variant)

            analyzed.add(
                AnalyzedMove(
                    plyIndex = i,
                    mover = mover,
                    move = playedMove,
                    stateBefore = stateBefore,
                    stateAfter = stateAfter,
                    evalBefore = evalBeforeRed,
                    evalAfter = evalAfterRed,
                    bestMove = bestEntry.first,
                    bestEval = bestEval,
                    actualEval = actualEval,
                    evalLoss = evalLoss,
                    quality = quality,
                    note = note
                )
            )
        }

        return GameAnalysisReport(
            variant = variant,
            analyzedMoves = analyzed,
            evalCurveRed = evalCurve,
            redStats = computeStats(PlayerColor.DARK, analyzed),
            ivoryStats = computeStats(PlayerColor.LIGHT, analyzed)
        )
    }

    private fun buildNote(
        quality: MoveQuality,
        played: Move,
        best: Move,
        loss: Int,
        variant: RuleVariant
    ): String {
        val dropText = formatEval(loss)
        return when (quality) {
            MoveQuality.BEST -> {
                if (played.captures.size >= 2) "Strong multi-capture! Found the sharpest sequence."
                else if (played.promotes) "Great move — promotes to a king cleanly."
                else "Top engine choice in this position."
            }
            MoveQuality.GOOD -> "Solid move keeping the balance (${if (loss == 0) "equal" else "-$dropText"})."
            MoveQuality.INACCURACY -> "Slight slip (-$dropText). ${best.notation} kept tighter control."
            MoveQuality.MISTAKE -> {
                "Mistake (-$dropText). ${best.notation} was much stronger."
            }
            MoveQuality.BLUNDER -> {
                "Big blunder (-$dropText)! ${best.notation} avoided major tactical loss."
            }
        }
    }

    /**
     * Fast live evaluation for the chess-style eval bar during active play.
     * Returns (evalFromDarkPerspective, bestMoveForCurrentTurn).
     */
    fun evaluateLivePosition(state: BoardState, depth: Int = 3): Pair<Int, Move?> {
        val legal = CheckersEngine.legalMoves(state)
        if (legal.isEmpty()) {
            val score = if (state.turn == PlayerColor.DARK) -EVAL_CAP else EVAL_CAP
            return score to null
        }
        val searchDepth = (depth - 1).coerceAtLeast(1)
        val turn = state.turn
        var bestMove: Move = legal.first()
        var bestForTurn = -INF
        for (move in legal) {
            val next = CheckersEngine.applyMove(state, move)
            val sc = alphaBeta(next, searchDepth, -INF, INF, turn)
            if (sc > bestForTurn) {
                bestForTurn = sc
                bestMove = move
            }
        }
        val clamped = clampEval(bestForTurn)
        val evalDark = if (turn == PlayerColor.DARK) clamped else -clamped
        return evalDark to bestMove
    }

    fun formatEval(rawScore: Int): String {
        val scaled = rawScore / 100.0
        return String.format(java.util.Locale.US, "%.1f", scaled)
    }

    fun formatSignedEval(rawScore: Int): String {
        val scaled = rawScore / 100.0
        return if (scaled > 0.05) {
            String.format(java.util.Locale.US, "+%.1f", scaled)
        } else if (scaled < -0.05) {
            String.format(java.util.Locale.US, "%.1f", scaled)
        } else {
            "0.0"
        }
    }

    private fun computeStats(color: PlayerColor, moves: List<AnalyzedMove>): PlayerAccuracyStats {
        val mine = moves.filter { it.mover == color }
        if (mine.isEmpty()) return emptyStats(color)
        val avgLoss = mine.map { it.evalLoss.toDouble() }.average()
        val accuracy = (100.0 * exp(-avgLoss / 220.0)).toInt().coerceIn(5, 100)
        return PlayerAccuracyStats(
            color = color,
            accuracyPercent = accuracy,
            bestCount = mine.count { it.quality == MoveQuality.BEST },
            goodCount = mine.count { it.quality == MoveQuality.GOOD },
            inaccuracyCount = mine.count { it.quality == MoveQuality.INACCURACY },
            mistakeCount = mine.count { it.quality == MoveQuality.MISTAKE },
            blunderCount = mine.count { it.quality == MoveQuality.BLUNDER }
        )
    }

    private fun emptyStats(color: PlayerColor) = PlayerAccuracyStats(
        color = color,
        accuracyPercent = 100,
        bestCount = 0,
        goodCount = 0,
        inaccuracyCount = 0,
        mistakeCount = 0,
        blunderCount = 0
    )

    private fun evaluatePosition(state: BoardState, perspective: PlayerColor, depth: Int): Int {
        return alphaBeta(state, depth, -INF, INF, perspective)
    }

    private fun clampEval(v: Int): Int = v.coerceIn(-EVAL_CAP, EVAL_CAP)

    private fun alphaBeta(
        state: BoardState,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizingColor: PlayerColor
    ): Int {
        val moves = CheckersEngine.legalMoves(state)
        if (moves.isEmpty()) {
            return if (state.turn == maximizingColor) -EVAL_CAP + (10 - depth) else EVAL_CAP - (10 - depth)
        }
        if (depth <= 0) {
            return staticEval(state, maximizingColor)
        }

        val ordered = moves.sortedByDescending { it.captures.size * 10 + if (it.promotes) 5 else 0 }
        var a = alpha
        var b = beta

        return if (state.turn == maximizingColor) {
            var best = -INF
            for (m in ordered) {
                val next = CheckersEngine.applyMove(state, m)
                val valScore = alphaBeta(next, depth - 1, a, b, maximizingColor)
                if (valScore > best) best = valScore
                if (best > a) a = best
                if (b <= a) break
            }
            best
        } else {
            var best = INF
            for (m in ordered) {
                val next = CheckersEngine.applyMove(state, m)
                val valScore = alphaBeta(next, depth - 1, a, b, maximizingColor)
                if (valScore < best) best = valScore
                if (best < b) b = valScore
                if (b <= a) break
            }
            best
        }
    }

    private fun staticEval(state: BoardState, perspective: PlayerColor): Int {
        val kingValue = if (state.variant.flyingKings) 340 else 210
        val manValue = 100
        var score = 0

        for ((square, piece) in state.pieces) {
            val coord = SquareCoord.fromPdnNumber(square)
            val sign = if (piece.color == perspective) 1 else -1
            var pieceScore = if (piece.type == PieceType.KING) {
                kingValue
            } else {
                val adv = if (piece.color == PlayerColor.DARK) coord.row else (7 - coord.row)
                val backBonus = if (adv == 0) 14 else 0
                manValue + adv * 6 + backBonus
            }
            if (coord.col in 2..5 && coord.row in 2..5) pieceScore += 12
            if (coord.col == 0 || coord.col == 7) pieceScore += 5
            score += sign * pieceScore
        }
        return score
    }
}
