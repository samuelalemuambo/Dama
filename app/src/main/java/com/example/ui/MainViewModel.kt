package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClubPreferences
import com.example.data.DifficultyTier
import com.example.data.OpeningLine
import com.example.data.OpeningStartGroup
import com.example.data.PreferencesRepository
import com.example.data.RepertoireRepository
import com.example.data.TrapPuzzle
import com.example.domain.BoardState
import com.example.domain.BotDifficulty
import com.example.domain.CheckersAi
import com.example.domain.CheckersEngine
import com.example.domain.GameAnalysisReport
import com.example.domain.GameAnalyzer
import com.example.domain.GameMode
import com.example.domain.GameStatus
import com.example.domain.Move
import com.example.domain.MoveQuality
import com.example.domain.PlayerColor
import com.example.domain.RuleVariant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ClubTab(val label: String) {
    CLUB("Club"),
    PLAY("Play"),
    OPENINGS("Openings"),
    TRAPS("Traps")
}

data class PlayUiState(
    val board: BoardState = BoardState.initial(RuleVariant.ETHIOPIAN),
    val history: List<BoardState> = listOf(BoardState.initial(RuleVariant.ETHIOPIAN)),
    val moveLog: List<Move> = emptyList(),
    val selectedSquare: Int? = null,
    val legalMovesForSelected: List<Move> = emptyList(),
    val mandatoryOrigins: Set<Int> = emptySet(),
    val maxCaptures: Int = 0,
    val hintMove: Move? = null,
    val lastMove: Move? = null,
    val gameMode: GameMode = GameMode.VS_BOT,
    val botDifficulty: BotDifficulty = BotDifficulty.CLUB,
    val humanColor: PlayerColor = PlayerColor.DARK,
    val flipped: Boolean = false,
    val isBotThinking: Boolean = false,
    val status: GameStatus = GameStatus.InProgress,
    val customOriginTitle: String? = null,
    val showLiveAnalysis: Boolean = true,
    val liveEvalDark: Int = 0,
    val liveBestMove: Move? = null,
    val isEvalUpdating: Boolean = false
)

data class OpeningExplorerState(
    val opening: OpeningLine,
    val states: List<BoardState>,
    val moves: List<Move>,
    val stepIndex: Int = 0,
    val flipped: Boolean = true,
    val showingMistake: Boolean = false,
    val mistakeStates: List<BoardState> = emptyList(),
    val mistakeMoves: List<Move> = emptyList(),
    val mistakeStepIndex: Int = 0
) {
    val activeStates: List<BoardState> get() = if (showingMistake) mistakeStates else states
    val activeMoves: List<Move> get() = if (showingMistake) mistakeMoves else moves
    val activeStepIndex: Int get() = if (showingMistake) mistakeStepIndex else stepIndex

    val currentBoard: BoardState
        get() = activeStates.getOrElse(activeStepIndex) { states.first() }

    val lastMove: Move?
        get() = if (activeStepIndex > 0) activeMoves.getOrNull(activeStepIndex - 1) else null

    val mistakeMoveHighlight: Move?
        get() = if (showingMistake && mistakeStepIndex == 1) mistakeMoves.firstOrNull() else null

    val currentCommentary: String
        get() {
            if (showingMistake) {
                val m = opening.mistake ?: return opening.summary
                return when (mistakeStepIndex) {
                    0 -> "Position right before the common mistake (${m.blunderNotation}). Step forward to see why it fails!"
                    1 -> "BLUNDER ${m.blunderNotation}: ${m.blunderExplanation}"
                    else -> m.punishLine.getOrNull(mistakeStepIndex - 2)?.commentary ?: m.takeaway
                }
            }
            return if (stepIndex == 0) {
                opening.summary
            } else {
                opening.steps.getOrNull(stepIndex - 1)?.commentary ?: opening.summary
            }
        }
}

