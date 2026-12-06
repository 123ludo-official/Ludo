package com.example.engine

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class JackarooMode(val key: String, val label: String, val desc: String) {
    BASIC("jackaroo_basic", "Basic Mode", "Classic 4-marble team race with backwards-4, enter on A/K, and clean captures."),
    COMPLEX("jackaroo_complex", "Complex Mode", "Adds Jack swap, Ace 1/11 choice, King sweep captures, and Jokers."),
    QUICK("jackaroo_quick", "Quick Mode", "One marble starts active on track. First team to land 2 marbles home wins!")
}

enum class CardRank(val label: String, val steps: Int) {
    ACE("A", 1),
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", -4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("10", 10),
    JACK("J", 11),
    QUEEN("Q", 12),
    KING("K", 13),
    JOKER("★", 13)
}

enum class CardSuit(val symbol: String, val isRed: Boolean) {
    SPADES("♠", false),
    HEARTS("♥", true),
    DIAMONDS("♦", true),
    CLUBS("♣", false),
    WILD("✦", true)
}

data class PlayingCard(
    val id: String,
    val rank: CardRank,
    val suit: CardSuit
) {
    val shortTitle: String get() = if (rank == CardRank.JOKER) "JKR" else "${rank.label}${suit.symbol}"
}

enum class JackarooMoveKind {
    ENTER,
    MOVE,
    BACK_4,
    SWAP,
    DISCARD
}

data class JackarooActionOption(
    val cardIndex: Int,
    val kind: JackarooMoveKind,
    val marbleIndex: Int,
    val steps: Int,
    val swapTargetSeat: Int = -1,
    val swapTargetMarble: Int = -1,
    val label: String
)

data class JackarooState(
    val mode: JackarooMode = JackarooMode.BASIC,
    val seatNames: Map<Int, String> = mapOf(
        3 to "You (T1)",
        1 to "Partner (T1)",
        0 to "Tariq (T2)",
        2 to "Elena (T2)"
    ),
    // progress: -1 = nest, 0..67 = main circular track, 68..71 = 4 safe home holes
    val positions: List<List<Int>> = List(4) { listOf(-1, -1, -1, -1) },
    val hands: List<List<PlayingCard>> = List(4) { emptyList() },
    val deck: List<PlayingCard> = emptyList(),
    val discardPile: List<PlayingCard> = emptyList(),
    val activeSeat: Int = 3,
    val selectedCardIndex: Int? = null,
    val availableOptions: List<JackarooActionOption> = emptyList(),
    val winnerTeam: Int? = null, // 1 = Team South/North (seats 3 & 1), 2 = Team West/East (seats 0 & 2)
    val turnCount: Int = 0,
    val captures: Int = 0,
    val lastStickerSeat: Int? = null,
    val lastStickerText: String? = null,
    val statusMessage: String = "Select a card from your hand"
) {
    val isHumanTurn: Boolean get() = activeSeat == 3
    val isGameOver: Boolean get() = winnerTeam != null
}

object JackarooGeometry {
    const val TRACK_LEN = 68
    val ENTRY_HOLES = intArrayOf(0, 17, 34, 51)

    fun absoluteHole(seat: Int, progress: Int): Int {
        return (ENTRY_HOLES[seat] + progress) % TRACK_LEN
    }

    /**
     * Maps 68 perimeter holes + 4 corner nests + 4x4 home lanes cleanly onto a normalized 0..1 square canvas.
     */
    fun normalizedCoord(seat: Int, marbleIdx: Int, progress: Int): GridCoord {
        if (progress < 0) {
            val baseAngles = listOf(225.0, 315.0, 45.0, 135.0) // TL=0, TR=1, BR=2, BL=3
            val rad = baseAngles[seat] * PI / 180.0
            val cx = 0.5f + cos(rad).toFloat() * 0.35f
            val cy = 0.5f + sin(rad).toFloat() * 0.35f
            val offX = if (marbleIdx % 2 == 0) -0.045f else 0.045f
            val offY = if (marbleIdx < 2) -0.045f else 0.045f
            return GridCoord(cx + offX, cy + offY)
        }
        if (progress in 0..67) {
            val abs = absoluteHole(seat, progress)
            // Start Seat 0 at Top-Left angle (-135 deg) clockwise around an octagonal rounded ring
            val angleDeg = -135.0 + (abs.toDouble() / TRACK_LEN.toDouble()) * 360.0
            val angle = angleDeg * PI / 180.0
            val radius = 0.425f
            return GridCoord(
                0.5f + (cos(angle) * radius).toFloat(),
                0.5f + (sin(angle) * radius).toFloat()
            )
        }
        // Safe home pits 68..71 heading inward from each player's corner toward center
        val homeDepth = (progress - 68).coerceIn(0, 3)
        val cornerAngles = listOf(-135.0, -45.0, 45.0, 135.0)
        val angle = cornerAngles[seat] * PI / 180.0
        val r = 0.31f - homeDepth * 0.062f
        return GridCoord(
            0.5f + (cos(angle) * r).toFloat(),
            0.5f + (sin(angle) * r).toFloat()
        )
    }
}

