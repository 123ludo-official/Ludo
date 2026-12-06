package com.example

import com.example.engine.CardRank
import com.example.engine.CardSuit
import com.example.engine.JackarooActionOption
import com.example.engine.JackarooEngine
import com.example.engine.JackarooMode
import com.example.engine.JackarooMoveKind
import com.example.engine.PlayingCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JackarooEngineTest {

    @Test
    fun basicMode_enterOnAceAndRetreatOnFour() {
        val base = JackarooEngine.createNewMatch(JackarooMode.BASIC, "Tester", seed = 7L).copy(
            hands = listOf(
                emptyList(),
                emptyList(),
                emptyList(),
                listOf(
                    PlayingCard("a1", CardRank.ACE, CardSuit.SPADES),
                    PlayingCard("f4", CardRank.FOUR, CardSuit.HEARTS)
                )
            ),
            positions = listOf(
                listOf(-1, -1, -1, -1),
                listOf(-1, -1, -1, -1),
                listOf(-1, -1, -1, -1),
                listOf(1, -1, -1, -1)
            )
        )

        val aceOpts = JackarooEngine.legalOptionsForCard(base, 3, 0)
        assertTrue(aceOpts.any { it.kind == JackarooMoveKind.ENTER })

        val fourOpts = JackarooEngine.legalOptionsForCard(base, 3, 1)
        val back4 = fourOpts.firstOrNull { it.kind == JackarooMoveKind.BACK_4 }
        assertNotNull(back4)

        val afterRetreat = JackarooEngine.executeAction(base, back4!!)
        // progress 1 - 4 mod 68 = 65
        assertEquals(65, afterRetreat.positions[3][0])
        assertEquals(0, afterRetreat.activeSeat)
    }

    @Test
    fun complexMode_jackSwapsWithOpponentAndAceAllowsEleven() {
        val base = JackarooEngine.createNewMatch(JackarooMode.COMPLEX, "Tester", seed = 11L).copy(
            hands = listOf(
                emptyList(),
                emptyList(),
                emptyList(),
                listOf(
                    PlayingCard("j1", CardRank.JACK, CardSuit.CLUBS),
                    PlayingCard("a2", CardRank.ACE, CardSuit.DIAMONDS)
                )
            ),
            positions = listOf(
                listOf(5, -1, -1, -1), // Seat 0 entry 0 -> abs 5
                listOf(-1, -1, -1, -1),
                listOf(-1, -1, -1, -1),
                listOf(10, -1, -1, -1) // Seat 3 entry 51 + 10 = abs 61
            )
        )

        val aceOpts = JackarooEngine.legalOptionsForCard(base, 3, 1)
        assertTrue(aceOpts.any { it.steps == 11 })

        val jackOpts = JackarooEngine.legalOptionsForCard(base, 3, 0)
        val swap = jackOpts.firstOrNull { it.kind == JackarooMoveKind.SWAP }
        assertNotNull(swap)

        val afterSwap = JackarooEngine.executeAction(base, swap!!)
        // Seat 3 should now stand at Seat 0's abs 5 => (5 - 51 + 68) = 22
        assertEquals(22, afterSwap.positions[3][0])
        // Seat 0 should now stand at Seat 3's abs 61 => (61 - 0 + 68) % 68 = 61
        assertEquals(61, afterSwap.positions[0][0])
    }

    @Test
    fun quickMode_teamWinsWithTwoHomeMarblesEach() {
        val nearWin = JackarooEngine.createNewMatch(JackarooMode.QUICK, "Tester", seed = 5L).copy(
            hands = listOf(
                emptyList(),
                emptyList(),
                emptyList(),
                listOf(PlayingCard("f5", CardRank.FIVE, CardSuit.HEARTS))
            ),
            positions = listOf(
                listOf(-1, -1, -1, -1),
                listOf(68, 69, -1, -1), // Partner already has 2 home marbles
                listOf(-1, -1, -1, -1),
                listOf(68, 65, -1, -1)  // Seat 3 needs 1 more (+5 -> 70 in safe home)
            )
        )
        val moveOpt = JackarooActionOption(
            cardIndex = 0,
            kind = JackarooMoveKind.MOVE,
            marbleIndex = 1,
            steps = 5,
            label = "Move M2 +5"
        )
        val won = JackarooEngine.executeAction(nearWin, moveOpt)
        assertEquals(1, won.winnerTeam)
    }

    @Test
    fun botChoosesLegalActionCleanly() {
        val st = JackarooEngine.createNewMatch(JackarooMode.QUICK, "Tester", seed = 21L).copy(activeSeat = 0)
        val action = JackarooEngine.chooseBotAction(st)
        val after = JackarooEngine.executeAction(st, action)
        assertEquals(1, after.turnCount)
    }
}
