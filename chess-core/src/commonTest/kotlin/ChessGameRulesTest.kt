package xyz.daaren.chess.core

import xyz.daaren.chess.core.game.GameResult
import xyz.daaren.chess.core.piece.PieceColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChessGameRulesTest {
    private fun gameAfter(
        fen: String,
        vararg moves: String,
    ): ChessGame =
        ChessGame().apply {
            loadFen(fen)
            moves.forEach { assertTrue(makeUciMove(it), "Expected $it to be legal") }
        }

    @Test
    fun getGameResult_checkmateOnHundredthHalfmove_returnsWin() {
        val game = gameAfter("7k/8/6K1/8/8/8/8/R7 w - - 99 80", "a1a8")

        assertEquals(GameResult.Win(PieceColor.WHITE), game.getGameResult())
    }

    @Test
    fun getGameResult_stalemateOnHundredthHalfmove_returnsStalemate() {
        val game = gameAfter("k7/8/1K6/8/8/8/8/2Q5 w - - 99 80", "c1c7")

        assertEquals(GameResult.Draw.Stalemate, game.getGameResult())
    }

    @Test
    fun getPgn_checkmateOnHundredthHalfmove_usesMateSuffix() {
        val game = gameAfter("7k/8/6K1/8/8/8/8/R7 w - - 99 80", "a1a8")

        assertEquals("Ra8#", game.getPgn())
    }

    @Test
    fun getGameResult_uncapturableEnPassantTarget_countsTowardRepetition() {
        val game =
            gameAfter(
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                "e2e4",
                "g8f6",
                "g1f3",
                "f6g8",
                "f3g1",
                "g8f6",
                "g1f3",
                "f6g8",
                "f3g1",
            )

        assertEquals(GameResult.Draw.ThreefoldRepetition, game.getGameResult())
    }

    @Test
    fun getGameResult_pinnedEnPassantCapture_countsTowardRepetition() {
        val game =
            gameAfter(
                "8/8/8/8/k2p3R/8/4P3/4K3 w - - 0 1",
                "e2e4",
                "a4a5",
                "h4h3",
                "a5a4",
                "h3h4",
                "a4a5",
                "h4h3",
                "a5a4",
                "h3h4",
            )

        assertEquals(GameResult.Draw.ThreefoldRepetition, game.getGameResult())
    }

    @Test
    fun getGameResult_legalEnPassantCapture_isDistinctPosition() {
        val shuffle = arrayOf("e8d8", "h1g1", "d8e8", "g1h1")
        val game = gameAfter("4k3/8/8/8/3p4/8/4P3/4K2R w - - 0 1", "e2e4", *shuffle, *shuffle)

        assertEquals(GameResult.Ongoing, game.getGameResult())

        shuffle.forEach { assertTrue(game.makeUciMove(it)) }

        assertEquals(GameResult.Draw.ThreefoldRepetition, game.getGameResult())
    }
}
