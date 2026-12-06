package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundCue
import com.example.audio.SoundEngine
import com.example.audio.VoiceChatEngine
import com.example.data.MatchRecord
import com.example.data.PlayerProfile
import com.example.data.PlayerRepository
import com.example.data.RoomMessage
import com.example.data.UiState
import com.example.data.VoiceParticipant
import com.example.data.VoiceRoom
import com.example.engine.EntryStake
import com.example.engine.GameVariant
import com.example.engine.GridCoord
import com.example.engine.JackarooActionOption
import com.example.engine.JackarooEngine
import com.example.engine.JackarooMode
import com.example.engine.JackarooMoveKind
import com.example.engine.JackarooState
import com.example.engine.LudoEngine
import com.example.engine.LudoState
import com.example.engine.MagicToolType
import com.example.engine.MatchType
import com.example.engine.MoveEventType
import com.example.engine.MoveOutcome
import com.example.engine.TableSurface
import com.example.engine.TurnPhase
import com.example.engine.VipTier
import com.example.engine.VirtualGiftDef
import com.example.engine.VoiceEffect
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PawnHopAnim(
    val seat: Int,
    val tokenIndex: Int,
    val path: List<GridCoord>,
    val progress: Float = 0f
)

data class BoardBurst(
    val id: Long,
    val coord: GridCoord,
    val seat: Int,
    val isCapture: Boolean
)

data class VictorySummary(
    val winnerSeat: Int,
    val winnerName: String,
    val humanWon: Boolean,
    val turns: Int,
    val rolls: Int,
    val captures: Int,
    val durationSec: Int,
    val coinsEarned: Int,
    val xpEarned: Int
)

data class JackarooVictorySummary(
    val winnerName: String,
    val humanWon: Boolean,
    val turns: Int,
    val captures: Int,
    val durationSec: Int,
    val coinsEarned: Int,
    val xpEarned: Int
)

