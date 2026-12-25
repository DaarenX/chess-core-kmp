# Changelog

## [Unreleased]
### Changed
- Build: publish from a Linux runner, because macOS runners were unavailable, and allow starting it by hand for an existing tag.

## [1.1.0] - 2026-12-25
### Added
- `ChessGame.fromHistory(startFen, movesUci)` rebuilds a game from its start position and UCI moves.
- `ChessGame.getCheckedKingSquare()` returns the side to move's king square when it is in check.
- `ChessGame.getCapturedPieces()` returns captured pieces, handling promotions, en passant and custom start positions.

### Changed
- Much faster replay, UCI moves, game results and PGN export: `Board` is array-backed, UCI and SAN only generate the moves they need, and result checks stop at the first legal move.
- `Board(squaresMap)` now copies the map instead of keeping a reference to it.
- Build: add the foojay toolchain resolver so Gradle can download a missing JDK.

### Fixed
- Checkmate and stalemate now take precedence over the fifty-move rule, so a mate on the 100th halfmove is a win and renders with `#` in SAN.
- Threefold repetition ignores en passant squares with no legal capture, so repeated positions after a double pawn push are detected.
- `Move.toUci()` and `Move.toString()` now encode knight promotions as `n` instead of the invalid `k`.
- `Move.fromUci()` and `ChessGame.makeUciMove()` reject malformed UCI, including invalid or uppercase promotion letters, instead of throwing or ignoring the suffix.
- `getPgn()`, `undo()`, `redo()` and `goToMoveIndex()` now start from the position set by `loadFen()` or `loadPgn()` instead of the standard start position.
- `undo()` and `redo()` keep the start position in the repetition history.

## [1.0.0] - 2026-10-24
### Changed
- Forked from `io.github.alluhemanth:chess-core` (archived upstream); now published as `xyz.daaren:chess-core`.
- Faster move generation and perft test.
