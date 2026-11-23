package xyz.daaren.chess.core

import xyz.daaren.chess.core.game.GameResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChessGameStartPositionTest {
    private val customFen = "4k3/8/8/8/4Q3/8/8/4K3 w - - 0 1"

    private fun customGame(): ChessGame = ChessGame().apply { loadFen(customFen) }

    @Test
    fun getPgn_customStartFen_rendersMovesFromThatPosition() {
        val game = customGame()
        assertTrue(game.makeUciMove("e4e7"))

        assertEquals("Qe7+", game.getPgn())
    }

    @Test
    fun undo_customStartFen_returnsToThatPosition() {
        val game = customGame()
        assertTrue(game.makeUciMove("e4e5"))

        assertTrue(game.undo())

        assertEquals(customFen, game.getFen())
    }

    @Test
    fun redo_customStartFen_restoresMove() {
        val game = customGame()
        assertTrue(game.makeUciMove("e4e5"))
        val fenAfterMove = game.getFen()
        game.undo()

        assertTrue(game.redo())

        assertEquals(fenAfterMove, game.getFen())
    }

    @Test
    fun goToMoveIndex_customStartFen_replaysFromThatPosition() {
        val game = customGame()
        assertTrue(game.makeUciMove("e4e5"))
        val fenAfterFirstMove = game.getFen()
        assertTrue(game.makeUciMove("e8d8"))

        assertTrue(game.goToMoveIndex(0))

        assertEquals(fenAfterFirstMove, game.getFen())
    }

    @Test
    fun undo_afterLoadPgn_returnsToLoadedPosition() {
        val game = ChessGame()
        game.loadPgn("1. e4 e5")
        val loadedFen = game.getFen()
        assertTrue(game.makeUciMove("g1f3"))

        assertTrue(game.undo())

        assertEquals(loadedFen, game.getFen())
    }

    @Test
    fun undoThenRedo_keepsStartPositionInRepetitionCount() {
        val game = ChessGame()
        val shuffle = listOf("g1f3", "g8f6", "f3g1", "f6g8")
        (shuffle + shuffle).forEach { assertTrue(game.makeUciMove(it)) }

        game.undo()
        game.redo()

        assertEquals(GameResult.Draw.ThreefoldRepetition, game.getGameResult())
    }
}