data class TrapTrainerState(
    val trap: TrapPuzzle,
    val board: BoardState,
    val stepIndex: Int = 0,
    val selectedSquare: Int? = null,
    val legalMovesForSelected: List<Move> = emptyList(),
    val mandatoryOrigins: Set<Int> = emptySet(),
    val lastMove: Move? = null,
    val hintMove: Move? = null,
    val showHintText: Boolean = false,
    val feedback: String = trap.prompt,
    val feedbackTone: FeedbackTone = FeedbackTone.NEUTRAL,
    val isCompleted: Boolean = false,
    val isAnimatingOpponent: Boolean = false,
    val flipped: Boolean = trap.playerColor == PlayerColor.DARK
)

data class AnalysisUiState(
    val isOpen: Boolean = false,
    val isAnalyzing: Boolean = false,
    val report: GameAnalysisReport? = null,
    val selectedPlyIndex: Int = -1, // -1 = initial, 0..n-1 = after move plyIndex
    val showBestMoveArrow: Boolean = true,
    val flipped: Boolean = false
) {
    val activeAnalyzedMove
        get() = report?.analyzedMoves?.getOrNull(selectedPlyIndex)

    val currentBoard: BoardState?
        get() {
            val r = report ?: return null
            if (selectedPlyIndex < 0) return r.analyzedMoves.firstOrNull()?.stateBefore
            return r.analyzedMoves.getOrNull(selectedPlyIndex)?.stateAfter
        }

    val currentEvalRed: Int
        get() {
            val r = report ?: return 0
            return r.evalCurveRed.getOrElse(selectedPlyIndex + 1) { 0 }
        }
}

enum class FeedbackTone { NEUTRAL, SUCCESS, ERROR }