object JackarooEngine {
    private fun createDeck(mode: JackarooMode, rng: Random = Random.Default): List<PlayingCard> {
        val cards = mutableListOf<PlayingCard>()
        var idSeq = 0
        val suits = listOf(CardSuit.SPADES, CardSuit.HEARTS, CardSuit.DIAMONDS, CardSuit.CLUBS)
        val ranks = CardRank.entries.filter { it != CardRank.JOKER }
        for (s in suits) {
            for (r in ranks) {
                cards.add(PlayingCard("c_${idSeq++}", r, s))
            }
        }
        if (mode == JackarooMode.COMPLEX) {
            cards.add(PlayingCard("c_${idSeq++}", CardRank.JOKER, CardSuit.WILD))
            cards.add(PlayingCard("c_${idSeq++}", CardRank.JOKER, CardSuit.WILD))
        }
        return cards.shuffled(rng)
    }

    fun createNewMatch(
        mode: JackarooMode,
        humanName: String,
        seed: Long? = null
    ): JackarooState {
        val rng = seed?.let { Random(it) } ?: Random.Default
        val fullDeck = createDeck(mode, rng)
        val hands = List(4) { seat -> fullDeck.subList(seat * 4, seat * 4 + 4).toList() }
        val remaining = fullDeck.drop(16)

        val initPos = List(4) {
            if (mode == JackarooMode.QUICK) listOf(0, -1, -1, -1)
            else listOf(-1, -1, -1, -1)
        }

        return JackarooState(
            mode = mode,
            seatNames = mapOf(
                3 to "${humanName.ifBlank { "You" }} (T1)",
                1 to "Partner (T1)",
                0 to "Tariq (T2)",
                2 to "Elena (T2)"
            ),
            positions = initPos,
            hands = hands,
            deck = remaining,
            activeSeat = 3,
            statusMessage = "Select a card from your hand"
        )
    }

    fun isTeammate(seatA: Int, seatB: Int): Boolean = (seatA + 2) % 4 == seatB

    fun targetFinishCount(mode: JackarooMode): Int = if (mode == JackarooMode.QUICK) 2 else 4

    /**
     * When a player has already finished their own marbles, they command their teammate's marbles.
     */
    fun controlledSeat(state: JackarooState, seat: Int): Int {
        val target = targetFinishCount(state.mode)
        val ownDone = state.positions[seat].count { it >= 68 } >= target
        return if (ownDone) (seat + 2) % 4 else seat
    }

    fun legalOptionsForCard(state: JackarooState, seat: Int, cardIndex: Int): List<JackarooActionOption> {
        val hand = state.hands[seat]
        if (cardIndex !in hand.indices) return emptyList()
        val card = hand[cardIndex]
        val moveSeat = controlledSeat(state, seat)
        val marbles = state.positions[moveSeat]
        val options = mutableListOf<JackarooActionOption>()

        val canEnter = card.rank == CardRank.ACE || card.rank == CardRank.KING || card.rank == CardRank.JOKER
        if (canEnter) {
            val nestIdx = marbles.indexOfFirst { it < 0 }
            if (nestIdx >= 0 && marbles.none { it == 0 }) {
                options.add(
                    JackarooActionOption(
                        cardIndex = cardIndex,
                        kind = JackarooMoveKind.ENTER,
                        marbleIndex = nestIdx,
                        steps = 0,
                        label = "Enter Marble #${nestIdx + 1}"
                    )
                )
            }
        }

        // Jack Swap in Complex mode
        if (card.rank == CardRank.JACK && state.mode == JackarooMode.COMPLEX) {
            val myActive = marbles.indices.filter { marbles[it] in 0..67 }
            val oppSeats = listOf(0, 1, 2, 3).filter { it != moveSeat && !isTeammate(moveSeat, it) }
            for (myIdx in myActive) {
                for (oppSeat in oppSeats) {
                    state.positions[oppSeat].forEachIndexed { oppIdx, oppProg ->
                        if (oppProg in 0..67) {
                            options.add(
                                JackarooActionOption(
                                    cardIndex = cardIndex,
                                    kind = JackarooMoveKind.SWAP,
                                    marbleIndex = myIdx,
                                    steps = 0,
                                    swapTargetSeat = oppSeat,
                                    swapTargetMarble = oppIdx,
                                    label = "Swap M${myIdx + 1} ↔ ${state.seatNames[oppSeat]?.substringBefore(" ")}"
                                )
                            )
                        }
                    }
                }
            }
        }

        // Backwards 4
        if (card.rank == CardRank.FOUR) {
            marbles.forEachIndexed { idx, prog ->
                if (prog in 0..67) {
                    val dest = (prog - 4 + JackarooGeometry.TRACK_LEN) % JackarooGeometry.TRACK_LEN
                    if (marbles.none { it == dest }) {
                        options.add(
                            JackarooActionOption(
                                cardIndex = cardIndex,
                                kind = JackarooMoveKind.BACK_4,
                                marbleIndex = idx,
                                steps = -4,
                                label = "Marble #${idx + 1} Back 4"
                            )
                        )
                    }
                }
            }
        } else {
            val stepChoices = when (card.rank) {
                CardRank.ACE -> if (state.mode == JackarooMode.COMPLEX) listOf(1, 11) else listOf(1)
                CardRank.JACK -> if (state.mode == JackarooMode.COMPLEX) emptyList() else listOf(11)
                CardRank.JOKER -> listOf(13)
                else -> listOf(card.rank.steps)
            }
            for (step in stepChoices) {
                marbles.forEachIndexed { idx, prog ->
                    if (prog in 0..70) {
                        val dest = prog + step
                        if (dest <= 71 && marbles.none { it == dest }) {
                            options.add(
                                JackarooActionOption(
                                    cardIndex = cardIndex,
                                    kind = JackarooMoveKind.MOVE,
                                    marbleIndex = idx,
                                    steps = step,
                                    label = "Move M${idx + 1} +$step"
                                )
                            )
                        }
                    }
                }
            }
        }

        return options
    }

