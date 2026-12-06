package com.example.engine

import kotlin.random.Random

data class GridCoord(val x: Float, val y: Float)

data class RollUndoSnapshot(
    val activeSeat: Int,
    val positions: List<List<Int>>,
    val bankedRolls: List<Int>,
    val pendingQueue: List<Int>,
    val consecutiveSixes: Int,
    val capturedFlag: List<Boolean>
)

enum class TurnPhase {
    ROLL,
    ROLLING,
    PICK_ROLL,
    PICK_PAWN,
    ANIMATING,
    GAME_OVER
}

enum class MoveEventType {
    NORMAL,
    DEPLOYED,
    CAPTURED,
    ARROW_CORNER,
    ARROW_SHORTCUT,
    ARROW_ARRIVAL,
    HOME_FINISHED,
    HOME_LOCKED
}

data class MoveOutcome(
    val nextState: LudoState,
    val hopPath: List<GridCoord>,
    val eventType: MoveEventType,
    val grantExtraRoll: Boolean,
    val capturedCount: Int,
    val impactCoord: GridCoord?
)

data class LudoState(
    val variant: GameVariant = GameVariant.CLASSIC,
    val matchType: MatchType = MatchType.BOT_1V1,
    val entryStakeCoins: Int = 0,
    val activeSeats: List<Int> = listOf(3, 1),
    val humanSeats: Set<Int> = setOf(3),
    val seatNames: Map<Int, String> = mapOf(3 to "You", 1 to "Vikram Rathore"),
    val positions: List<List<Int>> = List(4) { listOf(-1, -1, -1, -1) },
    val capturedUnlock: List<Boolean> = listOf(false, false, false, false),
    val killsBySeat: List<Int> = listOf(0, 0, 0, 0),
    val activeSeat: Int = 3,
    val phase: TurnPhase = TurnPhase.ROLL,
    val lastDie: Int = 6,
    val bankedSixes: List<Int> = emptyList(),
    val pendingRolls: List<Int> = emptyList(),
    val selectedRollIndex: Int = 0,
    val consecutiveSixes: Int = 0,
    val pendingExtraFromMove: Boolean = false,
    val movablePawnIndices: List<Int> = emptyList(),
    val undoLeft: Int = 3,
    val undoAvailable: Boolean = false,
    val undoSnapshot: RollUndoSnapshot? = null,
    val luckySixLeft: Int = 1,
    val shieldLeft: Int = 1,
    val forcedNextRoll: Int? = null,
    val shieldedSeats: Set<Int> = emptySet(),
    val winnerSeat: Int? = null,
    val turnCount: Int = 0,
    val rollCount: Int = 0,
    val totalHumanCaptures: Int = 0,
    val totalUndosUsed: Int = 0,
    val statusMessage: String = ""
) {
    val isHumanTurn: Boolean get() = activeSeat in humanSeats
}

object LudoGeometry {
    val PATH: List<GridCoord> = buildList {
        for (x in 1..5) add(GridCoord(x.toFloat(), 6f))
        for (y in 5 downTo 0) add(GridCoord(6f, y.toFloat()))
        add(GridCoord(7f, 0f))
        add(GridCoord(8f, 0f))
        for (y in 1..5) add(GridCoord(8f, y.toFloat()))
        for (x in 9..14) add(GridCoord(x.toFloat(), 6f))
        add(GridCoord(14f, 7f))
        add(GridCoord(14f, 8f))
        for (x in 13 downTo 9) add(GridCoord(x.toFloat(), 8f))
        for (y in 9..14) add(GridCoord(8f, y.toFloat()))
        add(GridCoord(7f, 14f))
        add(GridCoord(6f, 14f))
        for (y in 13 downTo 9) add(GridCoord(6f, y.toFloat()))
        for (x in 5 downTo 0) add(GridCoord(x.toFloat(), 8f))
        add(GridCoord(0f, 7f))
        add(GridCoord(0f, 6f))
    }

    val START_INDEX = intArrayOf(0, 13, 26, 39)
    val SAFE_TRACK_INDICES = setOf(0, 13, 26, 39, 8, 21, 34, 47)

    val BASE_CORNERS = listOf(
        GridCoord(0f, 0f),
        GridCoord(9f, 0f),
        GridCoord(9f, 9f),
        GridCoord(0f, 9f)
    )

