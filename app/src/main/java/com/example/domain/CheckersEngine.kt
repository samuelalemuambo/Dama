package com.example.domain

object CheckersEngine {

    private val ALL_DIAGONALS = listOf(
        -1 to -1,
        -1 to 1,
        1 to -1,
        1 to 1
    )

    fun legalMoves(state: BoardState): List<Move> {
        val captures = mutableListOf<Move>()
        val quietMoves = mutableListOf<Move>()

        for ((square, piece) in state.pieces) {
            if (piece.color != state.turn) continue
            val pieceCaptures = generateCapturesForPiece(state, square, piece)
            if (pieceCaptures.isNotEmpty()) {
                captures.addAll(pieceCaptures)
            } else if (captures.isEmpty() || !state.variant.mandatoryCapture) {
                quietMoves.addAll(generateQuietMovesForPiece(state, square, piece))
            }
        }

        if (captures.isNotEmpty() && state.variant.mandatoryCapture) {
            val filtered = if (state.variant.majorityCapture) {
                val maxCap = captures.maxOf { it.captures.size }
                captures.filter { it.captures.size == maxCap }
            } else {
                captures
            }
            return deduplicateMoves(filtered)
        }

        return deduplicateMoves(captures + quietMoves)
    }

    fun legalMovesFrom(state: BoardState, square: Int): List<Move> {
        return legalMoves(state).filter { it.from == square }
    }

    fun hasMandatoryCapture(state: BoardState): Boolean {
        if (!state.variant.mandatoryCapture) return false
        return legalMoves(state).any { it.isCapture }
    }

    fun maxCaptureCount(state: BoardState): Int {
        return legalMoves(state).maxOfOrNull { it.captures.size } ?: 0
    }

    fun applyMove(state: BoardState, move: Move): BoardState {
        val piece = state.pieces[move.from]
            ?: error("No piece on square ${move.from}")
        val nextPieces = state.pieces.toMutableMap()
        nextPieces.remove(move.from)
        move.captures.forEach { nextPieces.remove(it) }
        val newType = if (move.promotes) PieceType.KING else piece.type
        nextPieces[move.to] = Piece(piece.color, newType)
        val quietCounter = if (move.isCapture || piece.type == PieceType.MAN) {
            0
        } else {
            state.movesWithoutCaptureOrMan + 1
        }
        return state.copy(
            pieces = nextPieces,
            turn = state.turn.opposite,
            movesWithoutCaptureOrMan = quietCounter
        )
    }

    fun evaluateStatus(state: BoardState): GameStatus {
        val darkCount = state.countPieces(PlayerColor.DARK)
        val lightCount = state.countPieces(PlayerColor.LIGHT)
        if (darkCount == 0) return GameStatus.Won(PlayerColor.LIGHT, "All Red pieces captured")
        if (lightCount == 0) return GameStatus.Won(PlayerColor.DARK, "All Ivory pieces captured")

        val moves = legalMoves(state)
        if (moves.isEmpty()) {
            return GameStatus.Won(
                winner = state.turn.opposite,
                reason = "${state.turn.displayName} has no legal moves"
            )
        }
        if (state.movesWithoutCaptureOrMan >= 80) {
            return GameStatus.Draw("40-move draw limit reached")
        }
        return GameStatus.InProgress
    }

    fun findMoveByNotation(state: BoardState, notation: String): Move? {
        val cleaned = notation.trim().replace("×", "x")
        val moves = legalMoves(state)
        // Exact match on full notation
        moves.firstOrNull { it.notation == cleaned }?.let { return it }
        // Fallback: match endpoints (e.g. "15x22" matching a unique multi-jump "15x22")
        val parts = cleaned.split('-', 'x').mapNotNull { it.toIntOrNull() }
        if (parts.size >= 2) {
            val from = parts.first()
            val to = parts.last()
            val endpointMatches = moves.filter { it.from == from && it.to == to }
            if (endpointMatches.size == 1) return endpointMatches.first()
            // Match exact path
            moves.firstOrNull { it.path == parts }?.let { return it }
        }
        return null
    }

    fun applyNotationLine(
        initial: BoardState,
        notations: List<String>
    ): List<BoardState> {
        val states = mutableListOf(initial)
        var current = initial
        for (nota in notations) {
            val move = findMoveByNotation(current, nota) ?: break
            current = applyMove(current, move)
            states.add(current)
        }
        return states
    }

    private fun generateQuietMovesForPiece(
        state: BoardState,
        square: Int,
        piece: Piece
    ): List<Move> {
        val start = SquareCoord.fromPdnNumber(square)
        val result = mutableListOf<Move>()
        val forwardDelta = piece.color.forwardRowDelta
        val directions = if (piece.type == PieceType.KING) {
            ALL_DIAGONALS
        } else {
            ALL_DIAGONALS.filter { it.first == forwardDelta }
        }

        if (piece.type == PieceType.KING && state.variant.flyingKings) {
            for ((dr, dc) in directions) {
                var r = start.row + dr
                var c = start.col + dc
                while (r in 0..7 && c in 0..7) {
                    val sq = SquareCoord(r, c).toPdnNumber()
                    if (state.pieces.containsKey(sq)) break
                    result.add(
                        Move(
                            from = square,
                            to = sq,
                            path = listOf(square, sq),
                            captures = emptyList(),
                            promotes = false
                        )
                    )
                    r += dr
                    c += dc
                }
            }
        } else {
            for ((dr, dc) in directions) {
                val r = start.row + dr
                val c = start.col + dc
                if (r !in 0..7 || c !in 0..7) continue
                val sq = SquareCoord(r, c).toPdnNumber()
                if (state.pieces.containsKey(sq)) continue
                val promotes = piece.type == PieceType.MAN && r == piece.color.promotionRow
                result.add(
                    Move(
                        from = square,
                        to = sq,
                        path = listOf(square, sq),
                        captures = emptyList(),
                        promotes = promotes
                    )
                )
            }
        }
        return result
    }

