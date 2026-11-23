package xyz.daaren.chess.core.move

import xyz.daaren.chess.core.board.Board
import xyz.daaren.chess.core.board.Square
import xyz.daaren.chess.core.game.GameState
import xyz.daaren.chess.core.move.piece.BishopMoveGenerator
import xyz.daaren.chess.core.move.piece.KingMoveGenerator
import xyz.daaren.chess.core.move.piece.KnightMoveGenerator
import xyz.daaren.chess.core.move.piece.PawnMoveGenerator
import xyz.daaren.chess.core.move.piece.PieceMoveGenerator
import xyz.daaren.chess.core.move.piece.QueenMoveGenerator
import xyz.daaren.chess.core.move.piece.RookMoveGenerator
import xyz.daaren.chess.core.piece.PieceType

/**
 * Generates all pseudo-legal moves for a given board and game state.
 * Pseudo-legal moves do not consider checks.
 */
internal object PseudoLegalMoveGenerator {
    private val pieceMoveGenerators: Map<PieceType, PieceMoveGenerator> =
        mapOf(
            PieceType.PAWN to PawnMoveGenerator(),
            PieceType.ROOK to RookMoveGenerator(),
            PieceType.KNIGHT to KnightMoveGenerator(),
            PieceType.BISHOP to BishopMoveGenerator(),
            PieceType.KING to KingMoveGenerator(),
            PieceType.QUEEN to QueenMoveGenerator(),
        )

    /**
     * Returns all pseudo-legal moves for the current player on the given board.
     *
     * @param board The current board state.
     * @param gameState The current game state.
     * @return List of pseudo-legal moves.
     */
    fun getAllPseudoLegalMoves(
        board: Board,
        gameState: GameState,
    ): List<Move> {
        val playerColor = gameState.currentPlayer
        val allMoves = mutableListOf<Move>()

        for ((piece, square) in board.getAllPieces()) {
            if (piece.color == playerColor) allMoves += getPseudoLegalMovesFrom(square, board, gameState)
        }
        return allMoves
    }

    /**
     * Returns the pseudo-legal moves of the piece on [square], or an empty list if the square is empty.
     *
     * @param square The square to generate moves from.
     * @param board The current board state.
     * @param gameState The current game state.
     * @return List of pseudo-legal moves from [square].
     */
    fun getPseudoLegalMovesFrom(
        square: Square,
        board: Board,
        gameState: GameState,
    ): List<Move> {
        val piece = board[square] ?: return emptyList()
        return pieceMoveGenerators
            .getValue(piece.pieceType)
            .generatePseudoLegalMoves(piece, square, board, gameState)
    }
}