    val NEST_OFFSETS = listOf(
        GridCoord(1.5f, 1.5f),
        GridCoord(3.5f, 1.5f),
        GridCoord(1.5f, 3.5f),
        GridCoord(3.5f, 3.5f)
    )

    val HOME_LANES: List<List<GridCoord>> = listOf(
        (1..5).map { GridCoord(it.toFloat(), 7f) },
        (1..5).map { GridCoord(7f, it.toFloat()) },
        (13 downTo 9).map { GridCoord(it.toFloat(), 7f) },
        (13 downTo 9).map { GridCoord(7f, it.toFloat()) }
    )

    val CENTER_FINISH_SPOTS = listOf(
        GridCoord(6.28f, 7.0f),
        GridCoord(7.0f, 6.28f),
        GridCoord(7.72f, 7.0f),
        GridCoord(7.0f, 7.72f)
    )

    val ARROW_CORNERS = setOf(4, 17, 30, 43)
    val ARROW_SHORTCUTS = setOf(9, 22, 35)
    const val ARROW_ARRIVAL = 48
    val ARROW_TEMP_SAFE = setOf(4, 17, 30, 43, 9, 22, 35, 48)

    fun absoluteTrackIndex(seat: Int, progress: Int): Int {
        return (START_INDEX[seat] + progress) % 52
    }

    fun coordFor(seat: Int, tokenIdx: Int, progress: Int): GridCoord {
        return when {
            progress < 0 -> {
                val base = BASE_CORNERS[seat]
                val offset = NEST_OFFSETS[tokenIdx.coerceIn(0, 3)]
                GridCoord(base.x + offset.x, base.y + offset.y)
            }
            progress <= 50 -> PATH[absoluteTrackIndex(seat, progress)]
            progress in 51..55 -> HOME_LANES[seat][progress - 51]
            else -> CENTER_FINISH_SPOTS[seat]
        }
    }
}

object LudoEngine {

    fun isTeammate(seatA: Int, seatB: Int): Boolean = (seatA + 2) % 4 == seatB

    fun createNewMatch(
        variant: GameVariant,
        matchType: MatchType,
        humanName: String,
        undoEnabled: Boolean,
        entryStakeCoins: Int = 0,
        seed: Long? = null
    ): LudoState {
        val activeSeats = when (matchType) {
            MatchType.BOT_1V1, MatchType.LOCAL_2P -> listOf(3, 1)
            MatchType.LOCAL_4P, MatchType.TEAM_2V2 -> listOf(3, 0, 1, 2)
        }
        val humanSeats = when (matchType) {
            MatchType.BOT_1V1, MatchType.TEAM_2V2 -> setOf(3)
            MatchType.LOCAL_2P -> setOf(3, 1)
            MatchType.LOCAL_4P -> setOf(0, 1, 2, 3)
        }
        val rng = seed?.let { Random(it) } ?: Random.Default
        val botPersona = ProgressionCatalog.botPersonas[rng.nextInt(ProgressionCatalog.botPersonas.size)].first

        val names = when (matchType) {
            MatchType.BOT_1V1 -> mapOf(3 to humanName.ifBlank { "You" }, 1 to botPersona)
            MatchType.LOCAL_2P -> mapOf(3 to humanName.ifBlank { "Player 1" }, 1 to "Player 2")
            MatchType.LOCAL_4P -> mapOf(
                3 to humanName.ifBlank { "Player 1" },
                0 to "Player 2",
                1 to "Player 3",
                2 to "Player 4"
            )
            MatchType.TEAM_2V2 -> mapOf(
                3 to "${humanName.ifBlank { "You" }} (T1)",
                1 to "Partner (T1)",
                0 to "Tariq (T2)",
                2 to "Elena (T2)"
            )
        }

        val initialPositions = List(4) { seat ->
            if (seat in activeSeats) {
                if (variant == GameVariant.QUICK) listOf(0, -1, -1, -1)
                else listOf(-1, -1, -1, -1)
            } else {
                listOf(-1, -1, -1, -1)
            }
        }

        return LudoState(
            variant = variant,
            matchType = matchType,
            entryStakeCoins = entryStakeCoins,
            activeSeats = activeSeats,
            humanSeats = humanSeats,
            seatNames = names,
            positions = initialPositions,
            activeSeat = activeSeats.first(),
            phase = TurnPhase.ROLL,
            undoLeft = if (undoEnabled) 3 else 0,
            statusMessage = "Tap the die to cast"
        )
    }