data class DamaUiState(
    val activeTab: ClubTab = ClubTab.CLUB,
    val prefs: ClubPreferences = ClubPreferences(),
    val play: PlayUiState = PlayUiState(),
    val analysis: AnalysisUiState = AnalysisUiState(),
    val openingFilterVariant: RuleVariant? = null,
    val openingFilterStartGroup: OpeningStartGroup? = null,
    val openingExplorer: OpeningExplorerState? = null,
    val trapFilterVariant: RuleVariant? = null,
    val trapFilterDifficulty: DifficultyTier? = null,
    val trapTrainer: TrapTrainerState? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val _uiState = MutableStateFlow(DamaUiState())
    val uiState: StateFlow<DamaUiState> = _uiState.asStateFlow()

    private var botJob: Job? = null
    private var trapReplyJob: Job? = null
    private var analysisJob: Job? = null
    private var evalJob: Job? = null

    init {
        viewModelScope.launch {
            var initialized = false
            prefsRepo.preferences.collect { prefs ->
                _uiState.update { state ->
                    if (!initialized) {
                        initialized = true
                        val fresh = createFreshPlayState(
                            variant = prefs.selectedVariant,
                            mode = state.play.gameMode,
                            difficulty = state.play.botDifficulty,
                            humanColor = state.play.humanColor,
                            showLiveAnalysis = state.play.showLiveAnalysis
                        )
                        state.copy(
                            prefs = prefs,
                            play = fresh
                        )
                    } else {
                        state.copy(prefs = prefs)
                    }
                }
            }
        }
        refreshLiveEval(_uiState.value.play.board)
    }

    fun selectTab(tab: ClubTab) {
        _uiState.update { it.copy(activeTab = tab, analysis = it.analysis.copy(isOpen = false)) }
    }

    fun selectVariant(variant: RuleVariant, jumpToPlay: Boolean = false) {
        viewModelScope.launch { prefsRepo.setSelectedVariant(variant) }
        botJob?.cancel()
        _uiState.update { state ->
            val fresh = createFreshPlayState(
                variant = variant,
                mode = state.play.gameMode,
                difficulty = state.play.botDifficulty,
                humanColor = state.play.humanColor
            )
            state.copy(
                play = fresh,
                analysis = AnalysisUiState(),
                activeTab = if (jumpToPlay) ClubTab.PLAY else state.activeTab
            )
        }
        maybeTriggerBotMove()
    }

    fun openVariantOpenings(variant: RuleVariant) {
        viewModelScope.launch { prefsRepo.setSelectedVariant(variant) }
        _uiState.update {
            it.copy(
                activeTab = ClubTab.OPENINGS,
                analysis = it.analysis.copy(isOpen = false),
                openingFilterVariant = variant,
                openingExplorer = null
            )
        }
    }

    fun openVariantTraps(variant: RuleVariant) {
        viewModelScope.launch { prefsRepo.setSelectedVariant(variant) }
        _uiState.update {
            it.copy(
                activeTab = ClubTab.TRAPS,
                analysis = it.analysis.copy(isOpen = false),
                trapFilterVariant = variant,
                trapTrainer = null
            )
        }
    }

    // ==================== LIVE PLAY ====================

    fun startNewGame(
        variant: RuleVariant = _uiState.value.play.board.variant,
        mode: GameMode = _uiState.value.play.gameMode,
        difficulty: BotDifficulty = _uiState.value.play.botDifficulty,
        humanColor: PlayerColor = _uiState.value.play.humanColor,
        customBoard: BoardState? = null,
        originTitle: String? = null
    ) {
        botJob?.cancel()
        if (variant != _uiState.value.prefs.selectedVariant) {
            viewModelScope.launch { prefsRepo.setSelectedVariant(variant) }
        }
        _uiState.update { state ->
            state.copy(
                activeTab = ClubTab.PLAY,
                analysis = AnalysisUiState(),
                play = createFreshPlayState(
                    variant = variant,
                    mode = mode,
                    difficulty = difficulty,
                    humanColor = humanColor,
                    customBoard = customBoard,
                    originTitle = originTitle,
                    showLiveAnalysis = state.play.showLiveAnalysis
                )
            )
        }
        refreshLiveEval(_uiState.value.play.board)
        maybeTriggerBotMove()
    }

    fun onPlaySquareTap(square: Int) {
        val play = _uiState.value.play
        if (play.status != GameStatus.InProgress || play.isBotThinking) return
        if (play.gameMode == GameMode.VS_BOT && play.board.turn != play.humanColor) return

        val chosenMove = play.legalMovesForSelected.firstOrNull { it.to == square }
        if (chosenMove != null) {
            executePlayMove(chosenMove)
            return
        }

        val piece = play.board.pieceAt(square)
        if (piece != null && piece.color == play.board.turn) {
            val moves = CheckersEngine.legalMovesFrom(play.board, square)
            _uiState.update {
                it.copy(
                    play = it.play.copy(
                        selectedSquare = if (moves.isNotEmpty()) square else null,
                        legalMovesForSelected = moves
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    play = it.play.copy(
                        selectedSquare = null,
                        legalMovesForSelected = emptyList()
                    )
                )
            }
        }
    }

    private fun executePlayMove(move: Move) {
        val current = _uiState.value.play
        val nextBoard = CheckersEngine.applyMove(current.board, move)
        val status = CheckersEngine.evaluateStatus(nextBoard)
        val mandatoryOrigins = computeMandatoryOrigins(nextBoard)
        val maxCap = if (mandatoryOrigins.isNotEmpty()) CheckersEngine.maxCaptureCount(nextBoard) else 0

        _uiState.update {
            it.copy(
                play = current.copy(
                    board = nextBoard,
                    history = current.history + nextBoard,
                    moveLog = current.moveLog + move,
                    selectedSquare = null,
                    legalMovesForSelected = emptyList(),
                    mandatoryOrigins = mandatoryOrigins,
                    maxCaptures = maxCap,
                    hintMove = null,
                    lastMove = move,
                    status = status,
                    liveBestMove = null
                )
            )
        }
        refreshLiveEval(nextBoard)
        maybeTriggerBotMove()
    }

    private fun maybeTriggerBotMove() {
        val play = _uiState.value.play
        if (play.status != GameStatus.InProgress) return
        if (play.gameMode != GameMode.VS_BOT) return
        if (play.board.turn == play.humanColor) return

        botJob?.cancel()
        _uiState.update { it.copy(play = it.play.copy(isBotThinking = true)) }
        val snapshot = play.board
        val difficulty = play.botDifficulty
        botJob = viewModelScope.launch {
            delay(360)
            val bestMove = withContext(Dispatchers.Default) {
                CheckersAi.pickBestMove(snapshot, difficulty)
            }
            _uiState.update { it.copy(play = it.play.copy(isBotThinking = false)) }
            if (bestMove != null && _uiState.value.play.board == snapshot) {
                executePlayMove(bestMove)
            }
        }
    }

    fun undoMove() {
        val play = _uiState.value.play
        if (play.history.size <= 1) return
        botJob?.cancel()
        val stepsBack = if (play.gameMode == GameMode.VS_BOT && play.history.size >= 3 && play.board.turn == play.humanColor) {
            2
        } else {
            1
        }
        val targetIndex = (play.history.size - 1 - stepsBack).coerceAtLeast(0)
        val targetBoard = play.history[targetIndex]
        val newHistory = play.history.take(targetIndex + 1)
        val newLog = play.moveLog.take(targetIndex)
        val mandatoryOrigins = computeMandatoryOrigins(targetBoard)
        _uiState.update {
            it.copy(
                play = play.copy(
                    board = targetBoard,
                    history = newHistory,
                    moveLog = newLog,
                    selectedSquare = null,
                    legalMovesForSelected = emptyList(),
                    mandatoryOrigins = mandatoryOrigins,
                    maxCaptures = if (mandatoryOrigins.isNotEmpty()) CheckersEngine.maxCaptureCount(targetBoard) else 0,
                    hintMove = null,
                    lastMove = newLog.lastOrNull(),
                    isBotThinking = false,
                    status = CheckersEngine.evaluateStatus(targetBoard),
                    liveBestMove = null
                )
            )
        }
        refreshLiveEval(targetBoard)
    }

    fun requestHint() {
        val play = _uiState.value.play
        if (play.status != GameStatus.InProgress || play.isBotThinking) return
        val snapshot = play.board
        viewModelScope.launch {
            val hint = withContext(Dispatchers.Default) {
                CheckersAi.pickBestMove(snapshot, BotDifficulty.MASTER)
            }
            if (_uiState.value.play.board == snapshot) {
                _uiState.update { it.copy(play = it.play.copy(hintMove = hint)) }
            }
        }
    }

    fun toggleLiveAnalysis() {
        val next = !_uiState.value.play.showLiveAnalysis
        _uiState.update {
            it.copy(
                play = it.play.copy(
                    showLiveAnalysis = next,
                    hintMove = if (next) it.play.hintMove else null
                )
            )
        }
        if (next) {
            refreshLiveEval(_uiState.value.play.board)
        } else {
            evalJob?.cancel()
        }
    }

    fun showLiveBestMoveOnBoard() {
        val best = _uiState.value.play.liveBestMove ?: return
        _uiState.update { it.copy(play = it.play.copy(hintMove = best)) }
    }

    private fun refreshLiveEval(board: BoardState) {
        if (!_uiState.value.play.showLiveAnalysis) return
        evalJob?.cancel()
        _uiState.update { it.copy(play = it.play.copy(isEvalUpdating = true)) }
        evalJob = viewModelScope.launch {
            val (evalDark, bestMove) = withContext(Dispatchers.Default) {
                GameAnalyzer.evaluateLivePosition(board, depth = 3)
            }
            if (_uiState.value.play.board == board) {
                _uiState.update {
                    it.copy(
                        play = it.play.copy(
                            liveEvalDark = evalDark,
                            liveBestMove = bestMove,
                            isEvalUpdating = false
                        )
                    )
                }
            }
        }
    }

    fun flipPlayBoard() {
        _uiState.update { it.copy(play = it.play.copy(flipped = !it.play.flipped)) }
    }

    fun toggleSquareNumbers() {
        val next = !_uiState.value.prefs.showSquareNumbers
        viewModelScope.launch { prefsRepo.setShowSquareNumbers(next) }
    }

    // ==================== GAME ANALYSIS ====================

    fun analyzeCurrentGame() {
        val play = _uiState.value.play
        if (play.moveLog.isEmpty()) return
        analysisJob?.cancel()
        val historySnapshot = play.history
        val movesSnapshot = play.moveLog
        val defaultFlipped = play.flipped

        _uiState.update {
            it.copy(
                analysis = AnalysisUiState(
                    isOpen = true,
                    isAnalyzing = true,
                    flipped = defaultFlipped
                )
            )
        }

        analysisJob = viewModelScope.launch {
            val report = withContext(Dispatchers.Default) {
                GameAnalyzer.analyzeGame(
                    history = historySnapshot,
                    moveLog = movesSnapshot,
                    searchDepth = 3
                )
            }
            val firstMistakePly = report.keyMistakes.firstOrNull()?.plyIndex
            val initialSelectedPly = firstMistakePly ?: (report.analyzedMoves.lastIndex)
            _uiState.update {
                it.copy(
                    analysis = it.analysis.copy(
                        isAnalyzing = false,
                        report = report,
                        selectedPlyIndex = initialSelectedPly
                    )
                )
            }
        }
    }

    fun closeAnalysis() {
        analysisJob?.cancel()
        _uiState.update { it.copy(analysis = it.analysis.copy(isOpen = false)) }
    }

    fun selectAnalysisPly(plyIndex: Int) {
        _uiState.update { state ->
            val maxPly = state.analysis.report?.analyzedMoves?.lastIndex ?: -1
            state.copy(
                analysis = state.analysis.copy(
                    selectedPlyIndex = plyIndex.coerceIn(-1, maxPly)
                )
            )
        }
    }

    fun toggleAnalysisBestMoveArrow() {
        _uiState.update {
            it.copy(analysis = it.analysis.copy(showBestMoveArrow = !it.analysis.showBestMoveArrow))
        }
    }

    fun flipAnalysisBoard() {
        _uiState.update {
            it.copy(analysis = it.analysis.copy(flipped = !it.analysis.flipped))
        }
    }

    fun jumpToNextMistake() {
        val analysis = _uiState.value.analysis
        val mistakes = analysis.report?.keyMistakes ?: return
        if (mistakes.isEmpty()) return
        val next = mistakes.firstOrNull { it.plyIndex > analysis.selectedPlyIndex } ?: mistakes.first()
        selectAnalysisPly(next.plyIndex)
    }

    fun retryFromAnalysisPosition() {
        val analyzed = _uiState.value.analysis.activeAnalyzedMove ?: return
        val retryBoard = analyzed.stateBefore
        val humanSide = retryBoard.turn
        startNewGame(
            variant = retryBoard.variant,
            mode = GameMode.VS_BOT,
            difficulty = _uiState.value.play.botDifficulty,
            humanColor = humanSide,
            customBoard = retryBoard,
            originTitle = "Retry Move ${analyzed.plyIndex + 1}"
        )
    }

    // ==================== OPENINGS ====================

    fun setOpeningFilter(variant: RuleVariant?) {
        _uiState.update { it.copy(openingFilterVariant = variant) }
    }

    fun setOpeningStartGroup(group: OpeningStartGroup?) {
        _uiState.update { it.copy(openingFilterStartGroup = group) }
    }

    fun openOpeningExplorer(opening: OpeningLine) {
        val states = mutableListOf(BoardState.initial(opening.variant))
        val moves = mutableListOf<Move>()
        var current = states.first()
        for (step in opening.steps) {
            val move = CheckersEngine.findMoveByNotation(current, step.notation) ?: break
            current = CheckersEngine.applyMove(current, move)
            moves.add(move)
            states.add(current)
        }

        // Precompute interactive mistake branch if available
        val mistake = opening.mistake
        val mistakeStates = mutableListOf<BoardState>()
        val mistakeMoves = mutableListOf<Move>()
        if (mistake != null && mistake.branchAfterPly < states.size) {
            var mCurr = states[mistake.branchAfterPly]
            mistakeStates.add(mCurr)
            val blunderMove = CheckersEngine.findMoveByNotation(mCurr, mistake.blunderNotation)
            if (blunderMove != null) {
                mCurr = CheckersEngine.applyMove(mCurr, blunderMove)
                mistakeMoves.add(blunderMove)
                mistakeStates.add(mCurr)
                for (pStep in mistake.punishLine) {
                    val pMove = CheckersEngine.findMoveByNotation(mCurr, pStep.notation) ?: break
                    mCurr = CheckersEngine.applyMove(mCurr, pMove)
                    mistakeMoves.add(pMove)
                    mistakeStates.add(mCurr)
                }
            }
        }

        _uiState.update {
            it.copy(
                openingExplorer = OpeningExplorerState(
                    opening = opening,
                    states = states,
                    moves = moves,
                    stepIndex = 0,
                    flipped = false,
                    showingMistake = false,
                    mistakeStates = mistakeStates,
                    mistakeMoves = mistakeMoves,
                    mistakeStepIndex = if (mistakeMoves.isNotEmpty()) 1 else 0
                )
            )
        }
    }

    fun closeOpeningExplorer() {
        _uiState.update { it.copy(openingExplorer = null) }
    }

    fun setOpeningMistakeMode(showMistake: Boolean) {
        _uiState.update { state ->
            val explorer = state.openingExplorer ?: return@update state
            if (showMistake && explorer.mistakeMoves.isEmpty()) return@update state
            state.copy(
                openingExplorer = explorer.copy(
                    showingMistake = showMistake,
                    mistakeStepIndex = if (showMistake) 1 else explorer.mistakeStepIndex
                )
            )
        }
    }

    fun stepOpeningTo(index: Int) {
        _uiState.update { state ->
            val explorer = state.openingExplorer ?: return@update state
            if (explorer.showingMistake) {
                val clamped = index.coerceIn(0, explorer.mistakeStates.lastIndex)
                state.copy(openingExplorer = explorer.copy(mistakeStepIndex = clamped))
            } else {
                val clamped = index.coerceIn(0, explorer.states.lastIndex)
                state.copy(openingExplorer = explorer.copy(stepIndex = clamped))
            }
        }
    }

    fun flipOpeningBoard() {
        _uiState.update { state ->
            val explorer = state.openingExplorer ?: return@update state
            state.copy(openingExplorer = explorer.copy(flipped = !explorer.flipped))
        }
    }

    fun toggleOpeningMastered(id: String) {
        viewModelScope.launch { prefsRepo.toggleMasteredOpening(id) }
    }

    fun practiceOpeningPosition() {
        val explorer = _uiState.value.openingExplorer ?: return
        val board = explorer.currentBoard
        val humanColor = board.turn
        startNewGame(
            variant = explorer.opening.variant,
            mode = GameMode.VS_BOT,
            difficulty = _uiState.value.play.botDifficulty,
            humanColor = humanColor,
            customBoard = board,
            originTitle = explorer.opening.name
        )
        _uiState.update { it.copy(openingExplorer = null) }
    }

    // ==================== TRAPS ====================

    fun setTrapFilterVariant(variant: RuleVariant?) {
        _uiState.update { it.copy(trapFilterVariant = variant) }
    }

    fun setTrapFilterDifficulty(tier: DifficultyTier?) {
        _uiState.update { it.copy(trapFilterDifficulty = tier) }
    }

    fun openTrap(trap: TrapPuzzle) {
        trapReplyJob?.cancel()
        val mandatory = computeMandatoryOrigins(trap.initialBoard)
        _uiState.update {
            it.copy(
                trapTrainer = TrapTrainerState(
                    trap = trap,
                    board = trap.initialBoard,
                    mandatoryOrigins = mandatory,
                    flipped = false
                )
            )
        }
    }

    fun closeTrap() {
        trapReplyJob?.cancel()
        _uiState.update { it.copy(trapTrainer = null) }
    }

    fun resetCurrentTrap() {
        val trap = _uiState.value.trapTrainer?.trap ?: return
        openTrap(trap)
    }

    fun flipTrapBoard() {
        _uiState.update { state ->
            val trainer = state.trapTrainer ?: return@update state
            state.copy(trapTrainer = trainer.copy(flipped = !trainer.flipped))
        }
    }

    fun revealTrapHint() {
        val trainer = _uiState.value.trapTrainer ?: return
        if (trainer.isCompleted || trainer.isAnimatingOpponent) return
        val step = trainer.trap.solution.getOrNull(trainer.stepIndex) ?: return
        val move = CheckersEngine.findMoveByNotation(trainer.board, step.expectedPlayerMove)
        _uiState.update {
            it.copy(
                trapTrainer = trainer.copy(
                    hintMove = move,
                    showHintText = true
                )
            )
        }
    }

    fun onTrapSquareTap(square: Int) {
        val trainer = _uiState.value.trapTrainer ?: return
        if (trainer.isCompleted || trainer.isAnimatingOpponent) return

        val chosenMove = trainer.legalMovesForSelected.firstOrNull { it.to == square }
        if (chosenMove != null) {
            evaluateTrapMove(chosenMove)
            return
        }

        val piece = trainer.board.pieceAt(square)
        if (piece != null && piece.color == trainer.trap.playerColor) {
            val moves = CheckersEngine.legalMovesFrom(trainer.board, square)
            _uiState.update {
                it.copy(
                    trapTrainer = trainer.copy(
                        selectedSquare = if (moves.isNotEmpty()) square else null,
                        legalMovesForSelected = moves
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    trapTrainer = trainer.copy(
                        selectedSquare = null,
                        legalMovesForSelected = emptyList()
                    )
                )
            }
        }
    }

    private fun evaluateTrapMove(move: Move) {
        val trainer = _uiState.value.trapTrainer ?: return
        val step = trainer.trap.solution.getOrNull(trainer.stepIndex) ?: return
        val expectedMove = CheckersEngine.findMoveByNotation(trainer.board, step.expectedPlayerMove)

        val matches = expectedMove != null &&
            move.from == expectedMove.from &&
            move.to == expectedMove.to &&
            move.captures.toSet() == expectedMove.captures.toSet()

        if (!matches) {
            _uiState.update {
                it.copy(
                    trapTrainer = trainer.copy(
                        selectedSquare = null,
                        legalMovesForSelected = emptyList(),
                        feedback = "Not the trap line — ${move.notation} lets the opponent escape. Try again or tap Hint.",
                        feedbackTone = FeedbackTone.ERROR
                    )
                )
            }
            return
        }

        val afterPlayer = CheckersEngine.applyMove(trainer.board, move)
        val replyNotation = step.forcedOpponentReply

        if (replyNotation == null) {
            viewModelScope.launch { prefsRepo.markTrapSolved(trainer.trap.id) }
            _uiState.update {
                it.copy(
                    trapTrainer = trainer.copy(
                        board = afterPlayer,
                        selectedSquare = null,
                        legalMovesForSelected = emptyList(),
                        mandatoryOrigins = emptySet(),
                        lastMove = move,
                        hintMove = null,
                        feedback = step.commentary,
                        feedbackTone = FeedbackTone.SUCCESS,
                        isCompleted = true
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    trapTrainer = trainer.copy(
                        board = afterPlayer,
                        selectedSquare = null,
                        legalMovesForSelected = emptyList(),
                        mandatoryOrigins = emptySet(),
                        lastMove = move,
                        hintMove = null,
                        feedback = step.commentary,
                        feedbackTone = FeedbackTone.SUCCESS,
                        isAnimatingOpponent = true
                    )
                )
            }
            trapReplyJob?.cancel()
            trapReplyJob = viewModelScope.launch {
                delay(550)
                val oppMove = CheckersEngine.findMoveByNotation(afterPlayer, replyNotation)
                if (oppMove != null) {
                    val afterOpp = CheckersEngine.applyMove(afterPlayer, oppMove)
                    val nextMandatory = computeMandatoryOrigins(afterOpp)
                    val nextStepIndex = trainer.stepIndex + 1
                    val isDone = nextStepIndex >= trainer.trap.solution.size
                    if (isDone) {
                        prefsRepo.markTrapSolved(trainer.trap.id)
                    }
                    _uiState.update { state ->
                        val curr = state.trapTrainer ?: return@update state
                        state.copy(
                            trapTrainer = curr.copy(
                                board = afterOpp,
                                stepIndex = nextStepIndex,
                                mandatoryOrigins = nextMandatory,
                                lastMove = oppMove,
                                isAnimatingOpponent = false,
                                isCompleted = isDone,
                                feedback = if (isDone) {
                                    curr.trap.conclusion
                                } else {
                                    "Opponent replied $replyNotation. Now finish the trap!"
                                }
                            )
                        )
                    }
                }
            }
        }
    }

    fun openNextTrap() {
        val current = _uiState.value.trapTrainer?.trap ?: return
        val pool = RepertoireRepository.traps
        val idx = pool.indexOfFirst { it.id == current.id }
        val next = pool[(idx + 1) % pool.size]
        openTrap(next)
    }

    // ==================== HELPERS ====================

    private fun createFreshPlayState(
        variant: RuleVariant,
        mode: GameMode,
        difficulty: BotDifficulty,
        humanColor: PlayerColor,
        customBoard: BoardState? = null,
        originTitle: String? = null,
        showLiveAnalysis: Boolean = true
    ): PlayUiState {
        val board = customBoard ?: BoardState.initial(variant)
        val mandatory = computeMandatoryOrigins(board)
        // Ethiopian Dama matches the classic photo orientation (Black on top H1..B1, White on bottom G8..A8)
        // while keeping the double corner strictly on the LEFT in both flipped & unflipped orientations!
        val defaultFlipped = if (variant == RuleVariant.ETHIOPIAN) {
            false
        } else {
            humanColor == PlayerColor.DARK
        }
        return PlayUiState(
            board = board,
            history = listOf(board),
            moveLog = emptyList(),
            mandatoryOrigins = mandatory,
            maxCaptures = if (mandatory.isNotEmpty()) CheckersEngine.maxCaptureCount(board) else 0,
            gameMode = mode,
            botDifficulty = difficulty,
            humanColor = humanColor,
            flipped = defaultFlipped,
            status = CheckersEngine.evaluateStatus(board),
            customOriginTitle = originTitle,
            showLiveAnalysis = showLiveAnalysis
        )
    }

    private fun computeMandatoryOrigins(board: BoardState): Set<Int> {
        val moves = CheckersEngine.legalMoves(board)
        return if (board.variant.mandatoryCapture && moves.any { it.isCapture }) {
            moves.filter { it.isCapture }.map { it.from }.toSet()
        } else {
            emptySet()
        }
    }
}
