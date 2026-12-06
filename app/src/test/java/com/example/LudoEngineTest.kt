package com.example

import com.example.engine.GameVariant
import com.example.engine.LudoEngine
import com.example.engine.MatchType
import com.example.engine.MoveEventType
import com.example.engine.TurnPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoEngineTest {

    @Test
    fun classic_threeSixesForfeitBankAndAdvanceTurn() {
        var state = LudoEngine.createNewMatch(
            variant = GameVariant.CLASSIC,
            matchType = MatchType.BOT_1V1,
            humanName = "Tester",
            undoEnabled = true
        )
        assertEquals(3, state.activeSeat)

        state = LudoEngine.applyDiceRoll(state, 6, allowUndo = false)
        assertEquals(3, state.activeSeat)
        assertEquals(listOf(6), state.bankedSixes)

        state = LudoEngine.applyDiceRoll(state, 6, allowUndo = false)
        assertEquals(3, state.activeSeat)
        assertEquals(listOf(6, 6), state.bankedSixes)

        state = LudoEngine.applyDiceRoll(state, 6, allowUndo = false)
        assertEquals(1, state.activeSeat)
        assertTrue(state.bankedSixes.isEmpty())
        assertEquals(TurnPhase.ROLL, state.phase)
    }

    @Test
    fun classic_captureReturnsOpponentAndGrantsBonusCast() {
        val base = LudoEngine.createNewMatch(
            variant = GameVariant.CLASSIC,
            matchType = MatchType.BOT_1V1,
            humanName = "Tester",
            undoEnabled = false
        )
        // Seat 3 at progress 2 (abs = 41), Seat 1 at progress 30 (abs = (13+30)%52 = 43)
        // Rolling 2 moves Seat 3 to progress 4 (abs = 43, non-safe)
        val positions = listOf(
            listOf(-1, -1, -1, -1),
            listOf(30, -1, -1, -1),
            listOf(-1, -1, -1, -1),
            listOf(2, -1, -1, -1)
        )
        val rolled = LudoEngine.applyDiceRoll(base.copy(positions = positions), 2, allowUndo = false)
        assertEquals(TurnPhase.PICK_PAWN, rolled.phase)
        assertEquals(listOf(0), rolled.movablePawnIndices)

        val outcome = LudoEngine.executePawnMove(rolled, 0)
        assertNotNull(outcome)
        assertEquals(MoveEventType.CAPTURED, outcome!!.eventType)
        assertTrue(outcome.grantExtraRoll)
        assertEquals(-1, outcome.nextState.positions[1][0])
        assertEquals(3, outcome.nextState.activeSeat)
        assertEquals(1, outcome.nextState.totalHumanCaptures)
    }

    @Test
    fun classic_safeStarPreventsCapture() {
        val base = LudoEngine.createNewMatch(
            variant = GameVariant.CLASSIC,
            matchType = MatchType.BOT_1V1,
            humanName = "Tester",
            undoEnabled = false
        )
        // Seat 3 progress 8 => abs (39+8)%52 = 47 (SAFE STAR)
        // Seat 1 progress 34 => abs (13+34)%52 = 47 (same safe star)
        val positions = listOf(
            listOf(-1, -1, -1, -1),
            listOf(34, -1, -1, -1),
            listOf(-1, -1, -1, -1),
            listOf(6, -1, -1, -1)
        )
        val rolled = LudoEngine.applyDiceRoll(base.copy(positions = positions), 2, allowUndo = false)
        val outcome = LudoEngine.executePawnMove(rolled, 0)!!
        assertEquals(0, outcome.capturedCount)
        assertEquals(34, outcome.nextState.positions[1][0])
        assertEquals(1, outcome.nextState.activeSeat)
    }

    @Test
    fun arrowMode_slidesOnCornerShortcutAndArrivalWithTempSafe() {
        val base = LudoEngine.createNewMatch(
            variant = GameVariant.ARROW,
            matchType = MatchType.BOT_1V1,
            humanName = "Tester",
            undoEnabled = false
        )
        // Arrival arrow: progress 46 + roll 2 -> 48 -> slides to 51
        val posArrival = listOf(
            listOf(-1, -1, -1, -1),
            listOf(-1, -1, -1, -1),
            listOf(-1, -1, -1, -1),
            listOf(46, -1, -1, -1)
        )
        val rolled = LudoEngine.applyDiceRoll(base.copy(positions = posArrival), 2, allowUndo = false)
        val out = LudoEngine.executePawnMove(rolled, 0)!!
        assertEquals(MoveEventType.ARROW_ARRIVAL, out.eventType)
        assertEquals(51, out.nextState.positions[3][0])
        assertTrue(out.grantExtraRoll)

        // Temp safety: 2 opponent pawns on corner arrow progress 4 for seat 3 (abs 43 -> seat 1 progress 30)
        val stackedOpponents = listOf(
            listOf(-1, -1, -1, -1),
            listOf(30, 30, -1, -1),
            listOf(-1, -1, -1, -1),
            listOf(2, -1, -1, -1)
        )
        val hits = LudoEngine.capturableOpponentsAt(
            base.copy(positions = stackedOpponents),
            movingSeat = 3,
            newProgress = 4
        )
        assertTrue("2+ opponents on arrow tile must be temp safe", hits.isEmpty())
    }

    @Test
    fun quickAndMaster_requireCaptureBeforeHomeEntry() {
        val quick = LudoEngine.createNewMatch(
            variant = GameVariant.QUICK,
            matchType = MatchType.BOT_1V1,
            humanName = "Tester",
            undoEnabled = false
        )
        assertEquals(0, quick.positions[3][0])
        // At progress 49, without capture, rolling 3 (target 52 > 50) is illegal
        val lockedState = quick.copy(
            positions = listOf(listOf(-1, -1, -1, -1), listOf(-1, -1, -1, -1), listOf(-1, -1, -1, -1), listOf(49, -1, -1, -1)),
            capturedUnlock = listOf(false, false, false, false)
        )
        assertTrue(LudoEngine.legalMovesForRoll(lockedState, 3, 3).isEmpty())
        // Once capturedUnlock[3] = true, entering home 52 succeeds and wins at 56
        val unlockedState = lockedState.copy(
            capturedUnlock = listOf(false, false, false, true),
            positions = listOf(listOf(-1, -1, -1, -1), listOf(-1, -1, -1, -1), listOf(-1, -1, -1, -1), listOf(53, -1, -1, -1))
        )
        val rolledWin = LudoEngine.applyDiceRoll(unlockedState, 3, allowUndo = false)
        val winOutcome = LudoEngine.executePawnMove(rolledWin, 0)!!
        assertEquals(TurnPhase.GAME_OVER, winOutcome.nextState.phase)
        assertEquals(3, winOutcome.nextState.winnerSeat)
    }

    @Test
    fun undoRoll_restoresPriorBoardAndConsumesUndoCount() {
        val base = LudoEngine.createNewMatch(
            variant = GameVariant.CLASSIC,
            matchType = MatchType.BOT_1V1,
            humanName = "Tester",
            undoEnabled = true
        ).copy(
            positions = listOf(listOf(-1, -1, -1, -1), listOf(-1, -1, -1, -1), listOf(-1, -1, -1, -1), listOf(5, -1, -1, -1))
        )
        val rolled = LudoEngine.applyDiceRoll(base, 4, allowUndo = true)
        assertTrue(rolled.undoAvailable)
        assertEquals(3, rolled.undoLeft)

        val undone = LudoEngine.applyUndoRoll(rolled)
        assertNotNull(undone)
        assertFalse(undone!!.undoAvailable)
        assertEquals(2, undone.undoLeft)
        assertEquals(TurnPhase.ROLL, undone.phase)
        assertEquals(5, undone.positions[3][0])
        assertNull(undone.undoSnapshot)
    }

    @Test
    fun smartBot_prefersCapturingMoveOverPlainAdvance() {
        val base = LudoEngine.createNewMatch(
            variant = GameVariant.CLASSIC,
            matchType = MatchType.BOT_1V1,
            humanName = "Tester",
            undoEnabled = false
        ).copy(
            activeSeat = 1,
            // Bot pawn 0 at progress 10 (no capture), pawn 1 at progress 20 (abs 33 -> +2 = 35 matches human progress 48? Let's verify: human seat 3 at progress 48 => (39+48)%52=35! Bot pawn 1 at 20 => (13+20)%52=33, +2 = 35!)
            positions = listOf(
                listOf(-1, -1, -1, -1),
                listOf(10, 20, -1, -1),
                listOf(-1, -1, -1, -1),
                listOf(48, -1, -1, -1)
            )
        )
        val rolled = LudoEngine.applyDiceRoll(base, 2, allowUndo = false)
        val choice = LudoEngine.chooseSmartMove(rolled)
        assertNotNull(choice)
        assertEquals(1, choice!!.second)
    }

    @Test
    fun team2v2_teammatesDoNotCaptureEachOtherAndWinTogether() {
        val base = LudoEngine.createNewMatch(
            variant = GameVariant.CLASSIC,
            matchType = MatchType.TEAM_2V2,
            humanName = "Tester",
            undoEnabled = false
        )
        // Seat 3 (prog 4 -> abs 43) and Partner Seat 1 (prog 30 -> abs 43)
        val teamOverlapPos = listOf(
            listOf(-1, -1, -1, -1),
            listOf(30, -1, -1, -1),
            listOf(-1, -1, -1, -1),
            listOf(2, -1, -1, -1)
        )
        val rolled = LudoEngine.applyDiceRoll(base.copy(positions = teamOverlapPos), 2, allowUndo = false)
        val outcome = LudoEngine.executePawnMove(rolled, 0)!!
        assertEquals(0, outcome.capturedCount)
        assertEquals(30, outcome.nextState.positions[1][0])

        // Shared victory: Partner Seat 1 already finished all 4 pawns, Seat 3 finishes final pawn
        val nearTeamWin = base.copy(
            positions = listOf(
                listOf(-1, -1, -1, -1),
                listOf(56, 56, 56, 56),
                listOf(-1, -1, -1, -1),
                listOf(56, 56, 56, 53)
            )
        )
        val rollWin = LudoEngine.applyDiceRoll(nearTeamWin, 3, allowUndo = false)
        val winOut = LudoEngine.executePawnMove(rollWin, 3)!!
        assertEquals(TurnPhase.GAME_OVER, winOut.nextState.phase)
    }

    @Test
    fun magicTools_luckySixAndSanctuaryShieldWorkAsDesigned() {
        val base = LudoEngine.createNewMatch(
            variant = GameVariant.CLASSIC,
            matchType = MatchType.BOT_1V1,
            humanName = "Tester",
            undoEnabled = false
        )
        val armed = LudoEngine.activateMagicTool(base, com.example.engine.MagicToolType.LUCKY_SIX)!!
        assertEquals(6, armed.forcedNextRoll)
        assertEquals(0, armed.luckySixLeft)

        val rolled = LudoEngine.applyDiceRoll(armed, 2, allowUndo = false)
        assertEquals(6, rolled.lastDie)

        val shielded = LudoEngine.activateMagicTool(base, com.example.engine.MagicToolType.SANCTUARY_SHIELD)!!
        assertTrue(3 in shielded.shieldedSeats)

        // Shielded seat 3 pawn at progress 4 (abs 43) cannot be captured by Seat 1 moving to abs 43
        val pos = listOf(
            listOf(-1, -1, -1, -1),
            listOf(28, -1, -1, -1),
            listOf(-1, -1, -1, -1),
            listOf(4, -1, -1, -1)
        )
        val oppHits = LudoEngine.capturableOpponentsAt(
            shielded.copy(positions = pos, activeSeat = 1),
            movingSeat = 1,
            newProgress = 30
        )
        assertTrue(oppHits.isEmpty())
    }
}