    fun activateMagicTool(state: LudoState, tool: MagicToolType): LudoState? {
        if (!state.isHumanTurn || state.phase != TurnPhase.ROLL) return null
        return when (tool) {
            MagicToolType.LUCKY_SIX -> {
                if (state.luckySixLeft <= 0 || state.forcedNextRoll == 6) return null
                state.copy(
                    luckySixLeft = state.luckySixLeft - 1,
                    forcedNextRoll = 6,
                    statusMessage = "Lucky Six armed — tap die to cast 6!"
                )
            }
            MagicToolType.SANCTUARY_SHIELD -> {
                if (state.shieldLeft <= 0 || state.activeSeat in state.shieldedSeats) return null
                state.copy(
                    shieldLeft = state.shieldLeft - 1,
                    shieldedSeats = state.shieldedSeats + state.activeSeat,
                    statusMessage = "Sanctuary Shield active for 1 round!"
                )
            }
        }
    }

    fun legalMovesForRoll(state: LudoState, seat: Int, rollValue: Int): List<Int> {
        val seatPos = state.positions[seat]
        val homeUnlocked = !(state.variant == GameVariant.QUICK || state.variant == GameVariant.MASTER) ||
            state.capturedUnlock[seat] ||
            (state.matchType == MatchType.TEAM_2V2 && state.capturedUnlock[(seat + 2) % 4])

        return seatPos.indices.filter { idx ->
            val q = seatPos[idx]
            when {
                q == 56 -> false
                q < 0 -> rollValue == 6
                else -> {
                    val target = q + rollValue
                    if (target > 56) false
                    else if (!homeUnlocked && target > 50) false
                    else true
                }
            }
        }
    }

    fun capturableOpponentsAt(
        state: LudoState,
        movingSeat: Int,
        newProgress: Int
    ): List<Pair<Int, Int>> {
        if (newProgress < 0 || newProgress > 50) return emptyList()
        val absTrack = LudoGeometry.absoluteTrackIndex(movingSeat, newProgress)
        if (absTrack in LudoGeometry.SAFE_TRACK_INDICES) return emptyList()

        val hits = mutableListOf<Pair<Int, Int>>()
        for (otherSeat in state.activeSeats) {
            if (otherSeat == movingSeat) continue
            if (state.matchType == MatchType.TEAM_2V2 && isTeammate(movingSeat, otherSeat)) continue
            if (otherSeat in state.shieldedSeats) continue
            state.positions[otherSeat].forEachIndexed { tokenIdx, otherProg ->
                if (otherProg in 0..50 &&
                    LudoGeometry.absoluteTrackIndex(otherSeat, otherProg) == absTrack
                ) {
                    hits.add(otherSeat to tokenIdx)
                }
            }
        }

        if (state.variant == GameVariant.ARROW &&
            newProgress in LudoGeometry.ARROW_TEMP_SAFE &&
            hits.size >= 2
        ) {
            return emptyList()
        }
        return hits
    }