    fun selectCard(state: JackarooState, cardIndex: Int): JackarooState {
        if (!state.isHumanTurn || state.isGameOver) return state
        val opts = legalOptionsForCard(state, state.activeSeat, cardIndex)
        return state.copy(
            selectedCardIndex = cardIndex,
            availableOptions = opts,
            statusMessage = if (opts.isEmpty()) "No legal move — tap Burn Card to discard" else "Choose a move or tap highlighted marble"
        )
    }

    fun executeAction(state: JackarooState, option: JackarooActionOption): JackarooState {
        val seat = state.activeSeat
        val moveSeat = controlledSeat(state, seat)
        val mutablePos = state.positions.map { it.toMutableList() }
        val mutableHands = state.hands.map { it.toMutableList() }

        val playedCard = mutableHands[seat].removeAt(option.cardIndex)
        val updatedDiscard = state.discardPile + playedCard
        var capturesCount = state.captures
        var status = ""

        when (option.kind) {
            JackarooMoveKind.ENTER -> {
                mutablePos[moveSeat][option.marbleIndex] = 0
                capturesCount += clearHoleOpponents(mutablePos, moveSeat, 0)
                status = "${state.seatNames[seat]} entered a marble"
            }
            JackarooMoveKind.BACK_4 -> {
                val cur = mutablePos[moveSeat][option.marbleIndex]
                val dest = (cur - 4 + JackarooGeometry.TRACK_LEN) % JackarooGeometry.TRACK_LEN
                mutablePos[moveSeat][option.marbleIndex] = dest
                capturesCount += clearHoleOpponents(mutablePos, moveSeat, dest)
                status = "${state.seatNames[seat]} retreated 4 spaces"
            }
            JackarooMoveKind.SWAP -> {
                val myProg = mutablePos[moveSeat][option.marbleIndex]
                val oppProg = mutablePos[option.swapTargetSeat][option.swapTargetMarble]
                val myAbs = JackarooGeometry.absoluteHole(moveSeat, myProg)
                val oppAbs = JackarooGeometry.absoluteHole(option.swapTargetSeat, oppProg)
                val newMyProg = (oppAbs - JackarooGeometry.ENTRY_HOLES[moveSeat] + JackarooGeometry.TRACK_LEN) % JackarooGeometry.TRACK_LEN
                val newOppProg = (myAbs - JackarooGeometry.ENTRY_HOLES[option.swapTargetSeat] + JackarooGeometry.TRACK_LEN) % JackarooGeometry.TRACK_LEN
                mutablePos[moveSeat][option.marbleIndex] = newMyProg
                mutablePos[option.swapTargetSeat][option.swapTargetMarble] = newOppProg
                status = "${state.seatNames[seat]} swapped marbles with Jack!"
            }
            JackarooMoveKind.MOVE -> {
                val cur = mutablePos[moveSeat][option.marbleIndex]
                val dest = cur + option.steps
                // King power sweep in Complex mode captures along path
                if (playedCard.rank == CardRank.KING && state.mode == JackarooMode.COMPLEX && cur >= 0) {
                    for (stepProg in (cur + 1)..dest.coerceAtMost(67)) {
                        capturesCount += clearHoleOpponents(mutablePos, moveSeat, stepProg)
                    }
                }
                mutablePos[moveSeat][option.marbleIndex] = dest
                if (dest <= 67) {
                    capturesCount += clearHoleOpponents(mutablePos, moveSeat, dest)
                }
                status = "${state.seatNames[seat]} moved +${option.steps}"
            }
            JackarooMoveKind.DISCARD -> {
                status = "${state.seatNames[seat]} burned ${playedCard.shortTitle}"
            }
        }

        // Check team victory
        val target = targetFinishCount(state.mode)
        val t1Done = mutablePos[3].count { it >= 68 } >= target && mutablePos[1].count { it >= 68 } >= target
        val t2Done = mutablePos[0].count { it >= 68 } >= target && mutablePos[2].count { it >= 68 } >= target
        val winTeam = when {
            t1Done -> 1
            t2Done -> 2
            else -> null
        }

        if (winTeam != null) {
            return state.copy(
                positions = mutablePos,
                hands = mutableHands,
                discardPile = updatedDiscard,
                selectedCardIndex = null,
                availableOptions = emptyList(),
                winnerTeam = winTeam,
                captures = capturesCount,
                turnCount = state.turnCount + 1,
                statusMessage = if (winTeam == 1) "Team 1 Victory!" else "Team 2 Victory!"
            )
        }

        // Re-deal if all hands empty
        var nextDeck = state.deck
        var nextDiscard = updatedDiscard
        val finalHands = if (mutableHands.all { it.isEmpty() }) {
            if (nextDeck.size < 16) {
                nextDeck = (nextDeck + nextDiscard).shuffled()
                nextDiscard = emptyList()
            }
            val dealt = mutableListOf<List<PlayingCard>>()
            var cursor = 0
            for (s in 0..3) {
                val slice = nextDeck.subList(cursor, (cursor + 4).coerceAtMost(nextDeck.size)).toList()
                dealt.add(slice)
                cursor += slice.size
            }
            nextDeck = nextDeck.drop(cursor)
            dealt
        } else {
            mutableHands
        }

        val order = listOf(3, 0, 1, 2)
        val nextSeat = order[(order.indexOf(seat) + 1) % 4]

        return state.copy(
            positions = mutablePos,
            hands = finalHands,
            deck = nextDeck,
            discardPile = nextDiscard,
            activeSeat = nextSeat,
            selectedCardIndex = null,
            availableOptions = emptyList(),
            captures = capturesCount,
            turnCount = state.turnCount + 1,
            statusMessage = "$status • ${state.seatNames[nextSeat]}'s turn"
        )
    }