class LudoViewModel(
    private val uid: String,
    private val defaultDisplayName: String?,
    private val repository: PlayerRepository,
    val soundEngine: SoundEngine,
    val hapticEngine: HapticEngine,
    val voiceEngine: VoiceChatEngine
) : ViewModel() {

    val profileState: StateFlow<UiState<PlayerProfile?>> =
        repository.observeProfile(uid)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val matchesState: StateFlow<UiState<List<MatchRecord>>> =
        repository.observeRecentMatches(uid)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val voiceRoomsState: StateFlow<UiState<List<VoiceRoom>>> =
        repository.observeVoiceRooms()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    private val _selectedVariant = MutableStateFlow(GameVariant.CLASSIC)
    val selectedVariant: StateFlow<GameVariant> = _selectedVariant.asStateFlow()

    private val _selectedMatchType = MutableStateFlow(MatchType.BOT_1V1)
    val selectedMatchType: StateFlow<MatchType> = _selectedMatchType.asStateFlow()

    private val _selectedEntryStake = MutableStateFlow(EntryStake.PRACTICE)
    val selectedEntryStake: StateFlow<EntryStake> = _selectedEntryStake.asStateFlow()

    private val _selectedJackarooMode = MutableStateFlow(JackarooMode.BASIC)
    val selectedJackarooMode: StateFlow<JackarooMode> = _selectedJackarooMode.asStateFlow()

    private val _gameState = MutableStateFlow<LudoState?>(null)
    val gameState: StateFlow<LudoState?> = _gameState.asStateFlow()

    private val _jackarooState = MutableStateFlow<JackarooState?>(null)
    val jackarooState: StateFlow<JackarooState?> = _jackarooState.asStateFlow()

    private val _pawnHop = MutableStateFlow<PawnHopAnim?>(null)
    val pawnHop: StateFlow<PawnHopAnim?> = _pawnHop.asStateFlow()

    private val _diceRollSeq = MutableStateFlow(0)
    val diceRollSeq: StateFlow<Int> = _diceRollSeq.asStateFlow()

    private val _boardShakeSeq = MutableStateFlow(0)
    val boardShakeSeq: StateFlow<Int> = _boardShakeSeq.asStateFlow()

    private val _burst = MutableStateFlow<BoardBurst?>(null)
    val burst: StateFlow<BoardBurst?> = _burst.asStateFlow()

    private val _elapsedSec = MutableStateFlow(0)
    val elapsedSec: StateFlow<Int> = _elapsedSec.asStateFlow()

    private val _turnProgress = MutableStateFlow(1f)
    val turnProgress: StateFlow<Float> = _turnProgress.asStateFlow()

    private val _undoSecondsLeft = MutableStateFlow(0)
    val undoSecondsLeft: StateFlow<Int> = _undoSecondsLeft.asStateFlow()

    private val _autoPlay = MutableStateFlow(false)
    val autoPlay: StateFlow<Boolean> = _autoPlay.asStateFlow()

    private val _victorySummary = MutableStateFlow<VictorySummary?>(null)
    val victorySummary: StateFlow<VictorySummary?> = _victorySummary.asStateFlow()

    private val _jackarooVictorySummary = MutableStateFlow<JackarooVictorySummary?>(null)
    val jackarooVictorySummary: StateFlow<JackarooVictorySummary?> = _jackarooVictorySummary.asStateFlow()

    private val _latestMatchReaction = MutableStateFlow<Pair<String, Int>?>(null)
    val latestMatchReaction: StateFlow<Pair<String, Int>?> = _latestMatchReaction.asStateFlow()

    private val _activeRoom = MutableStateFlow<VoiceRoom?>(null)
    val activeRoom: StateFlow<VoiceRoom?> = _activeRoom.asStateFlow()

    private val _roomParticipants = MutableStateFlow<List<VoiceParticipant>>(emptyList())
    val roomParticipants: StateFlow<List<VoiceParticipant>> = _roomParticipants.asStateFlow()

    private val _roomMessages = MutableStateFlow<List<RoomMessage>>(emptyList())
    val roomMessages: StateFlow<List<RoomMessage>> = _roomMessages.asStateFlow()

    val isMicLive: StateFlow<Boolean> = voiceEngine.isRecording
    val micLevel: StateFlow<Float> = voiceEngine.micLevel
    val activeVoiceEffect: StateFlow<VoiceEffect> = voiceEngine.activeEffect
    val isSpeakerMuted: StateFlow<Boolean> = voiceEngine.isSpeakerMuted

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var reactionCounter = 0

    private var botJob: Job? = null
    private var jackarooBotJob: Job? = null
    private var timerJob: Job? = null
    private var turnClockJob: Job? = null
    private var undoClockJob: Job? = null
    private var stickerClearJob: Job? = null
    private var roomObserveJobs: List<Job> = emptyList()
    private val playedClipIds = mutableSetOf<String>()
    private var clipsPrimed = false
    private var matchSaved = false
    private var jackarooSaved = false
    private var roomsSeeded = false

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(defaultDisplayName)
        }
        profileState
            .onEach { state ->
                if (state is UiState.Success && state.data != null) {
                    val p = state.data
                    soundEngine.setSfxEnabled(p.soundEnabled)
                    soundEngine.setMusicEnabled(p.musicEnabled)
                    hapticEngine.setEnabled(p.hapticsEnabled)
                    voiceEngine.setEffect(VoiceEffect.fromKey(p.voiceEffect))
                    if (!roomsSeeded) {
                        roomsSeeded = true
                        viewModelScope.launch { repository.ensureDefaultVoiceRoomsSeeded(p) }
                    }
                }
            }
            .launchIn(viewModelScope)
        voiceRoomsState
            .onEach { state ->
                val cur = _activeRoom.value
                if (cur != null && state is UiState.Success) {
                    val fresh = state.data.firstOrNull { it.id == cur.id }
                    if (fresh != null) {
                        _activeRoom.value = fresh
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun currentProfile(): PlayerProfile =
        (profileState.value as? UiState.Success)?.data ?: PlayerProfile(userId = uid)

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun selectVariant(variant: GameVariant) {
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _selectedVariant.value = variant
    }

    fun selectMatchType(type: MatchType) {
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _selectedMatchType.value = type
    }

    fun selectEntryStake(stake: EntryStake) {
        val prof = currentProfile()
        if (stake.requiresBaron && VipTier.fromKey(prof.vipTier) != VipTier.BARON) {
            _toastMessage.value = "Baron Suite 50K requires VIP Baron membership"
            return
        }
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _selectedEntryStake.value = stake
    }

    fun selectJackarooMode(mode: JackarooMode) {
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _selectedJackarooMode.value = mode
    }

    fun startMatch(
        variant: GameVariant = _selectedVariant.value,
        matchType: MatchType = _selectedMatchType.value,
        stake: EntryStake = _selectedEntryStake.value
    ) {
        val p = currentProfile()
        if (stake.requiresBaron && VipTier.fromKey(p.vipTier) != VipTier.BARON) {
            _toastMessage.value = "Baron Suite requires VIP Baron membership"
            return
        }
        if (stake.coins > 0 && p.coins < stake.coins) {
            _toastMessage.value = "Need ${stake.coins} Coins for ${stake.label}"
            return
        }

        cancelMatchCoroutines()
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _selectedVariant.value = variant
        _selectedMatchType.value = matchType
        _selectedEntryStake.value = stake
        _autoPlay.value = false
        _victorySummary.value = null
        _jackarooState.value = null
        _jackarooVictorySummary.value = null
        _elapsedSec.value = 0
        _undoSecondsLeft.value = 0
        _pawnHop.value = null
        _latestMatchReaction.value = null
        matchSaved = false

        if (stake.coins > 0) {
            viewModelScope.launch {
                repository.spendEntryStake(p, stake.coins)
            }
        }

        _gameState.value = LudoEngine.createNewMatch(
            variant = variant,
            matchType = matchType,
            humanName = p.displayName,
            undoEnabled = p.undoEnabled,
            entryStakeCoins = stake.coins
        )
        startMatchClock()
        scheduleTurnFollowUp()
    }

    fun exitMatch() {
        cancelMatchCoroutines()
        soundEngine.play(SoundCue.CLICK)
        _gameState.value = null
        _jackarooState.value = null
        _victorySummary.value = null
        _jackarooVictorySummary.value = null
        _pawnHop.value = null
        _autoPlay.value = false
    }

    fun activateMagicTool(tool: MagicToolType) {
        val st = _gameState.value ?: return
        val prof = currentProfile()
        if (prof.coins < tool.costCoins) {
            _toastMessage.value = "Requires ${tool.costCoins} Coins for ${tool.title}"
            return
        }
        val next = LudoEngine.activateMagicTool(st, tool)
        if (next == null) {
            _toastMessage.value = "Tap ${tool.title} before rolling on your turn"
            return
        }
        soundEngine.play(SoundCue.SIX_ROLLED)
        hapticEngine.diceBounce()
        _gameState.value = next
        viewModelScope.launch {
            repository.spendCoinsForMagicTool(prof, tool).onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun toggleAutoPlay() {
        val next = !_autoPlay.value
        _autoPlay.value = next
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        val st = _gameState.value
        if (next && st != null && st.isHumanTurn && st.phase != TurnPhase.ANIMATING && st.phase != TurnPhase.ROLLING) {
            scheduleTurnFollowUp()
        }
    }

    fun rollDice(fromHumanTap: Boolean = true) {
        val st = _gameState.value ?: return
        if (st.phase != TurnPhase.ROLL) return
        if (fromHumanTap && !st.isHumanTurn) return

        cancelTurnClock()
        undoClockJob?.cancel()
        _undoSecondsLeft.value = 0

        _gameState.value = st.copy(phase = TurnPhase.ROLLING, undoAvailable = false)
        _diceRollSeq.value += 1
        soundEngine.play(SoundCue.DICE_SHAKE)
        hapticEngine.diceBounce()

        viewModelScope.launch {
            delay(460)
            val current = _gameState.value ?: return@launch
            if (current.phase != TurnPhase.ROLLING) return@launch

            val rolled = current.forcedNextRoll ?: Random.nextInt(1, 7)
            soundEngine.play(SoundCue.DICE_LAND)
            hapticEngine.diceBounce()
            if (rolled == 6) {
                soundEngine.play(SoundCue.SIX_ROLLED)
            }

            val prof = currentProfile()
            val allowUndo = prof.undoEnabled && prof.gems >= 2 && !_autoPlay.value
            val updated = LudoEngine.applyDiceRoll(current, rolled, allowUndo)
            _gameState.value = updated

            if (updated.undoAvailable && updated.isHumanTurn) {
                startUndoWindow(updated)
            } else {
                handlePostRollRouting(updated)
            }
        }
    }

    fun selectQueueRoll(index: Int) {
        val st = _gameState.value ?: return
        if (st.phase != TurnPhase.PICK_PAWN || !st.isHumanTurn) return
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _gameState.value = LudoEngine.selectQueueIndex(st, index)
    }

    fun tapPawn(seat: Int, pawnIndex: Int) {
        val st = _gameState.value ?: return
        if (st.phase != TurnPhase.PICK_PAWN) return
        if (seat != st.activeSeat) return
        if (!st.isHumanTurn) return
        if (pawnIndex !in st.movablePawnIndices) return

        undoClockJob?.cancel()
        _undoSecondsLeft.value = 0
        executeMoveAnimated(st, pawnIndex)
    }

    fun useUndoDice() {
        val st = _gameState.value ?: return
        if (!st.undoAvailable || st.undoLeft <= 0) return
        val prof = currentProfile()
        if (prof.gems < 2) {
            _toastMessage.value = "Requires 2 Diamonds to undo"
            return
        }
        val restored = LudoEngine.applyUndoRoll(st) ?: return
        undoClockJob?.cancel()
        _undoSecondsLeft.value = 0
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _gameState.value = restored

        viewModelScope.launch {
            repository.spendGemsForUndo(prof).onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to sync undo cost"
            }
        }
        scheduleTurnFollowUp()
    }

    private fun startUndoWindow(stateAfterRoll: LudoState) {
        undoClockJob?.cancel()
        undoClockJob = viewModelScope.launch {
            for (sec in 3 downTo 1) {
                _undoSecondsLeft.value = sec
                delay(1000)
            }
            _undoSecondsLeft.value = 0
            val cur = _gameState.value ?: return@launch
            if (cur.undoAvailable) {
                val cleared = cur.copy(undoAvailable = false)
                _gameState.value = cleared
                handlePostRollRouting(cleared)
            }
        }
    }

    private fun handlePostRollRouting(state: LudoState) {
        if (state.phase == TurnPhase.PICK_PAWN) {
            val moves = state.movablePawnIndices
            val distinctQueue = state.pendingRolls.distinct()
            if (moves.size == 1 && distinctQueue.size <= 1 && (!state.isHumanTurn || _autoPlay.value)) {
                viewModelScope.launch {
                    delay(140)
                    _gameState.value?.let { cur ->
                        if (cur.phase == TurnPhase.PICK_PAWN && cur.movablePawnIndices.contains(moves.first())) {
                            executeMoveAnimated(cur, moves.first())
                        }
                    }
                }
                return
            }
            if (!state.isHumanTurn || _autoPlay.value) {
                triggerBotOrAutoMove()
            } else {
                startHumanPickClock()
            }
        } else if (state.phase == TurnPhase.ROLL) {
            scheduleTurnFollowUp()
        }
    }

    private fun executeMoveAnimated(state: LudoState, pawnIndex: Int) {
        val outcome = LudoEngine.executePawnMove(state, pawnIndex) ?: return
        cancelTurnClock()
        val movingSeat = state.activeSeat

        if (outcome.hopPath.size <= 1) {
            finishMoveTransition(outcome)
            return
        }

        _gameState.value = state.copy(phase = TurnPhase.ANIMATING, movablePawnIndices = emptyList(), undoAvailable = false)

        viewModelScope.launch {
            val steps = (outcome.hopPath.size - 1).coerceAtLeast(1)
            val stepMs = when {
                steps > 8 -> 55L
                steps > 4 -> 78L
                else -> 105L
            }
            val totalMs = steps * stepMs
            val startTime = System.currentTimeMillis()
            var lastStepSound = -1

            while (true) {
                val elapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(0L)
                val frac = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                _pawnHop.value = PawnHopAnim(movingSeat, pawnIndex, outcome.hopPath, frac)

                val currentStep = (frac * steps).toInt()
                if (currentStep > lastStepSound && currentStep < steps) {
                    lastStepSound = currentStep
                    soundEngine.play(SoundCue.PAWN_HOP)
                }
                if (frac >= 1f) break
                delay(16)
            }

            _pawnHop.value = null
            finishMoveTransition(outcome)
        }
    }

    private fun finishMoveTransition(outcome: MoveOutcome) {
        when (outcome.eventType) {
            MoveEventType.CAPTURED -> {
                soundEngine.play(SoundCue.CAPTURE)
                hapticEngine.heavyImpact()
                _boardShakeSeq.value += 1
                outcome.impactCoord?.let {
                    _burst.value = BoardBurst(System.nanoTime(), it, outcome.nextState.activeSeat, isCapture = true)
                }
            }
            MoveEventType.ARROW_CORNER,
            MoveEventType.ARROW_SHORTCUT,
            MoveEventType.ARROW_ARRIVAL -> {
                soundEngine.play(SoundCue.ARROW_SLIDE)
                hapticEngine.diceBounce()
                outcome.impactCoord?.let {
                    _burst.value = BoardBurst(System.nanoTime(), it, outcome.nextState.activeSeat, isCapture = false)
                }
            }
            MoveEventType.HOME_FINISHED -> {
                soundEngine.play(SoundCue.HOME_ARRIVE)
                hapticEngine.diceBounce()
                outcome.impactCoord?.let {
                    _burst.value = BoardBurst(System.nanoTime(), it, outcome.nextState.activeSeat, isCapture = false)
                }
            }
            else -> {
                soundEngine.play(SoundCue.PAWN_HOP)
            }
        }

        val next = outcome.nextState
        _gameState.value = next

        if (next.phase == TurnPhase.GAME_OVER && next.winnerSeat != null) {
            onMatchFinished(next)
        } else {
            scheduleTurnFollowUp()
        }
    }

    private fun onMatchFinished(finalState: LudoState) {
        cancelMatchCoroutines()
        val winner = finalState.winnerSeat ?: return
        val humanWon = when (finalState.matchType) {
            MatchType.BOT_1V1, MatchType.TEAM_2V2 -> winner == 3 || winner == 1
            else -> winner in finalState.humanSeats
        }
        soundEngine.play(SoundCue.VICTORY)
        hapticEngine.victoryPulse()

        if (matchSaved) return
        matchSaved = true

        val prof = currentProfile()
        val winnerName = if (finalState.matchType == MatchType.TEAM_2V2) {
            if (winner == 3 || winner == 1) "Team 1 (${prof.displayName})" else "Team 2"
        } else {
            finalState.seatNames[winner] ?: "Player"
        }
        val dur = _elapsedSec.value

        viewModelScope.launch {
            val res = repository.recordMatchResult(
                profile = prof,
                variant = finalState.variant,
                matchType = finalState.matchType,
                humanWon = humanWon,
                winnerName = winnerName,
                turns = finalState.turnCount,
                rolls = finalState.rollCount,
                humanCaptures = finalState.totalHumanCaptures,
                durationSec = dur,
                entryStakeCoins = finalState.entryStakeCoins
            )
            val (coins, xp) = res.getOrElse { (if (humanWon) 350 else 120) to 40 }
            _victorySummary.value = VictorySummary(
                winnerSeat = winner,
                winnerName = winnerName,
                humanWon = humanWon,
                turns = finalState.turnCount,
                rolls = finalState.rollCount,
                captures = finalState.totalHumanCaptures,
                durationSec = dur,
                coinsEarned = coins,
                xpEarned = xp
            )
        }
    }

    // --- Jackaroo Match Loop ---

    fun startJackarooMatch(
        mode: JackarooMode = _selectedJackarooMode.value,
        stake: EntryStake = _selectedEntryStake.value
    ) {
        val p = currentProfile()
        if (stake.requiresBaron && VipTier.fromKey(p.vipTier) != VipTier.BARON) {
            _toastMessage.value = "Baron Suite requires VIP Baron membership"
            return
        }
        if (stake.coins > 0 && p.coins < stake.coins) {
            _toastMessage.value = "Need ${stake.coins} Coins for ${stake.label}"
            return
        }

        cancelMatchCoroutines()
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _selectedJackarooMode.value = mode
        _selectedEntryStake.value = stake
        _gameState.value = null
        _victorySummary.value = null
        _jackarooVictorySummary.value = null
        _elapsedSec.value = 0
        _latestMatchReaction.value = null
        jackarooSaved = false

        if (stake.coins > 0) {
            viewModelScope.launch { repository.spendEntryStake(p, stake.coins) }
        }

        _jackarooState.value = JackarooEngine.createNewMatch(mode = mode, humanName = p.displayName)
        startMatchClock()
    }

    fun selectJackarooCard(cardIndex: Int) {
        val st = _jackarooState.value ?: return
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        _jackarooState.value = JackarooEngine.selectCard(st, cardIndex)
    }

    fun executeJackarooOption(option: JackarooActionOption) {
        val st = _jackarooState.value ?: return
        if (!st.isHumanTurn || st.isGameOver) return
        applyJackarooStep(st, option)
    }

    fun tapJackarooMarble(seat: Int, marbleIndex: Int) {
        val st = _jackarooState.value ?: return
        if (!st.isHumanTurn || st.isGameOver) return
        val controlled = JackarooEngine.controlledSeat(st, st.activeSeat)
        if (seat != controlled) return
        val matching = st.availableOptions.firstOrNull { it.marbleIndex == marbleIndex } ?: return
        applyJackarooStep(st, matching)
    }

    fun burnSelectedJackarooCard() {
        val st = _jackarooState.value ?: return
        val cardIdx = st.selectedCardIndex ?: return
        if (!st.isHumanTurn || st.isGameOver) return
        applyJackarooStep(
            st,
            JackarooActionOption(
                cardIndex = cardIdx,
                kind = JackarooMoveKind.DISCARD,
                marbleIndex = 0,
                steps = 0,
                label = "Burn Card"
            )
        )
    }

    private fun applyJackarooStep(current: JackarooState, option: JackarooActionOption) {
        val prevCaptures = current.captures
        val next = JackarooEngine.executeAction(current, option)
        if (next.captures > prevCaptures) {
            soundEngine.play(SoundCue.CAPTURE)
            hapticEngine.heavyImpact()
        } else {
            soundEngine.play(SoundCue.PAWN_HOP)
            hapticEngine.lightTap()
        }
        _jackarooState.value = next

        if (next.winnerTeam != null) {
            onJackarooFinished(next)
        } else if (!next.isHumanTurn) {
            scheduleJackarooBotTurn()
        }
    }

    private fun scheduleJackarooBotTurn() {
        jackarooBotJob?.cancel()
        jackarooBotJob = viewModelScope.launch {
            val wait = currentProfile().botSpeedMs.toLong().coerceIn(300L, 1200L)
            delay(wait)
            val st = _jackarooState.value ?: return@launch
            if (st.isHumanTurn || st.isGameOver) return@launch
            val choice = JackarooEngine.chooseBotAction(st)
            applyJackarooStep(st, choice)
        }
    }

    private fun onJackarooFinished(finalState: JackarooState) {
        cancelMatchCoroutines()
        val humanWon = finalState.winnerTeam == 1
        soundEngine.play(SoundCue.VICTORY)
        hapticEngine.victoryPulse()
        if (jackarooSaved) return
        jackarooSaved = true

        val prof = currentProfile()
        val winnerLabel = if (humanWon) "Team 1 (${prof.displayName})" else "Team 2"
        val dur = _elapsedSec.value
        val stakeCoins = _selectedEntryStake.value.coins

        viewModelScope.launch {
            val res = repository.recordJackarooResult(
                profile = prof,
                mode = finalState.mode,
                humanWon = humanWon,
                winnerName = winnerLabel,
                turns = finalState.turnCount,
                captures = finalState.captures,
                durationSec = dur,
                entryStakeCoins = stakeCoins
            )
            val (coins, xp) = res.getOrElse { (if (humanWon) 750 else 140) to 55 }
            _jackarooVictorySummary.value = JackarooVictorySummary(
                winnerName = winnerLabel,
                humanWon = humanWon,
                turns = finalState.turnCount,
                captures = finalState.captures,
                durationSec = dur,
                coinsEarned = coins,
                xpEarned = xp
            )
        }
    }

    fun sendInMatchReaction(reactionId: String) {
        soundEngine.play(SoundCue.SIX_ROLLED)
        hapticEngine.lightTap()
        val nextSeq = ++reactionCounter
        _latestMatchReaction.value = reactionId to nextSeq
        stickerClearJob?.cancel()
        stickerClearJob = viewModelScope.launch {
            delay(3000)
            if (_latestMatchReaction.value?.second == nextSeq) {
                _latestMatchReaction.value = null
            }
        }
    }

    // --- Voice Chat, DSP Effects & Global Voice Rooms ---

    fun setVoiceMicActive(active: Boolean) {
        if (active) {
            val ok = voiceEngine.startMic { chunkB64 ->
                val room = _activeRoom.value
                if (room != null) {
                    viewModelScope.launch {
                        repository.sendVoiceClip(room.id, currentProfile().displayName, chunkB64)
                    }
                }
            }
            if (!ok) {
                _toastMessage.value = "Microphone permission is required for live voice chat"
                return
            }
            soundEngine.play(SoundCue.CLICK)
        } else {
            voiceEngine.stopMic()
            soundEngine.play(SoundCue.CLICK)
        }
        _activeRoom.value?.let { room ->
            viewModelScope.launch {
                repository.updateParticipantVoiceState(room.id, !active, activeVoiceEffect.value)
            }
        }
    }

    fun selectVoiceEffect(effect: VoiceEffect) {
        voiceEngine.setEffect(effect)
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.updatePreferences(voiceEffect = effect)
            _activeRoom.value?.let { room ->
                repository.updateParticipantVoiceState(room.id, !isMicLive.value, effect)
            }
        }
        _toastMessage.value = "Voice FX: ${effect.label}"
    }

    fun onMicPermissionDenied() {
        voiceEngine.stopMic()
        _toastMessage.value = "Allow microphone access in Android Settings to use live voice chat"
    }

    fun createAndJoinVoiceRoom(title: String, topic: String, region: String, vipOnly: Boolean) {
        val prof = currentProfile()
        if (vipOnly && VipTier.fromKey(prof.vipTier) == VipTier.NONE) {
            _toastMessage.value = "Upgrade to VIP Knight or VIP Baron to host VIP Salons"
            return
        }
        soundEngine.play(SoundCue.CLICK)
        viewModelScope.launch {
            repository.createVoiceRoom(prof, title, topic, region, vipOnly)
                .onSuccess { newId ->
                    val created = VoiceRoom(
                        id = newId,
                        hostId = prof.userId,
                        hostName = prof.displayName,
                        title = title,
                        topic = topic,
                        region = region,
                        vipOnly = vipOnly,
                        participantCount = 1
                    )
                    joinVoiceRoom(created)
                }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun joinVoiceRoom(room: VoiceRoom) {
        val prof = currentProfile()
        if (room.vipOnly && VipTier.fromKey(prof.vipTier) == VipTier.NONE) {
            _toastMessage.value = "VIP Baron Suite requires VIP Knight or Baron membership"
            return
        }
        leaveVoiceRoom()
        soundEngine.play(SoundCue.HOME_ARRIVE)
        _activeRoom.value = room
        clipsPrimed = false
        playedClipIds.clear()

        viewModelScope.launch {
            repository.joinVoiceRoom(
                roomId = room.id,
                profile = prof,
                muted = !isMicLive.value,
                effect = activeVoiceEffect.value
            )
        }

        val pJob = repository.observeRoomParticipants(room.id)
            .onEach { _roomParticipants.value = it }
            .launchIn(viewModelScope)
        val mJob = repository.observeRoomMessages(room.id)
            .onEach { _roomMessages.value = it }
            .launchIn(viewModelScope)
        val cJob = repository.observeVoiceClips(room.id)
            .onEach { clips ->
                if (!clipsPrimed) {
                    clips.forEach { playedClipIds.add(it.id) }
                    clipsPrimed = true
                } else {
                    clips.reversed().forEach { clip ->
                        if (clip.id.isNotEmpty() && playedClipIds.add(clip.id) && clip.userId != uid) {
                            voiceEngine.playRemoteClip(clip.audioB64, clip.sampleRate)
                        }
                    }
                }
            }
            .launchIn(viewModelScope)
        roomObserveJobs = listOf(pJob, mJob, cJob)
    }

    fun leaveVoiceRoom() {
        val current = _activeRoom.value ?: return
        roomObserveJobs.forEach { it.cancel() }
        roomObserveJobs = emptyList()
        voiceEngine.stopMic()
        _activeRoom.value = null
        _roomParticipants.value = emptyList()
        _roomMessages.value = emptyList()
        viewModelScope.launch {
            repository.leaveVoiceRoom(current.id)
        }
    }

    fun sendRoomChat(text: String) {
        val room = _activeRoom.value ?: return
        val prof = currentProfile()
        soundEngine.play(SoundCue.CLICK)
        viewModelScope.launch {
            repository.sendRoomMessage(room.id, prof, "chat", text)
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun sendRoomSeatReaction(reactionId: String) {
        val room = _activeRoom.value ?: return
        val seq = ++reactionCounter
        soundEngine.play(SoundCue.SIX_ROLLED)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.sendSeatReaction(room.id, reactionId, seq)
        }
    }

    fun switchSalonSeat(seatIndex: Int) {
        val room = _activeRoom.value ?: return
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.switchSalonSeat(room.id, seatIndex)
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun updateRoomAnnouncement(text: String) {
        val room = _activeRoom.value ?: return
        soundEngine.play(SoundCue.CLICK)
        viewModelScope.launch {
            repository.updateRoomAnnouncement(room.id, text)
                .onSuccess { _toastMessage.value = "Announcement updated" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun toggleSalonSpeaker() {
        val next = !voiceEngine.isSpeakerMuted.value
        voiceEngine.setSpeakerMuted(next)
        soundEngine.play(SoundCue.CLICK)
        _toastMessage.value = if (next) "Salon speaker muted" else "Salon speaker active"
    }

    fun sendRoomGift(gift: VirtualGiftDef, recipientName: String) {
        val room = _activeRoom.value ?: return
        val prof = currentProfile()
        soundEngine.play(SoundCue.HOME_ARRIVE)
        hapticEngine.diceBounce()
        viewModelScope.launch {
            repository.sendVirtualGift(room.id, prof, gift, recipientName)
                .onSuccess { _toastMessage.value = "Sent ${gift.name}!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- VIP & Achievements ---

    fun setVipTier(tier: VipTier) {
        soundEngine.play(SoundCue.HOME_ARRIVE)
        hapticEngine.victoryPulse()
        viewModelScope.launch {
            repository.setVipTier(tier)
                .onSuccess {
                    _toastMessage.value = if (tier == VipTier.NONE) "VIP pass paused" else "${tier.title} activated!"
                }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun claimVipDailyBonus() {
        val prof = currentProfile()
        soundEngine.play(SoundCue.VICTORY)
        hapticEngine.victoryPulse()
        viewModelScope.launch {
            repository.claimVipDailyBonus(prof)
                .onSuccess { _toastMessage.value = it }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun claimAchievement(achId: String) {
        val prof = currentProfile()
        soundEngine.play(SoundCue.VICTORY)
        hapticEngine.victoryPulse()
        viewModelScope.launch {
            repository.claimAchievement(prof, achId)
                .onSuccess { _toastMessage.value = it }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Turn / Clock Helpers ---

    private fun scheduleTurnFollowUp() {
        val st = _gameState.value ?: return
        if (st.phase == TurnPhase.GAME_OVER || st.phase == TurnPhase.ANIMATING || st.phase == TurnPhase.ROLLING) return

        if (!st.isHumanTurn || _autoPlay.value) {
            if (st.phase == TurnPhase.ROLL) {
                botJob?.cancel()
                botJob = viewModelScope.launch {
                    val waitMs = if (_autoPlay.value) 260L else currentProfile().botSpeedMs.toLong().coerceIn(220L, 1200L)
                    delay(waitMs)
                    rollDice(fromHumanTap = false)
                }
            } else if (st.phase == TurnPhase.PICK_PAWN) {
                triggerBotOrAutoMove()
            }
        } else {
            startHumanPickClock()
        }
    }

    private fun triggerBotOrAutoMove() {
        botJob?.cancel()
        botJob = viewModelScope.launch {
            val waitMs = if (_autoPlay.value) 240L else currentProfile().botSpeedMs.toLong().coerceIn(220L, 1200L)
            delay(waitMs)
            val cur = _gameState.value ?: return@launch
            if (cur.phase != TurnPhase.PICK_PAWN) return@launch

            val smart = currentProfile().smartBot || _autoPlay.value
            val choice = if (smart) {
                LudoEngine.chooseSmartMove(cur)
            } else {
                val p = cur.movablePawnIndices.randomOrNull()
                if (p != null) cur.selectedRollIndex to p else null
            }

            if (choice != null) {
                val updated = LudoEngine.selectQueueIndex(cur, choice.first)
                _gameState.value = updated
                executeMoveAnimated(updated, choice.second)
            }
        }
    }

    private fun startHumanPickClock() {
        turnClockJob?.cancel()
        turnClockJob = viewModelScope.launch {
            val totalMs = 15_000L
            val stepMs = 100L
            var remaining = totalMs
            while (remaining > 0) {
                _turnProgress.value = remaining.toFloat() / totalMs.toFloat()
                delay(stepMs)
                remaining -= stepMs
            }
            _turnProgress.value = 0f
            val cur = _gameState.value ?: return@launch
            if (cur.isHumanTurn) {
                if (cur.phase == TurnPhase.ROLL) {
                    rollDice(fromHumanTap = false)
                } else if (cur.phase == TurnPhase.PICK_PAWN) {
                    val choice = LudoEngine.chooseSmartMove(cur)
                    if (choice != null) {
                        val updated = LudoEngine.selectQueueIndex(cur, choice.first)
                        _gameState.value = updated
                        executeMoveAnimated(updated, choice.second)
                    }
                }
            }
        }
    }

    private fun startMatchClock() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val ludoActive = _gameState.value != null && _gameState.value?.phase != TurnPhase.GAME_OVER
                val jackarooActive = _jackarooState.value != null && _jackarooState.value?.isGameOver == false
                if (ludoActive || jackarooActive) {
                    _elapsedSec.value += 1
                }
            }
        }
    }

    private fun cancelTurnClock() {
        turnClockJob?.cancel()
        _turnProgress.value = 1f
    }

    private fun cancelMatchCoroutines() {
        botJob?.cancel()
        jackarooBotJob?.cancel()
        timerJob?.cancel()
        turnClockJob?.cancel()
        undoClockJob?.cancel()
        _turnProgress.value = 1f
    }

    // --- Profile, Cosmetics & Progression Mutations ---

    fun cycleTableSurface() {
        val current = TableSurface.fromKey(currentProfile().tableSurface)
        val next = current.next()
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.updatePreferences(tableSurface = next).onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun setTableSurface(surface: TableSurface) {
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.updatePreferences(tableSurface = surface).onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun toggleSound() {
        val next = !currentProfile().soundEnabled
        soundEngine.setSfxEnabled(next)
        if (next) soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.updatePreferences(soundEnabled = next)
        }
    }

    fun toggleMusic() {
        val next = !currentProfile().musicEnabled
        soundEngine.setMusicEnabled(next)
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.updatePreferences(musicEnabled = next)
        }
    }

    fun toggleHaptics() {
        val next = !currentProfile().hapticsEnabled
        hapticEngine.setEnabled(next)
        if (next) hapticEngine.lightTap()
        soundEngine.play(SoundCue.CLICK)
        viewModelScope.launch {
            repository.updatePreferences(hapticsEnabled = next)
        }
    }

    fun updateMatchSettings(botSpeedMs: Int, smartBot: Boolean, undoEnabled: Boolean) {
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.updatePreferences(
                botSpeedMs = botSpeedMs,
                smartBot = smartBot,
                undoEnabled = undoEnabled
            ).onFailure {
                _toastMessage.value = it.localizedMessage
            }
        }
    }

    fun updateIdentity(displayName: String, avatarId: Int) {
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.updateProfileIdentity(displayName, avatarId)
                .onSuccess { _toastMessage.value = "Profile updated" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun claimDailyReward() {
        val p = currentProfile()
        soundEngine.play(SoundCue.HOME_ARRIVE)
        hapticEngine.diceBounce()
        viewModelScope.launch {
            repository.claimDailyReward(p)
                .onSuccess { _toastMessage.value = it }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun claimDailyTask(taskId: String) {
        val p = currentProfile()
        soundEngine.play(SoundCue.SIX_ROLLED)
        hapticEngine.diceBounce()
        viewModelScope.launch {
            repository.claimDailyTask(p, taskId)
                .onSuccess { coins -> _toastMessage.value = "+$coins Coins claimed!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun claimCompleteAllTasksBonus() {
        val p = currentProfile()
        soundEngine.play(SoundCue.VICTORY)
        hapticEngine.victoryPulse()
        viewModelScope.launch {
            repository.claimCompleteAllTasksBonus(p)
                .onSuccess { coins -> _toastMessage.value = "Grand Chest: +$coins Coins!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun exchangeCoinsForGems() {
        val p = currentProfile()
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.exchangeCoinsForGems(p)
                .onSuccess { _toastMessage.value = "Exchanged 1,000 Coins for 10 Diamonds" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun buyOrEquipCosmetic(category: String, id: String, priceGems: Int) {
        val p = currentProfile()
        soundEngine.play(SoundCue.CLICK)
        hapticEngine.lightTap()
        viewModelScope.launch {
            repository.purchaseOrEquipCosmetic(p, category, id, priceGems)
                .onSuccess { msg ->
                    soundEngine.play(SoundCue.HOME_ARRIVE)
                    _toastMessage.value = msg
                }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    override fun onCleared() {
        cancelMatchCoroutines()
        leaveVoiceRoom()
        voiceEngine.stopMic()
        super.onCleared()
    }

    class Factory(
        private val uid: String,
        private val defaultDisplayName: String?,
        private val repository: PlayerRepository,
        private val soundEngine: SoundEngine,
        private val hapticEngine: HapticEngine,
        private val voiceEngine: VoiceChatEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LudoViewModel(uid, defaultDisplayName, repository, soundEngine, hapticEngine, voiceEngine) as T
        }
    }
}