    fun applyDiceRoll(state: LudoState, rolledValue: Int, allowUndo: Boolean): LudoState {
        val seat = state.activeSeat
        val effectiveRoll = state.forcedNextRoll ?: rolledValue
        // Expire active shield on this seat when they roll again (lasted 1 full round)
        val remainingShields = state.shieldedSeats - seat

        val snapshot = if (allowUndo && state.isHumanTurn && state.undoLeft > 0) {
            RollUndoSnapshot(
                activeSeat = seat,
                positions = state.positions.map { it.toList() },
                bankedRolls = state.bankedSixes.toList(),
                pendingQueue = state.pendingRolls.toList(),
                consecutiveSixes = state.consecutiveSixes,
                capturedFlag = state.capturedUnlock.toList()
            )
        } else null

        val newSixCount = if (effectiveRoll == 6) state.consecutiveSixes + 1 else 0

        if (effectiveRoll == 6) {
            val newBank = state.bankedSixes + 6
            if (newBank.size >= 3) {
                val nextTurnState = advanceTurn(
                    state.copy(
                        lastDie = 6,
                        bankedSixes = emptyList(),
                        pendingRolls = emptyList(),
                        consecutiveSixes = 0,
                        forcedNextRoll = null,
                        shieldedSeats = remainingShields,
                        rollCount = state.rollCount + 1,
                        undoSnapshot = snapshot,
                        undoAvailable = snapshot != null
                    ),
                    keepTurn = false
                )
                return nextTurnState.copy(statusMessage = "Three 6s in a row — turn forfeited")
            }
            return state.copy(
                lastDie = 6,
                bankedSixes = newBank,
                consecutiveSixes = newSixCount,
                forcedNextRoll = null,
                shieldedSeats = remainingShields,
                phase = TurnPhase.ROLL,
                rollCount = state.rollCount + 1,
                undoSnapshot = snapshot,
                undoAvailable = snapshot != null,
                statusMessage = "Rolled 6! Cast again"
            )
        }

        val queue = state.bankedSixes + effectiveRoll
        val anyLegal = queue.any { v -> legalMovesForRoll(state, seat, v).isNotEmpty() }
        if (!anyLegal) {
            return advanceTurn(
                state.copy(
                    lastDie = effectiveRoll,
                    bankedSixes = emptyList(),
                    pendingRolls = emptyList(),
                    consecutiveSixes = 0,
                    forcedNextRoll = null,
                    shieldedSeats = remainingShields,
                    rollCount = state.rollCount + 1,
                    undoSnapshot = snapshot,
                    undoAvailable = snapshot != null
                ),
                keepTurn = false
            ).copy(statusMessage = "No legal moves available")
        }

        val validIdx = queue.indexOfFirst { legalMovesForRoll(state, seat, it).isNotEmpty() }.coerceAtLeast(0)
        val chosenVal = queue[validIdx]
        val moves = legalMovesForRoll(state, seat, chosenVal)

        return state.copy(
            lastDie = effectiveRoll,
            bankedSixes = emptyList(),
            pendingRolls = queue,
            selectedRollIndex = validIdx,
            consecutiveSixes = 0,
            forcedNextRoll = null,
            shieldedSeats = remainingShields,
            movablePawnIndices = moves,
            phase = TurnPhase.PICK_PAWN,
            rollCount = state.rollCount + 1,
            undoSnapshot = snapshot,
            undoAvailable = snapshot != null,
            statusMessage = if (queue.distinct().size > 1 && state.isHumanTurn) {
                "Select pawn for $chosenVal (or tap another roll)"
            } else {
                "Select a highlighted pawn"
            }
        )
    }

    fun selectQueueIndex(state: LudoState, index: Int): LudoState {
        if (index !in state.pendingRolls.indices) return state
        val value = state.pendingRolls[index]
        val moves = legalMovesForRoll(state, state.activeSeat, value)
        if (moves.isEmpty()) return state
        return state.copy(
            selectedRollIndex = index,
            movablePawnIndices = moves,
            statusMessage = "Spending $value — choose a pawn"
        )
    }

