package com.example.data

import com.example.domain.BoardState
import com.example.domain.PlayerColor
import com.example.domain.RuleVariant

enum class DifficultyTier(val label: String) {
    FOUNDATION("Foundation"),
    INTERMEDIATE("Club"),
    MASTER("Master")
}

enum class OpeningStartGroup(
    val notation: String,
    val title: String,
    val subtitle: String
) {
    START_9_13("9-13", "9–13 Wing", "Left-side clamp & early diagonal traps"),
    START_9_14("9-14", "9–14 Double Corner", "Quiet left double-corner development"),
    START_10_14("10-14", "10–14 Spear", "Direct central wedge & counterplay"),
    START_10_15("10-15", "10–15 Kelso", "Sharp tempo fight from move one"),
    START_11_15("11-15", "11–15 Classic", "Flagship battle for the center square"),
    START_11_16("11-16", "11–16 Bristol", "Side highway & flank flexibility"),
    START_12_16("12-16", "12–16 Dundee", "Outer rim fortress & stealth attacks")
}

data class OpeningMoveStep(
    val notation: String,
    val commentary: String
)

data class OpeningMistake(
    val title: String,
    val branchAfterPly: Int,
    val blunderNotation: String,
    val blunderExplanation: String,
    val punishLine: List<OpeningMoveStep>,
    val takeaway: String
)

data class OpeningLine(
    val id: String,
    val name: String,
    val variant: RuleVariant,
    val startGroup: OpeningStartGroup,
    val variationLabel: String,
    val category: String,
    val difficulty: DifficultyTier,
    val summary: String,
    val keyIdea: String,
    val dangerWarning: String,
    val steps: List<OpeningMoveStep>,
    val mistake: OpeningMistake? = null
) {
    val fullNotation: String
        get() = steps.joinToString(" ") { it.notation }
}

data class TrapStep(
    val expectedPlayerMove: String,
    val forcedOpponentReply: String? = null,
    val commentary: String
)

data class TrapPuzzle(
    val id: String,
    val title: String,
    val variant: RuleVariant,
    val difficulty: DifficultyTier,
    val motif: String,
    val playerColor: PlayerColor,
    val initialBoard: BoardState,
    val prompt: String,
    val hint: String,
    val solution: List<TrapStep>,
    val conclusion: String
)
