package xyz.daaren.chess.core.game

import xyz.daaren.chess.core.board.Board
import xyz.daaren.chess.core.board.Square
import xyz.daaren.chess.core.move.Move
import xyz.daaren.chess.core.piece.Piece
import xyz.daaren.chess.core.piece.PieceColor
import xyz.daaren.chess.core.piece.PieceType

/**
 * Determines which pieces have left the board by capture.
 */
internal object CapturedPieces {
    private const val STANDARD_PAWNS = 8
    private val STANDARD_OFFICERS =
        mapOf(
            PieceType.KNIGHT to 2,
            PieceType.BISHOP to 2,
            PieceType.ROOK to 2,
            PieceType.QUEEN to 1,
        )

    /**
     * Returns the pieces a standard army lacks on [board], white first. Officers beyond the standard
     * count must have been promoted, so each one accounts for a missing pawn.
     */
    fun missingFromStandardSet(board: Board): List<Piece> {
        val pieces = board.getAllPieces().map { it.first }
        return PieceColor.entries.flatMap { color ->
            val counts = pieces.filter { it.color == color }.groupingBy { it.pieceType }.eachCount()
            missingTypes(counts).map { Piece(it, color) }
        }
    }

    /**
     * Returns the piece captured by [move] when played on [board], or null if it captures nothing.
     */
    fun capturedBy(
        move: Move,
        board: Board,
    ): Piece? = if (move.isEnPassantCapture) board[Square(move.to.file, move.from.rank)] else board[move.to]

    private fun missingTypes(counts: Map<PieceType, Int>): List<PieceType> {
        val promoted =
            STANDARD_OFFICERS.entries.sumOf { (type, standard) ->
                (counts.getOrElse(type) { 0 } - standard).coerceAtLeast(0)
            }
        val missingPawns = (STANDARD_PAWNS - counts.getOrElse(PieceType.PAWN) { 0 } - promoted).coerceAtLeast(0)
        val missingOfficers =
            STANDARD_OFFICERS.flatMap { (type, standard) ->
                List((standard - counts.getOrElse(type) { 0 }).coerceAtLeast(0)) { type }
            }
        return List(missingPawns) { PieceType.PAWN } + missingOfficers
    }
}