    fun executePawnMove(state: LudoState, pawnIndex: Int): MoveOutcome? {
        val seat = state.activeSeat
        if (pawnIndex !in state.movablePawnIndices) return null
        val queue = state.pendingRolls.ifEmpty { listOf(state.lastDie) }
        val rollIdx = state.selectedRollIndex.coerceIn(queue.indices)
        val rollVal = queue[rollIdx]

        val mutablePos = state.positions.map { it.toMutableList() }
        val mutableUnlock = state.capturedUnlock.toMutableList()
        val mutableKills = state.killsBySeat.toMutableList()

        val oldProg = mutablePos[seat][pawnIndex]
        val hopPath = mutableListOf<GridCoord>()
        val targetProg: Int

        if (oldProg < 0) {
            targetProg = 0
            hopPath.add(LudoGeometry.coordFor(seat, pawnIndex, -1))
            hopPath.add(LudoGeometry.coordFor(seat, pawnIndex, 0))
        } else {
            targetProg = oldProg + rollVal
            for (step in oldProg..targetProg) {
                hopPath.add(LudoGeometry.coordFor(seat, pawnIndex, step))
            }
        }
        mutablePos[seat][pawnIndex] = targetProg

        var eventType = if (oldProg < 0) MoveEventType.DEPLOYED else MoveEventType.NORMAL
        var extraRoll = false
        var capturedCount = 0
        var impactCoord: GridCoord? = LudoGeometry.coordFor(seat, pawnIndex, targetProg)

        val preArrowHits = capturableOpponentsAt(
            state.copy(positions = mutablePos),
            seat,
            targetProg
        )
        if (preArrowHits.isNotEmpty()) {
            for ((oppSeat, oppToken) in preArrowHits) {
                mutablePos[oppSeat][oppToken] = -1
            }
            capturedCount += preArrowHits.size
            mutableKills[seat] += preArrowHits.size
            mutableUnlock[seat] = true
            extraRoll = true
            eventType = MoveEventType.CAPTURED
        }

        var finalProg = targetProg
        if (state.variant == GameVariant.ARROW) {
            val arrowDest = when (targetProg) {
                LudoGeometry.ARROW_ARRIVAL -> 51
                in LudoGeometry.ARROW_SHORTCUTS -> targetProg + 4
                in LudoGeometry.ARROW_CORNERS -> targetProg + 1
                else -> -1
            }
            if (arrowDest > 0) {
                for (s in (targetProg + 1)..arrowDest) {
                    hopPath.add(LudoGeometry.coordFor(seat, pawnIndex, s))
                }
                mutablePos[seat][pawnIndex] = arrowDest
                finalProg = arrowDest
                impactCoord = LudoGeometry.coordFor(seat, pawnIndex, arrowDest)

                val postArrowHits = capturableOpponentsAt(
                    state.copy(positions = mutablePos),
                    seat,
                    arrowDest
                )
                if (postArrowHits.isNotEmpty()) {
                    for ((oppSeat, oppToken) in postArrowHits) {
                        mutablePos[oppSeat][oppToken] = -1
                    }
                    capturedCount += postArrowHits.size
                    mutableKills[seat] += postArrowHits.size
                    mutableUnlock[seat] = true
                }
                extraRoll = true
                eventType = when (targetProg) {
                    LudoGeometry.ARROW_ARRIVAL -> MoveEventType.ARROW_ARRIVAL
                    in LudoGeometry.ARROW_SHORTCUTS -> MoveEventType.ARROW_SHORTCUT
                    else -> MoveEventType.ARROW_CORNER
                }
            }
        }

        if (finalProg == 56) {
            extraRoll = true
            eventType = MoveEventType.HOME_FINISHED
        }

        val seatFinished = if (state.variant == GameVariant.QUICK) {
            mutablePos[seat].any { it == 56 }
        } else {
            mutablePos[seat].all { it == 56 }
        }

        val hasWon = if (state.matchType == MatchType.TEAM_2V2) {
            val partner = (seat + 2) % 4
            val partnerFinished = if (state.variant == GameVariant.QUICK) {
                mutablePos[partner].any { it == 56 }
            } else {
                mutablePos[partner].all { it == 56 }
            }
            seatFinished && partnerFinished
        } else {
            seatFinished
        }

        val updatedHumanCaptures = state.totalHumanCaptures + if (seat in state.humanSeats) capturedCount else 0

        if (hasWon) {
            val winLabel = if (state.matchType == MatchType.TEAM_2V2) {
                if (seat == 3 || seat == 1) "Team 1 (${state.seatNames[3]})" else "Team 2"
            } else {
                state.seatNames[seat] ?: "Player"
            }
            val winState = state.copy(
                positions = mutablePos,
                capturedUnlock = mutableUnlock,
                killsBySeat = mutableKills,
                pendingRolls = emptyList(),
                movablePawnIndices = emptyList(),
                winnerSeat = seat,
                phase = TurnPhase.GAME_OVER,
                undoAvailable = false,
                totalHumanCaptures = updatedHumanCaptures,
                statusMessage = "$winLabel wins the match!"
            )
            return MoveOutcome(winState, hopPath, MoveEventType.HOME_FINISHED, false, capturedCount, impactCoord)
        }

        val remainingQueue = queue.toMutableList().apply { removeAt(rollIdx) }
        val combinedExtra = state.pendingExtraFromMove || extraRoll

        val baseUpdated = state.copy(
            positions = mutablePos,
            capturedUnlock = mutableUnlock,
            killsBySeat = mutableKills,
            pendingRolls = remainingQueue,
            selectedRollIndex = 0,
            movablePawnIndices = emptyList(),
            pendingExtraFromMove = combinedExtra,
            undoAvailable = false,
            totalHumanCaptures = updatedHumanCaptures
        )

        val nextState = if (remainingQueue.isNotEmpty()) {
            val nextIdx = remainingQueue.indexOfFirst { legalMovesForRoll(baseUpdated, seat, it).isNotEmpty() }
            if (nextIdx >= 0) {
                val nextVal = remainingQueue[nextIdx]
                baseUpdated.copy(
                    selectedRollIndex = nextIdx,
                    movablePawnIndices = legalMovesForRoll(baseUpdated, seat, nextVal),
                    phase = TurnPhase.PICK_PAWN,
                    statusMessage = "Spend remaining $nextVal"
                )
            } else {
                advanceTurn(baseUpdated.copy(pendingRolls = emptyList()), keepTurn = combinedExtra)
            }
        } else {
            advanceTurn(baseUpdated, keepTurn = combinedExtra)
        }

        return MoveOutcome(nextState, hopPath, eventType, extraRoll, capturedCount, impactCoord)
    }

