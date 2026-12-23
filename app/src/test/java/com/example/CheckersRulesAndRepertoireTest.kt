package com.example

import com.example.data.RepertoireRepository
import com.example.domain.BoardState
import com.example.domain.CheckersEngine
import com.example.domain.GameAnalyzer
import com.example.domain.Move
import com.example.domain.PieceType
import com.example.domain.PlayerColor
import com.example.domain.RuleVariant
import com.example.domain.SquareCoord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class CheckersRulesAndRepertoireTest {

    @Test
    fun pdnRoundTripAllDarkSquares() {
        for (sq in 1..32) {
            val coord = SquareCoord.fromPdnNumber(sq)
            assertTrue("Square $sq should be playable: $coord", coord.isDark)
            assertEquals("Round trip failed for square $sq", sq, coord.toPdnNumber())
        }
    }

    @Test
    fun onlyEthiopianDamaRuleExists() {
        assertEquals(listOf(RuleVariant.ETHIOPIAN), RuleVariant.entries)
        assertEquals(RuleVariant.ETHIOPIAN, RuleVariant.fromId("american"))
        assertEquals(RuleVariant.ETHIOPIAN, RuleVariant.fromId("jamaican"))
        assertEquals(RuleVariant.ETHIOPIAN, RuleVariant.fromId("ethiopian"))
    }

    @Test
    fun ethiopianMenCanCaptureBackward() {
        val state = BoardState.fromSetup(
            darkMen = listOf(18),
            lightMen = listOf(14),
            turn = PlayerColor.DARK,
            variant = RuleVariant.ETHIOPIAN
        )
        val moves = CheckersEngine.legalMoves(state)
        assertTrue("Ethiopian Dama man MUST capture backward: $moves", moves.any { it.isCapture && it.to == 9 })
    }

    @Test
    fun noMajorityCaptureRuleAllowsChoosingAnyCapture() {
        val state = BoardState.fromSetup(
            darkMen = listOf(9, 12, 6),
            lightMen = listOf(14, 16, 22, 30),
            turn = PlayerColor.DARK,
            variant = RuleVariant.ETHIOPIAN
        )
        val moves = CheckersEngine.legalMoves(state)
        val notations = moves.map { it.notation }.toSet()
        assertTrue("All moves must still be captures (mandatory capture)", moves.all { it.isCapture })
        assertTrue("Single capture 12x19 should be legal without majority rule: $notations", "12x19" in notations)
        assertTrue("Double capture 9x18x25 should be legal: $notations", "9x18x25" in notations)
        assertEquals("majorityCapture flag must be false", false, RuleVariant.ETHIOPIAN.majorityCapture)
    }

    @Test
    fun flyingKingCanCaptureAcrossLongDiagonal() {
        val state = BoardState.fromSetup(
            darkKings = listOf(4),
            lightMen = listOf(15),
            turn = PlayerColor.DARK,
            variant = RuleVariant.ETHIOPIAN
        )
        val moves = CheckersEngine.legalMoves(state)
        assertNotNull(moves.firstOrNull { it.from == 4 && it.captures == listOf(15) && it.to == 25 })
        assertEquals(PieceType.KING, state.pieceAt(4)?.type)
    }

    @Test
    fun validateEveryOpeningAndMistakeLineUnderEthiopianRules() {
        val errors = mutableListOf<String>()
        val groupsPresent = RepertoireRepository.openings.map { it.startGroup }.toSet()
        assertEquals(
            "All 7 opening start categories must be present",
            com.example.data.OpeningStartGroup.entries.toSet(),
            groupsPresent
        )
        for (group in com.example.data.OpeningStartGroup.entries) {
            val count = RepertoireRepository.openingsForGroup(group).size
            assertTrue("Opening start ${group.notation} must have at least 3 variations, got $count", count >= 3)
        }
        for (opening in RepertoireRepository.openings) {
            if (opening.variant != RuleVariant.ETHIOPIAN) {
                errors.add("Opening '${opening.id}' is not ETHIOPIAN")
            }
            if (opening.steps.firstOrNull()?.notation != opening.startGroup.notation) {
                errors.add(
                    "Opening '${opening.id}' first move '${opening.steps.firstOrNull()?.notation}' does not match group '${opening.startGroup.notation}'"
                )
            }
            val mainStates = mutableListOf(BoardState.initial(RuleVariant.ETHIOPIAN))
            var state = mainStates.first()
            for ((idx, step) in opening.steps.withIndex()) {
                val move = CheckersEngine.findMoveByNotation(state, step.notation)
                if (move == null) {
                    val legal = CheckersEngine.legalMoves(state).map { it.notation }
                    errors.add(
                        "Opening '${opening.id}' step ${idx + 1} '${step.notation}' ILLEGAL! Legal: $legal"
                    )
                    break
                }
                state = CheckersEngine.applyMove(state, move)
                mainStates.add(state)
            }
            val mistake = opening.mistake
            if (mistake != null) {
                val branchState = mainStates.getOrNull(mistake.branchAfterPly)
                if (branchState == null) {
                    errors.add("Opening '${opening.id}' mistake branchAfterPly out of bounds")
                } else {
                    val blunder = CheckersEngine.findMoveByNotation(branchState, mistake.blunderNotation)
                    if (blunder == null) {
                        val legal = CheckersEngine.legalMoves(branchState).map { it.notation }
                        errors.add(
                            "Opening '${opening.id}' mistake '${mistake.blunderNotation}' ILLEGAL! Legal: $legal"
                        )
                    } else {
                        var mState = CheckersEngine.applyMove(branchState, blunder)
                        for ((pIdx, pStep) in mistake.punishLine.withIndex()) {
                            val pMove = CheckersEngine.findMoveByNotation(mState, pStep.notation)
                            if (pMove == null) {
                                val legal = CheckersEngine.legalMoves(mState).map { it.notation }
                                errors.add(
                                    "Opening '${opening.id}' punish step ${pIdx + 1} '${pStep.notation}' ILLEGAL! Legal: $legal"
                                )
                                break
                            }
                            mState = CheckersEngine.applyMove(mState, pMove)
                        }
                    }
                }
            }
        }
        if (errors.isNotEmpty()) fail(errors.joinToString("\n"))
    }

    @Test
    fun validateEveryTrapUnderEthiopianRules() {
        val errors = mutableListOf<String>()
        for (trap in RepertoireRepository.traps) {
            if (trap.variant != RuleVariant.ETHIOPIAN) {
                errors.add("Trap '${trap.id}' is not ETHIOPIAN")
            }
            var state = trap.initialBoard
            for ((idx, step) in trap.solution.withIndex()) {
                val playerMove = CheckersEngine.findMoveByNotation(state, step.expectedPlayerMove)
                if (playerMove == null) {
                    val legal = CheckersEngine.legalMoves(state).map { it.notation }
                    errors.add(
                        "Trap '${trap.id}' step ${idx + 1} player '${step.expectedPlayerMove}' ILLEGAL! Legal: $legal"
                    )
                    break
                }
                state = CheckersEngine.applyMove(state, playerMove)
                val replyNotation = step.forcedOpponentReply
                if (replyNotation != null) {
                    val oppMove = CheckersEngine.findMoveByNotation(state, replyNotation)
                    if (oppMove == null) {
                        val legal = CheckersEngine.legalMoves(state).map { it.notation }
                        errors.add(
                            "Trap '${trap.id}' step ${idx + 1} opponent reply '$replyNotation' ILLEGAL! Legal: $legal"
                        )
                        break
                    }
                    state = CheckersEngine.applyMove(state, oppMove)
                }
            }
        }
        if (errors.isNotEmpty()) fail(errors.joinToString("\n"))
    }

    @Test
    fun gameAnalyzerClassifiesMovesAndBuildsCurve() {
        val initial = BoardState.initial(RuleVariant.ETHIOPIAN)
        val line = listOf("11-15", "22-18", "15x22", "25x18")
        val history = mutableListOf(initial)
        val moves = mutableListOf<Move>()
        var curr = initial
        for (nota in line) {
            val m = CheckersEngine.findMoveByNotation(curr, nota)!!
            curr = CheckersEngine.applyMove(curr, m)
            moves.add(m)
            history.add(curr)
        }
        val report = GameAnalyzer.analyzeGame(history, moves, searchDepth = 2)
        assertEquals(4, report.analyzedMoves.size)
        assertEquals(5, report.evalCurveRed.size)
        assertTrue(report.redStats.accuracyPercent in 5..100)
        assertTrue(report.ivoryStats.accuracyPercent in 5..100)
    }
}