    private fun generateCapturesForPiece(
        state: BoardState,
        startSquare: Int,
        piece: Piece
    ): List<Move> {
        val results = mutableListOf<Move>()
        val workingPieces = state.pieces.toMutableMap()
        workingPieces.remove(startSquare)
        dfsCapture(
            originSquare = startSquare,
            currentSquare = startSquare,
            piece = piece,
            variant = state.variant,
            occupied = workingPieces,
            capturedSoFar = emptySet(),
            pathSoFar = listOf(startSquare),
            capturesOrdered = emptyList(),
            results = results
        )
        return results
    }

    private fun dfsCapture(
        originSquare: Int,
        currentSquare: Int,
        piece: Piece,
        variant: RuleVariant,
        occupied: Map<Int, Piece>,
        capturedSoFar: Set<Int>,
        pathSoFar: List<Int>,
        capturesOrdered: List<Int>,
        results: MutableList<Move>
    ) {
        val curr = SquareCoord.fromPdnNumber(currentSquare)
        val forwardDelta = piece.color.forwardRowDelta
        val directions = if (piece.type == PieceType.KING || variant.menCaptureBackward) {
            ALL_DIAGONALS
        } else {
            ALL_DIAGONALS.filter { it.first == forwardDelta }
        }

        var foundExtension = false

        if (piece.type == PieceType.KING && variant.flyingKings) {
            for ((dr, dc) in directions) {
                var r = curr.row + dr
                var c = curr.col + dc
                var enemySq: Int? = null
                while (r in 0..7 && c in 0..7) {
                    val sq = SquareCoord(r, c).toPdnNumber()
                    val occupant = occupied[sq]
                    if (occupant == null) {
                        if (enemySq != null) {
                            foundExtension = true
                            dfsCapture(
                                originSquare = originSquare,
                                currentSquare = sq,
                                piece = piece,
                                variant = variant,
                                occupied = occupied,
                                capturedSoFar = capturedSoFar + enemySq,
                                pathSoFar = pathSoFar + sq,
                                capturesOrdered = capturesOrdered + enemySq,
                                results = results
                            )
                        }
                    } else if (sq in capturedSoFar) {
                        // Already captured piece stays as a blocker until turn ends
                        break
                    } else if (occupant.color == piece.color) {
                        break
                    } else {
                        if (enemySq == null) {
                            enemySq = sq
                        } else {
                            // Two consecutive enemy pieces block jump
                            break
                        }
                    }
                    r += dr
                    c += dc
                }
            }
        } else {
            for ((dr, dc) in directions) {
                val midR = curr.row + dr
                val midC = curr.col + dc
                val landR = curr.row + dr * 2
                val landC = curr.col + dc * 2
                if (landR !in 0..7 || landC !in 0..7) continue
                val midSq = SquareCoord(midR, midC).toPdnNumber()
                val landSq = SquareCoord(landR, landC).toPdnNumber()
                if (midSq in capturedSoFar) continue
                val midPiece = occupied[midSq] ?: continue
                if (midPiece.color == piece.color) continue
                if (occupied.containsKey(landSq)) continue

                foundExtension = true
                val promotesNow = piece.type == PieceType.MAN && landR == piece.color.promotionRow
                if (promotesNow) {
                    // Reaching crownhead ends the turn immediately across American, Jamaican & Ethiopian Dama
                    results.add(
                        Move(
                            from = originSquare,
                            to = landSq,
                            path = pathSoFar + landSq,
                            captures = capturesOrdered + midSq,
                            promotes = true
                        )
                    )
                } else {
                    dfsCapture(
                        originSquare = originSquare,
                        currentSquare = landSq,
                        piece = piece,
                        variant = variant,
                        occupied = occupied,
                        capturedSoFar = capturedSoFar + midSq,
                        pathSoFar = pathSoFar + landSq,
                        capturesOrdered = capturesOrdered + midSq,
                        results = results
                    )
                }
            }
        }

        if (!foundExtension && capturesOrdered.isNotEmpty()) {
            results.add(
                Move(
                    from = originSquare,
                    to = currentSquare,
                    path = pathSoFar,
                    captures = capturesOrdered,
                    promotes = false
                )
            )
        }
    }

    private fun deduplicateMoves(moves: List<Move>): List<Move> {
        val seen = LinkedHashSet<String>()
        val unique = mutableListOf<Move>()
        for (move in moves) {
            val key = "${move.path.joinToString(",")}|${move.captures.sorted().joinToString(",")}"
            if (seen.add(key)) {
                unique.add(move)
            }
        }
        return unique
    }
}
