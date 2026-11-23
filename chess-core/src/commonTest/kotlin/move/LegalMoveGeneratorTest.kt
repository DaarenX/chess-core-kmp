package xyz.daaren.chess.core.move

import xyz.daaren.chess.core.board.Board
import xyz.daaren.chess.core.board.Square
import xyz.daaren.chess.core.game.GameState
import xyz.daaren.chess.core.game.GameUtils
import xyz.daaren.chess.core.utils.FenUtils
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LegalMoveGeneratorTest {
    private val generator = LegalMoveGenerator()
    private val allSquares = (1..8).flatMap { rank -> ('a'..'h').map { Square("$it$rank") } }

    private val fens =
        listOf(
            FenUtils.DEFAULT_FEN,
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1",
            "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1",
            "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8",
            "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2",
            "8/8/8/8/k2pP2R/8/8/4K3 b - e3 0 1",
            "7R/8/8/8/8/8/8/k1K5 b - - 0 1",
            "k7/2Q5/1K6/8/8/8/8/8 b - - 0 1",
        )

    private fun positions(): List<Pair<Board, GameState>> =
        fens.map(FenUtils::parseFen).flatMap { (board, state) ->
            val children = generator.getAllLegalMoves(board, state).map { GameUtils.makeMove(board, state, it) }
            children + (board to state)
        }

    private fun signature(move: Move): String =
        "${move.toUci()} ${move.isCapture} ${move.isCastlingKingside} ${move.isCastlingQueenside} ${move.isEnPassantCapture}"

    private fun hasLegalEnPassant(fen: String): Boolean {
        val (board, state) = FenUtils.parseFen(fen)
        return generator.hasLegalEnPassant(board, state)
    }

    @Test
    fun getLegalMovesFrom_matchesFullGenerationOnEverySquare() {
        positions().forEach { (board, state) ->
            val all = generator.getAllLegalMoves(board, state)
            allSquares.forEach { square ->
                val expected = all.filter { it.from == square }.map(::signature)
                assertEquals(expected, generator.getLegalMovesFrom(board, state, square).map(::signature))
            }
        }
    }

    @Test
    fun hasLegalMove_matchesFullGeneration() {
        positions().forEach { (board, state) ->
            assertEquals(generator.getAllLegalMoves(board, state).isNotEmpty(), generator.hasLegalMove(board, state))
        }
    }

    @Test
    fun hasLegalEnPassant_matchesFullGeneration() {
        positions().forEach { (board, state) ->
            val expected = generator.getAllLegalMoves(board, state).any { it.isEnPassantCapture }
            assertEquals(expected, generator.hasLegalEnPassant(board, state))
        }
    }

    @Test
    fun hasLegalMove_falseForCheckmateAndStalemate() {
        listOf("R6k/8/6K1/8/8/8/8/8 b - - 0 1", "k7/2Q5/1K6/8/8/8/8/8 b - - 0 1").forEach { fen ->
            val (board, state) = FenUtils.parseFen(fen)
            assertFalse(generator.hasLegalMove(board, state), "Expected no legal move in $fen")
        }
    }

    @Test
    fun hasLegalEnPassant_trueWhenCaptureIsLegal() {
        assertTrue(hasLegalEnPassant("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2"))
    }

    @Test
    fun hasLegalEnPassant_falseWhenCaptureExposesKing() {
        assertFalse(hasLegalEnPassant("8/8/8/8/k2pP2R/8/8/4K3 b - e3 0 1"))
    }

    @Test
    fun hasLegalEnPassant_falseWithoutAdjacentPawn() {
        assertFalse(hasLegalEnPassant("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1"))
    }

    @Test
    fun getLegalMovesFrom_emptyForEmptySquareAndOpponentPiece() {
        val (board, state) = FenUtils.parseFen(FenUtils.DEFAULT_FEN)

        assertTrue(generator.getLegalMovesFrom(board, state, Square("e4")).isEmpty())
        assertTrue(generator.getLegalMovesFrom(board, state, Square("e7")).isEmpty())
    }
}
