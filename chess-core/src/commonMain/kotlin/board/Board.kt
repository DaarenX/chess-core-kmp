package xyz.daaren.chess.core.board

import xyz.daaren.chess.core.move.Move
import xyz.daaren.chess.core.piece.Piece
import xyz.daaren.chess.core.piece.PieceColor
import xyz.daaren.chess.core.piece.PieceType

/**
 * The Board class represents the positions of pieces on a chessboard at a specific moment. It tracks which [Piece]
 * occupies each of the 64 squares, if any. It does not track castling rights, en passant targets, or move history.
 *
 * ## Internal Implementation Details
 * Pieces are stored in a 64-element array ordered from a1 to h8. [Piece] is immutable, so copying a board only copies
 * that array. Squares outside the board read as empty.
 *
 * ### Usage Example
 * ```Kotlin
 * val board = Board.initialBoard()
 * val pawn = board["e2"]
 * val newBoard = board.applyMove(Move("e2", "e4"))
 * ```
 */
class Board private constructor(
    private val squares: Array<Piece?>,
) {
    /**
     * Creates a board containing the pieces in [squaresMap]. Squares outside the board are ignored.
     */
    constructor(squaresMap: MutableMap<Square, Piece?> = mutableMapOf()) : this(toSquareArray(squaresMap))

    /**
     * Gets the [Piece] at the given [File] and [Rank], or null if the square is empty.
     */
    operator fun get(
        file: File,
        rank: Rank,
    ): Piece? {
        val index = indexOf(file, rank)
        return if (index == OFF_BOARD) null else squares[index]
    }

    /**
     * Sets the [Piece] at the given [File] and [Rank].
     */
    internal operator fun set(
        file: File,
        rank: Rank,
        piece: Piece?,
    ) {
        squares[indexOf(file, rank)] = piece
    }

    /**
     * Gets the [Piece] at the given [Square], or null if the square is empty.
     */
    operator fun get(square: Square): Piece? = get(square.file, square.rank)

    /**
     * Sets the [Piece] at the given [Square].
     */
    internal operator fun set(
        square: Square,
        piece: Piece?,
    ) {
        set(square.file, square.rank, piece)
    }

    /**
     * Gets the [Piece] at the square specified by algebraic notation.
     */
    operator fun get(notation: String): Piece? = get(getSquareAtNotation(notation))

    /**
     * Sets the [Piece] at the square specified by algebraic notation.
     */
    internal operator fun set(
        notation: String,
        piece: Piece?,
    ) {
        set(getSquareAtNotation(notation), piece)
    }

    /**
     * Returns the [Square] object corresponding to the given algebraic notation.
     * @throws IllegalArgumentException if the notation is invalid.
     */
    private fun getSquareAtNotation(notation: String): Square {
        require(notation.length == 2) { "Notation must be 2 characters (file and rank, e.g., 'e4')" }

        val fileChar = notation[0].lowercaseChar()
        val rankNum = notation[1].digitToInt()

        require(fileChar in 'a'..'h') { "File must be between 'a' and 'h'" }
        require(rankNum in 1..8) { "Rank must be between 1 and 8" }

        return Square(File(fileChar), Rank(rankNum))
    }

    /**
     * Applies a [Move] and returns a new [Board] with the move applied.
     */
    fun applyMove(move: Move): Board {
        val pieceToMove =
            this[move.from]
                ?: throw IllegalStateException("No piece at from square ${move.from} for move $move")
        val newBoard = copy()
        newBoard[move.from] = null
        newBoard[move.to] =
            if (move.promotionPieceType != null && pieceToMove.pieceType == PieceType.PAWN) {
                Piece(move.promotionPieceType, pieceToMove.color)
            } else {
                pieceToMove
            }

        when {
            move.isEnPassantCapture -> newBoard[Square(move.to.file, move.from.rank)] = null
            move.isCastlingKingside -> newBoard.moveRook(File('h'), File('f'), move.from.rank)
            move.isCastlingQueenside -> newBoard.moveRook(File('a'), File('d'), move.from.rank)
        }
        return newBoard
    }

    private fun moveRook(
        from: File,
        to: File,
        rank: Rank,
    ) {
        this[to, rank] = this[from, rank]
        this[from, rank] = null
    }

    /**
     * Returns a list of all pieces on the board, paired with their [Square], ordered from a1 to h8.
     */
    fun getAllPieces(): List<Pair<Piece, Square>> {
        val pieces = ArrayList<Pair<Piece, Square>>(MAX_PIECES)
        for (index in squares.indices) {
            squares[index]?.let { pieces.add(it to ALL_SQUARES[index]) }
        }
        return pieces
    }

    /**
     * Returns the [Square] occupied by the king of the given [PieceColor], or null if not found.
     */
    internal fun getKingSquare(color: PieceColor): Square? {
        val index = squares.indexOfFirst { it?.color == color && it.pieceType == PieceType.KING }
        return if (index == OFF_BOARD) null else ALL_SQUARES[index]
    }

    /**
     * Returns an independent copy of the [Board].
     */
    fun copy(): Board = Board(squares.copyOf())

    /**
     * Returns a [String] representation of the [Board]
     */
    override fun toString(): String =
        (8 downTo 1).joinToString("\n") { rankNum ->
            ('a'..'h').joinToString(" ") { fileChar ->
                this[File(fileChar), Rank(rankNum)]?.toString() ?: "."
            }
        }

    companion object {
        private const val BOARD_SIZE = 8
        private const val SQUARE_COUNT = BOARD_SIZE * BOARD_SIZE
        private const val MAX_PIECES = 32
        private const val OFF_BOARD = -1

        private val ALL_SQUARES =
            Array(SQUARE_COUNT) { index ->
                Square(File('a' + index % BOARD_SIZE), Rank(index / BOARD_SIZE + 1))
            }

        private val BACK_RANK =
            listOf(
                PieceType.ROOK,
                PieceType.KNIGHT,
                PieceType.BISHOP,
                PieceType.QUEEN,
                PieceType.KING,
                PieceType.BISHOP,
                PieceType.KNIGHT,
                PieceType.ROOK,
            )

        private fun indexOf(
            file: File,
            rank: Rank,
        ): Int {
            val fileIndex = file.toArrayIndex()
            val rankIndex = rank.toArrayIndex()
            val onBoard = fileIndex in 0 until BOARD_SIZE && rankIndex in 0 until BOARD_SIZE
            return if (onBoard) rankIndex * BOARD_SIZE + fileIndex else OFF_BOARD
        }

        private fun toSquareArray(squaresMap: Map<Square, Piece?>): Array<Piece?> {
            val squares = arrayOfNulls<Piece>(SQUARE_COUNT)
            for ((square, piece) in squaresMap) {
                val index = indexOf(square.file, square.rank)
                if (index != OFF_BOARD) squares[index] = piece
            }
            return squares
        }

        /**
         * Returns a [Board] initialized to the standard chess starting position.
         */
        fun initialBoard(): Board {
            val squares = arrayOfNulls<Piece>(SQUARE_COUNT)
            for (file in 0 until BOARD_SIZE) {
                squares[file] = Piece(BACK_RANK[file], PieceColor.WHITE)
                squares[BOARD_SIZE + file] = Piece(PieceType.PAWN, PieceColor.WHITE)
                squares[SQUARE_COUNT - 2 * BOARD_SIZE + file] = Piece(PieceType.PAWN, PieceColor.BLACK)
                squares[SQUARE_COUNT - BOARD_SIZE + file] = Piece(BACK_RANK[file], PieceColor.BLACK)
            }
            return Board(squares)
        }
    }
}
