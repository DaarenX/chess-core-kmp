package xyz.daaren.chess.core.utils

import xyz.daaren.chess.core.board.Square
import xyz.daaren.chess.core.move.Move
import kotlin.test.Test
import kotlin.test.assertEquals

class SanDisambiguationTest {
    private fun sanOf(
        fen: String,
        from: String,
        to: String,
    ): String {
        val (board, state) = FenUtils.parseFen(fen)
        val move = Move.fromUci(from + to, board, state) ?: error("$from$to is illegal")
        assertEquals(Square(from), move.from)
        return SanUtils.moveToSan(move, board, state)
    }

    @Test
    fun pinnedTwin_needsNoDisambiguation() {
        assertEquals("Nc3", sanOf("4r2k/8/8/8/8/8/4N3/1N2K3 w - - 0 1", "b1", "c3"))
    }

    @Test
    fun twinsOnDifferentFiles_useFile() {
        assertEquals("Nbd2", sanOf("7k/8/8/8/8/5N2/8/1N2K3 w - - 0 1", "b1", "d2"))
    }

    @Test
    fun twinsOnSameFile_useRank() {
        assertEquals("R1a3", sanOf("7k/8/8/R7/8/8/8/R3K3 w - - 0 1", "a1", "a3"))
    }

    @Test
    fun threeQueens_useFullSquare() {
        // Moving off the h-file also uncovers the h1 queen's check on h8.
        assertEquals("Qh4e1+", sanOf("7k/8/8/8/4Q2Q/8/8/K6Q w - - 0 1", "h4", "e1"))
    }

    @Test
    fun checkmatingMove_usesMateSuffix() {
        assertEquals("Ra8#", sanOf("7k/8/6K1/8/8/8/8/R7 w - - 0 1", "a1", "a8"))
    }

    @Test
    fun nonMatingCheck_usesCheckSuffix() {
        assertEquals("Ra8+", sanOf("7k/8/8/8/8/8/8/R3K3 w - - 0 1", "a1", "a8"))
    }
}
