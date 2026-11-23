package xyz.daaren.chess.core.move

import xyz.daaren.chess.core.ChessGame
import xyz.daaren.chess.core.board.Square
import xyz.daaren.chess.core.piece.PieceType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MoveTest {
    @Test
    fun movesWithDifferentFromSquaresAreNotEqual() {
        val move1 = Move(from = Square("e2"), to = Square("e4"))
        val move2 = Move(from = Square("d2"), to = Square("e4"))
        kotlin.test.assertNotEquals(move1, move2)
    }

    @Test
    fun movesWithDifferentToSquaresAreNotEqual() {
        val move1 = Move(from = Square("e2"), to = Square("e4"))
        val move2 = Move(from = Square("e2"), to = Square("e5"))
        kotlin.test.assertNotEquals(move1, move2)
    }

    @Test
    fun toStringReturnsCorrectFormatWithoutPromotion() {
        val move = Move(from = Square("e2"), to = Square("e4"))
        assertEquals("e2e4", move.toString())
    }

    @Test
    fun toStringReturnsCorrectFormatWithPromotion() {
        val move = Move(from = Square("e7"), to = Square("e8"), promotionPieceType = PieceType.QUEEN)
        assertEquals("e7e8q", move.toString())
    }

    @Test
    fun knightPromotionUsesLetterN() {
        val move = Move(from = Square("e7"), to = Square("e8"), promotionPieceType = PieceType.KNIGHT)
        assertEquals("e7e8n", move.toUci())
        assertEquals("e7e8n", move.toString())
    }

    @Test
    fun everyLegalPromotionRoundTripsThroughUci() {
        val fen = "7k/P7/8/8/8/8/8/K7 w - - 0 1"
        val promotions =
            ChessGame()
                .apply { loadFen(fen) }
                .getLegalMoves()
                .filter { it.promotionPieceType != null }

        assertEquals(4, promotions.size)
        promotions.forEach { move ->
            val game = ChessGame().apply { loadFen(fen) }
            assertTrue(game.makeUciMove(move.toUci()), "Expected ${move.toUci()} to be accepted")
        }
    }

    @Test
    fun malformedUciIsRejectedWithoutChangingPosition() {
        val malformed = listOf("", "e2", "e2e", "e2e4x", "e2e4 ", "e2e4Q", "e2e4qq", "E2E4", "e?e4", "e2e?", "z2z4", "e9e4")
        malformed.forEach { uci ->
            val game = ChessGame()
            val fen = game.getFen()
            assertFalse(game.makeUciMove(uci), "Expected '$uci' to be rejected")
            assertEquals(fen, game.getFen())
        }
    }

    @Test
    fun invalidPromotionLetterIsRejected() {
        val fen = "7k/P7/8/8/8/8/8/K7 w - - 0 1"
        listOf("a7a8x", "a7a8k", "a7a8Q").forEach { uci ->
            val game = ChessGame().apply { loadFen(fen) }
            assertFalse(game.makeUciMove(uci), "Expected '$uci' to be rejected")
        }
    }
}
