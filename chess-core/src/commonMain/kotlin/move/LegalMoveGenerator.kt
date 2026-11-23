package xyz.daaren.chess.core.move

import xyz.daaren.chess.core.board.Board
import xyz.daaren.chess.core.board.File
import xyz.daaren.chess.core.board.Rank
import xyz.daaren.chess.core.board.Square
import xyz.daaren.chess.core.board.contains
import xyz.daaren.chess.core.game.GameState
import xyz.daaren.chess.core.game.GameUtils
import xyz.daaren.chess.core.piece.PieceColor

/**
 * Generates all legal moves for the current player, filtering out pseudo-legal moves
 * that would leave the player's king in check.
 */
internal class LegalMoveGenerator {
    /**
     * Returns a list of all legal moves for the current player.
     *
     * @param board The current board state.
     * @param currentPlayerGameState The current game state for the player.
     * @return List of legal moves.
     */
    fun getAllLegalMoves(
        board: Board,
        currentPlayerGameState: GameState,
    ): List<Move> {
        val isInCheck = GameUtils.isKingInCheck(currentPlayerGameState.currentPlayer, board)
        return PseudoLegalMoveGenerator
            .getAllPseudoLegalMoves(board, currentPlayerGameState)
            .filter { isLegal(it, board, isInCheck) }
    }

    /**
     * Returns the legal moves of the current player's piece on [from], without generating other pieces' moves.
     *
     * @param board The current board state.
     * @param gameState The current game state.
     * @param from The square to generate moves from.
     * @return Legal moves from [from], or an empty list if it does not hold a piece of the current player.
     */
    fun getLegalMovesFrom(
        board: Board,
        gameState: GameState,
        from: Square,
    ): List<Move> {
        if (board[from]?.color != gameState.currentPlayer) return emptyList()
        val isInCheck = GameUtils.isKingInCheck(gameState.currentPlayer, board)
        return PseudoLegalMoveGenerator
            .getPseudoLegalMovesFrom(from, board, gameState)
            .filter { isLegal(it, board, isInCheck) }
    }

    /**
     * Returns true if the current player has at least one legal move, stopping at the first one found.
     *
     * @param board The current board state.
     * @param gameState The current game state.
     * @return True if a legal move exists.
     */
    fun hasLegalMove(
        board: Board,
        gameState: GameState,
    ): Boolean {
        val isInCheck = GameUtils.isKingInCheck(gameState.currentPlayer, board)
        return board.getAllPieces().any { (piece, square) ->
            piece.color == gameState.currentPlayer &&
                PseudoLegalMoveGenerator
                    .getPseudoLegalMovesFrom(square, board, gameState)
                    .any { isLegal(it, board, isInCheck) }
        }
    }

    /**
     * Returns true if the current player can legally capture on the en passant target square.
     *
     * @param board The current board state.
     * @param gameState The current game state.
     * @return True if a legal en passant capture exists.
     */
    fun hasLegalEnPassant(
        board: Board,
        gameState: GameState,
    ): Boolean {
        val target = gameState.enPassantTargetSquare ?: return false
        val pawnRank = target.rank + if (gameState.currentPlayer == PieceColor.WHITE) -1 else 1
        return intArrayOf(-1, 1).any { fileOffset ->
            val pawnFile = target.file + fileOffset
            pawnFile in File.getRange() &&
                pawnRank in Rank.getRange() &&
                getLegalMovesFrom(board, gameState, Square(pawnFile, pawnRank)).any { it.isEnPassantCapture }
        }
    }

    /**
     * Checks that a pseudo-legal [move] does not leave its own king in check and, for castling,
     * that the king neither starts in check nor crosses an attacked square.
     */
    private fun isLegal(
        move: Move,
        board: Board,
        isInCheck: Boolean,
    ): Boolean {
        val color = board[move.from]?.color ?: return false
        val isCastling = move.isCastlingKingside || move.isCastlingQueenside
        if (isCastling && (isInCheck || !isCastlingPathSafe(move, color, board))) return false
        return !GameUtils.isKingInCheck(color, board.applyMove(move))
    }

    /**
     * Checks if the castling path is safe (i.e., not attacked by the opponent).
     * The king's starting square (e-file) is NOT included here because the caller
     * already verifies that the king is not in check before calling this method.
     *
     * @param castlingMove The castling move to check.
     * @param kingColor The color of the king.
     * @param board The current board state.
     * @return True if the castling path is safe, false otherwise.
     */
    private fun isCastlingPathSafe(
        castlingMove: Move,
        kingColor: PieceColor,
        board: Board,
    ): Boolean {
        val kingRank = castlingMove.from.rank
        val pathSquares =
            when {
                castlingMove.isCastlingKingside -> {
                    listOf(
                        Square(File('f'), kingRank),
                        Square(File('g'), kingRank),
                    )
                }

                castlingMove.isCastlingQueenside -> {
                    listOf(
                        Square(File('d'), kingRank),
                        Square(File('c'), kingRank),
                    )
                }

                else -> {
                    return false
                }
            }

        return pathSquares.none { square ->
            GameUtils.isSquareAttackedBy(square, kingColor.opposite(), board)
        }
    }
}
