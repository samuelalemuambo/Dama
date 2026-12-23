package com.example.domain

enum class RuleVariant(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val originTag: String,
    val menCaptureBackward: Boolean,
    val flyingKings: Boolean,
    val mandatoryCapture: Boolean,
    val majorityCapture: Boolean,
    val ruleSummary: String,
    val keyRules: List<String>
) {
    ETHIOPIAN(
        id = "ethiopian",
        displayName = "Ethiopian",
        subtitle = "Dama · Tankegna",
        originTag = "ዳማ",
        menCaptureBackward = true,
        flyingKings = true,
        mandatoryCapture = true,
        majorityCapture = false,
        ruleSummary = "Double corner on the left, flying kings, backward captures, and mandatory capture with no majority rule.",
        keyRules = listOf(
            "Board places the double corner on the left (playable light squares).",
            "Men capture both forward and backward diagonally.",
            "Flying kings sweep across open diagonals to attack from afar.",
            "Captures are mandatory, with no majority capture rule—choose any legal jump.",
            "Promoting mid-jump immediately stops and crowns on the back rank."
        )
    );

    companion object {
        fun fromId(@Suppress("UNUSED_PARAMETER") id: String?): RuleVariant = ETHIOPIAN
    }
}

enum class PlayerColor {
    DARK, // Red / Cinnabar — moves first from squares 1–12 toward 29–32
    LIGHT; // Ivory / Cream — moves second from squares 21–32 toward 1–4

    val opposite: PlayerColor
        get() = if (this == DARK) LIGHT else DARK

    val displayName: String
        get() = if (this == DARK) "Black" else "White"

    fun labelFor(@Suppress("UNUSED_PARAMETER") variant: RuleVariant): String = displayName

    val forwardRowDelta: Int
        get() = if (this == DARK) 1 else -1

    val promotionRow: Int
        get() = if (this == DARK) 7 else 0
}

enum class PieceType {
    MAN,
    KING
}

data class Piece(
    val color: PlayerColor,
    val type: PieceType = PieceType.MAN
)

data class SquareCoord(
    val row: Int,
    val col: Int
) {
    val isDark: Boolean
        get() = row in 0..7 && col in 0..7 && (row + col) % 2 == 1

    fun toPdnNumber(): Int {
        if (!isDark) return -1
        return row * 4 + (col / 2) + 1
    }

    companion object {
        fun fromPdnNumber(square: Int): SquareCoord {
            require(square in 1..32) { "PDN square must be between 1 and 32, got $square" }
            val index = square - 1
            val row = index / 4
            val colInRow = index % 4
            val col = if (row % 2 == 0) colInRow * 2 + 1 else colInRow * 2
            return SquareCoord(row, col)
        }
    }
}

data class Move(
    val from: Int,
    val to: Int,
    val path: List<Int>,
    val captures: List<Int> = emptyList(),
    val promotes: Boolean = false
) {
    val isCapture: Boolean
        get() = captures.isNotEmpty()

    val notation: String
        get() = if (isCapture) path.joinToString("x") else "$from-$to"
}

enum class BotDifficulty(val label: String, val searchDepth: Int, val jitter: Int) {
    CLUB("Club", 2, 24),
    MASTER("Master", 4, 8),
    GRANDMASTER("Grandmaster", 5, 0)
}

enum class GameMode(val label: String) {
    VS_BOT("Vs Computer"),
    PASS_AND_PLAY("2 Players")
}

sealed interface GameStatus {
    data object InProgress : GameStatus
    data class Won(val winner: PlayerColor, val reason: String) : GameStatus
    data class Draw(val reason: String) : GameStatus
}

data class BoardState(
    val pieces: Map<Int, Piece>,
    val turn: PlayerColor = PlayerColor.DARK,
    val variant: RuleVariant = RuleVariant.ETHIOPIAN,
    val movesWithoutCaptureOrMan: Int = 0
) {
    fun pieceAt(square: Int): Piece? = pieces[square]

    fun countPieces(color: PlayerColor): Int = pieces.values.count { it.color == color }

    fun countKings(color: PlayerColor): Int =
        pieces.values.count { it.color == color && it.type == PieceType.KING }

    companion object {
        fun initial(variant: RuleVariant = RuleVariant.ETHIOPIAN): BoardState {
            val map = buildMap {
                for (sq in 1..12) put(sq, Piece(PlayerColor.DARK, PieceType.MAN))
                for (sq in 21..32) put(sq, Piece(PlayerColor.LIGHT, PieceType.MAN))
            }
            return BoardState(pieces = map, turn = PlayerColor.DARK, variant = variant)
        }

        fun fromSetup(
            darkMen: List<Int> = emptyList(),
            darkKings: List<Int> = emptyList(),
            lightMen: List<Int> = emptyList(),
            lightKings: List<Int> = emptyList(),
            turn: PlayerColor = PlayerColor.DARK,
            variant: RuleVariant = RuleVariant.ETHIOPIAN
        ): BoardState {
            val map = buildMap {
                darkMen.forEach { put(it, Piece(PlayerColor.DARK, PieceType.MAN)) }
                darkKings.forEach { put(it, Piece(PlayerColor.DARK, PieceType.KING)) }
                lightMen.forEach { put(it, Piece(PlayerColor.LIGHT, PieceType.MAN)) }
                lightKings.forEach { put(it, Piece(PlayerColor.LIGHT, PieceType.KING)) }
            }
            return BoardState(pieces = map, turn = turn, variant = variant)
        }
    }
}