    fun advanceTurn(state: LudoState, keepTurn: Boolean): LudoState {
        val nextSeat = if (keepTurn) {
            state.activeSeat
        } else {
            val idx = state.activeSeats.indexOf(state.activeSeat)
            var candidate = state.activeSeats[(idx + 1) % state.activeSeats.size]
            // In Team 2v2, skip a seat if all its pawns already finished
            for (step in 1..state.activeSeats.size) {
                val cand = state.activeSeats[(idx + step) % state.activeSeats.size]
                val done = if (state.variant == GameVariant.QUICK) {
                    state.positions[cand].any { it == 56 }
                } else {
                    state.positions[cand].all { it == 56 }
                }
                if (!done) {
                    candidate = cand
                    break
                }
            }
            candidate
        }
        val nextLabel = state.seatNames[nextSeat] ?: "Player"
        return state.copy(
            activeSeat = nextSeat,
            phase = TurnPhase.ROLL,
            bankedSixes = if (keepTurn) state.bankedSixes else emptyList(),
            pendingRolls = emptyList(),
            selectedRollIndex = 0,
            consecutiveSixes = if (keepTurn) state.consecutiveSixes else 0,
            pendingExtraFromMove = false,
            movablePawnIndices = emptyList(),
            turnCount = if (keepTurn) state.turnCount else state.turnCount + 1,
            statusMessage = if (keepTurn) "Bonus cast for $nextLabel" else "$nextLabel's turn"
        )
    }

    fun applyUndoRoll(state: LudoState): LudoState? {
        val snap = state.undoSnapshot ?: return null
        if (!state.undoAvailable || state.undoLeft <= 0) return null
        return state.copy(
            activeSeat = snap.activeSeat,
            positions = snap.positions.map { it.toList() },
            bankedSixes = snap.bankedRolls.toList(),
            pendingRolls = snap.pendingQueue.toList(),
            consecutiveSixes = snap.consecutiveSixes,
            capturedUnlock = snap.capturedFlag.toList(),
            phase = TurnPhase.ROLL,
            movablePawnIndices = emptyList(),
            undoLeft = state.undoLeft - 1,
            undoAvailable = false,
            undoSnapshot = null,
            totalUndosUsed = state.totalUndosUsed + 1,
            statusMessage = "Roll undone — cast again"
        )
    }

    fun chooseSmartMove(state: LudoState): Pair<Int, Int>? {
        val seat = state.activeSeat
        val queue = state.pendingRolls.ifEmpty { listOf(state.lastDie) }
        var bestRollIdx = 0
        var bestPawnIdx = -1
        var bestScore = Int.MIN_VALUE

        queue.forEachIndexed { rIdx, rVal ->
            val moves = legalMovesForRoll(state, seat, rVal)
            for (pawnIdx in moves) {
                val q = state.positions[seat][pawnIdx]
                var score = q
                val target = if (q < 0) 0 else q + rVal
                val tempPos = state.positions.map { it.toMutableList() }.also { it[seat][pawnIdx] = target }
                val hits = capturableOpponentsAt(state.copy(positions = tempPos), seat, target)
                if (hits.isNotEmpty()) score += 115
                if (q >= 0 && target == 56) score += 90
                if (q < 0) score += 55
                if (q >= 0 && target > 50) score += 25
                if (target in 0..50 && LudoGeometry.absoluteTrackIndex(seat, target) in LudoGeometry.SAFE_TRACK_INDICES) {
                    score += 18
                }
                if (state.variant == GameVariant.ARROW) {
                    when (target) {
                        LudoGeometry.ARROW_ARRIVAL -> score += 68
                        in LudoGeometry.ARROW_SHORTCUTS -> score += 48
                        in LudoGeometry.ARROW_CORNERS -> score += 34
                    }
                }
                if (score > bestScore) {
                    bestScore = score
                    bestRollIdx = rIdx
                    bestPawnIdx = pawnIdx
                }
            }
        }
        return if (bestPawnIdx >= 0) bestRollIdx to bestPawnIdx else null
    }
}
