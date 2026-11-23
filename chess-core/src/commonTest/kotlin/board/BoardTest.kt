package xyz.daaren.chess.core.board

import xyz.daaren.chess.core.move.Move
import xyz.daaren.chess.core.piece.Piece
import xyz.daaren.chess.core.piece.PieceColor
import xyz.daaren.chess.core.piece.PieceType
import xyz.daaren.chess.core.utils.FenUtils
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BoardTest {
    private val whitePawn = Piece(PieceType.PAWN, PieceColor.WHITE)
    private val whiteRook = Piece(PieceType.ROOK, PieceColor.WHITE)
    private val whiteKing = Piece(PieceType.KING, PieceColor.WHITE)

    private fun boardOf(fen: String): Board = FenUtils.parseFen(fen).first

    @Test
    fun getAllPieces_returnsPiecesFromA1ToH8() {
        val squares = Board.initialBoard().getAllPieces().map { it.second.toString() }

        val expected = (1..8).flatMap { rank -> ('a'..'h').map { "$it$rank" } }.filter { it[1] in "1278" }
        assertEquals(expected, squares)
    }

    @Test
    fun get_outOfBoundsSquare_returnsNullWithoutAliasing() {
        val board = Board.initialBoard()

        listOf("i1", "a9", "a0", "z9").forEach { assertNull(board[Square(it)], "Expected $it to be empty") }
    }

    @Test
    fun constructor_placesPiecesFromMap() {
        val board = Board(mutableMapOf(Square("e4") to whitePawn))

        assertEquals(whitePawn, board["e4"])
        assertEquals(listOf(whitePawn to Square("e4")), board.getAllPieces())
    }

    @Test
    fun copy_isIndependentOfOriginal() {
        val original = Board.initialBoard()
        val copy = original.copy()

        copy["e2"] = null

        assertEquals(whitePawn, original["e2"])
        assertNull(copy["e2"])
    }

    @Test
    fun applyMove_leavesOriginalUnchanged() {
        val original = Board.initialBoard()

        val next = original.applyMove(Move("e2", "e4"))

        assertEquals(whitePawn, original["e2"])
        assertNull(original["e4"])
        assertNull(next["e2"])
        assertEquals(whitePawn, next["e4"])
    }

    @Test
    fun applyMove_promotionReplacesPawn() {
        val next = boardOf("7k/P7/8/8/8/8/8/K7 w - - 0 1").applyMove(Move("a7", "a8", PieceType.KNIGHT))

        assertEquals(Piece(PieceType.KNIGHT, PieceColor.WHITE), next["a8"])
        assertNull(next["a7"])
    }

    @Test
    fun applyMove_enPassantRemovesCapturedPawn() {
        val move = Move(Square("e5"), Square("d6"), isCapture = true, isEnPassantCapture = true)

        val next = boardOf("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2").applyMove(move)

        assertEquals(whitePawn, next["d6"])
        assertNull(next["d5"])
        assertNull(next["e5"])
    }

    @Test
    fun applyMove_castlingMovesRook() {
        val board = boardOf("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1")

        val kingside = board.applyMove(Move(Square("e1"), Square("g1"), isCastlingKingside = true))
        val queenside = board.applyMove(Move(Square("e1"), Square("c1"), isCastlingQueenside = true))

        assertEquals(whiteKing, kingside["g1"])
        assertEquals(whiteRook, kingside["f1"])
        assertNull(kingside["h1"])
        assertEquals(whiteKing, queenside["c1"])
        assertEquals(whiteRook, queenside["d1"])
        assertNull(queenside["a1"])
    }

    @Test
    fun getKingSquare_findsEachKing() {
        val board = boardOf("8/8/2k5/8/8/5K2/8/8 w - - 0 1")

        assertEquals(Square("f3"), board.getKingSquare(PieceColor.WHITE))
        assertEquals(Square("c6"), board.getKingSquare(PieceColor.BLACK))
    }
}