    private fun clearHoleOpponents(
        positions: List<MutableList<Int>>,
        movingSeat: Int,
        trackProg: Int
    ): Int {
        if (trackProg !in 0..67) return 0
        val abs = JackarooGeometry.absoluteHole(movingSeat, trackProg)
        var count = 0
        for (other in 0..3) {
            if (other == movingSeat) continue
            positions[other].forEachIndexed { idx, prog ->
                if (prog in 0..67 && JackarooGeometry.absoluteHole(other, prog) == abs) {
                    positions[other][idx] = -1
                    count++
                }
            }
        }
        return count
    }

    fun chooseBotAction(state: JackarooState): JackarooActionOption {
        val seat = state.activeSeat
        val hand = state.hands[seat]
        val allOptions = hand.indices.flatMap { legalOptionsForCard(state, seat, it) }
        if (allOptions.isEmpty()) {
            return JackarooActionOption(0, JackarooMoveKind.DISCARD, 0, 0, label = "Discard")
        }
        val moveSeat = controlledSeat(state, seat)
        return allOptions.maxByOrNull { opt ->
            val cur = state.positions[moveSeat][opt.marbleIndex]
            var score = cur
            when (opt.kind) {
                JackarooMoveKind.ENTER -> score += 85
                JackarooMoveKind.SWAP -> score += 95
                JackarooMoveKind.BACK_4 -> score += 35
                JackarooMoveKind.MOVE -> {
                    val dest = cur + opt.steps
                    if (dest >= 68) score += 120
                    if (dest <= 67) {
                        val abs = JackarooGeometry.absoluteHole(moveSeat, dest)
                        val hitsOpponent = listOf(0, 1, 2, 3).any { o ->
                            o != moveSeat && !isTeammate(moveSeat, o) &&
                                state.positions[o].any { it in 0..67 && JackarooGeometry.absoluteHole(o, it) == abs }
                        }
                        if (hitsOpponent) score += 140
                    }
                    score += opt.steps * 2
                }
                JackarooMoveKind.DISCARD -> score -= 50
            }
            score
        } ?: allOptions.first()
    }
}
