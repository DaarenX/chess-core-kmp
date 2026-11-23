# Changelog

## [Unreleased]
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
