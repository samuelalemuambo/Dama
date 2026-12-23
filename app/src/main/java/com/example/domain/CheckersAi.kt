package com.example.domain

import kotlin.random.Random

object CheckersAi {

    private const val INF = 1_000_000

    fun pickBestMove(
        state: BoardState,
        difficulty: BotDifficulty
    ): Move? {
        val moves = CheckersEngine.legalMoves(state)
        if (moves.isEmpty()) return null
        if (moves.size == 1) return moves.first()

        val maximizingPlayer = state.turn
        val scoredMoves = moves.map { move ->
            val nextState = CheckersEngine.applyMove(state, move)
            val score = alphaBeta(
                state = nextState,
                depth = difficulty.searchDepth - 1,
                alpha = -INF,
                beta = INF,
                maximizingColor = maximizingPlayer
            )
            val jitter = if (difficulty.jitter > 0) Random.nextInt(-difficulty.jitter, difficulty.jitter + 1) else 0
            move to (score + jitter)
        }
        return scoredMoves.maxByOrNull { it.second }?.first
    }

    private fun alphaBeta(
        state: BoardState,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizingColor: PlayerColor
    ): Int {
        val moves = CheckersEngine.legalMoves(state)
        if (moves.isEmpty()) {
            return if (state.turn == maximizingColor) -INF + (10 - depth) else INF - (10 - depth)
        }
        if (depth <= 0) {
            return evaluateBoard(state, maximizingColor)
        }

        // Order captures first for tighter pruning
        val orderedMoves = moves.sortedByDescending { it.captures.size * 10 + if (it.promotes) 5 else 0 }

        var a = alpha
        var b = beta

        return if (state.turn == maximizingColor) {
            var best = -INF
            for (move in orderedMoves) {
                val next = CheckersEngine.applyMove(state, move)
                val value = alphaBeta(next, depth - 1, a, b, maximizingColor)
                if (value > best) best = value
                if (best > a) a = best
                if (b <= a) break
            }
            best
        } else {
            var best = INF
            for (move in orderedMoves) {
                val next = CheckersEngine.applyMove(state, move)
                val value = alphaBeta(next, depth - 1, a, b, maximizingColor)
                if (value < best) best = value
                if (best < b) b = best
                if (b <= a) break
            }
            best
        }
    }

    private fun evaluateBoard(state: BoardState, perspective: PlayerColor): Int {
        val kingValue = if (state.variant.flyingKings) 340 else 210
        val manValue = 100
        var score = 0

        for ((square, piece) in state.pieces) {
            val coord = SquareCoord.fromPdnNumber(square)
            val isMine = piece.color == perspective
            val sign = if (isMine) 1 else -1

            var pieceScore = if (piece.type == PieceType.KING) {
                kingValue
            } else {
                val advancement = if (piece.color == PlayerColor.DARK) coord.row else (7 - coord.row)
                val backRankBonus = if (advancement == 0) 14 else 0
                manValue + advancement * 6 + backRankBonus
            }

            // Center control bonus
            if (coord.col in 2..5 && coord.row in 2..5) {
                pieceScore += 12
            }
            // Side edge slight protection
            if (coord.col == 0 || coord.col == 7) {
                pieceScore += 5
            }
            score += sign * pieceScore
        }

        // Small mobility reward
        val mobility = CheckersEngine.legalMoves(state).size
        val mobilitySign = if (state.turn == perspective) 1 else -1
        score += mobilitySign * mobility * 2
        return score
    }
}
