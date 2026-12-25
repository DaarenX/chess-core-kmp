package xyz.daaren.chess.core

import xyz.daaren.chess.core.piece.Piece
import xyz.daaren.chess.core.piece.PieceColor
import xyz.daaren.chess.core.piece.PieceType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChessGameCapturedPiecesTest {
    private val blackPawn = Piece(PieceType.PAWN, PieceColor.BLACK)
    private val blackKnight = Piece(PieceType.KNIGHT, PieceColor.BLACK)
    private val whiteQueen = Piece(PieceType.QUEEN, PieceColor.WHITE)
    private val whiteRook = Piece(PieceType.ROOK, PieceColor.WHITE)
    private val promotionFen = "rnbqkb1r/ppppppPp/8/8/8/8/PPPPPP1P/RNBQKBNR w KQkq - 0 1"

    @Test
    fun getCapturedPieces_emptyAtStandardStart() {
        assertTrue(ChessGame().getCapturedPieces().isEmpty())
    }

    @Test
    fun getCapturedPieces_includesNormalCapture() {
        val game = ChessGame.fromHistory(movesUci = listOf("e2e4", "d7d5", "e4d5"))

        assertEquals(listOf(blackPawn), game.getCapturedPieces())
    }

    @Test
    fun getCapturedPieces_includesEnPassantCapture() {
        val game = ChessGame.fromHistory(movesUci = listOf("e2e4", "a7a6", "e4e5", "d7d5", "e5d6"))

        assertEquals(listOf(blackPawn), game.getCapturedPieces())
    }

    @Test
    fun getCapturedPieces_promotedPawnIsNotCaptured() {
        val game = ChessGame.fromHistory(promotionFen, listOf("g7g8q"))

        // Black starts this position without its g-pawn and g8 knight.
        assertEquals(listOf(blackPawn, blackKnight), game.getCapturedPieces())
    }

    @Test
    fun getCapturedPieces_capturedPromotedPieceKeepsItsType() {
        val game = ChessGame.fromHistory(promotionFen, listOf("g7g8q", "h8g8"))

        assertEquals(listOf(blackPawn, blackKnight, whiteQueen), game.getCapturedPieces())
    }

    @Test
    fun getCapturedPieces_countsPiecesMissingFromCustomStart() {
        val game = ChessGame.fromHistory("rnbqkbnr/ppppppp1/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")

        assertEquals(listOf(blackPawn), game.getCapturedPieces())
    }

    @Test
    fun getCapturedPieces_extraPieceAtCustomStartOffsetsMissingPawn() {
        val game = ChessGame.fromHistory("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPP1/RNBQKBNQ w Qkq - 0 1")

        assertEquals(listOf(whiteRook), game.getCapturedPieces())
    }

    @Test
    fun getCapturedPieces_followsUndoAndRedo() {
        val game = ChessGame.fromHistory(movesUci = listOf("e2e4", "d7d5", "e4d5"))

        game.undo()
        assertTrue(game.getCapturedPieces().isEmpty())

        game.redo()
        assertEquals(listOf(blackPawn), game.getCapturedPieces())
    }
}
