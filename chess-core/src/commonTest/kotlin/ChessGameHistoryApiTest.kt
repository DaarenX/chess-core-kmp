package xyz.daaren.chess.core

import xyz.daaren.chess.core.board.Square
import xyz.daaren.chess.core.exception.InvalidFenException
import xyz.daaren.chess.core.game.GameResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChessGameHistoryApiTest {
    @Test
    fun fromHistory_defaultsToStandardStart() {
        assertEquals(ChessGame().getFen(), ChessGame.fromHistory().getFen())
    }

    @Test
    fun fromHistory_appliesMovesFromStandardStart() {
        val expected =
            ChessGame().apply {
                makeUciMove("e2e4")
                makeUciMove("e7e5")
            }

        val game = ChessGame.fromHistory(movesUci = listOf("e2e4", "e7e5"))

        assertEquals(expected.getFen(), game.getFen())
        assertEquals(expected.getMoveHistory(), game.getMoveHistory())
    }

    @Test
    fun fromHistory_appliesMovesFromCustomStart() {
        val game = ChessGame.fromHistory("4k3/8/8/8/4Q3/8/8/4K3 w - - 0 1", listOf("e4e7"))

        assertEquals("Qe7+", game.getPgn())
    }

    @Test
    fun fromHistory_keepsRepetitionHistory() {
        val shuffle = listOf("g1f3", "g8f6", "f3g1", "f6g8")

        val game = ChessGame.fromHistory(movesUci = shuffle + shuffle)

        assertEquals(GameResult.Draw.ThreefoldRepetition, game.getGameResult())
    }

    @Test
    fun fromHistory_illegalMove_throwsNamingTheMove() {
        val error =
            assertFailsWith<IllegalArgumentException> {
                ChessGame.fromHistory(movesUci = listOf("e2e4", "e2e5"))
            }

        assertTrue(error.message.orEmpty().contains("e2e5"))
    }

    @Test
    fun fromHistory_invalidFen_throws() {
        assertFailsWith<InvalidFenException> { ChessGame.fromHistory("not a fen") }
    }

    @Test
    fun getCheckedKingSquare_nullWhenNotInCheck() {
        assertNull(ChessGame().getCheckedKingSquare())
    }

    @Test
    fun getCheckedKingSquare_returnsSideToMoveKing() {
        val blackInCheck = ChessGame.fromHistory("4k3/8/8/8/8/8/8/R3K3 w - - 0 1", listOf("a1a8"))
        val whiteInCheck = ChessGame.fromHistory("r3k3/8/8/8/8/8/8/4K3 b - - 0 1", listOf("a8a1"))

        assertEquals(Square("e8"), blackInCheck.getCheckedKingSquare())
        assertEquals(Square("e1"), whiteInCheck.getCheckedKingSquare())
    }
}
