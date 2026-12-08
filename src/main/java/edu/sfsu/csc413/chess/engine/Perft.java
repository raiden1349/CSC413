package edu.sfsu.csc413.chess.engine;

import java.util.List;

import edu.sfsu.csc413.chess.model.Move;

/** Counts legal move paths from a position (performance test / move generator oracle). */
public final class Perft {

    private Perft() {
    }

    /**
     * Counts every sequence of exactly {@code depth} legal moves.
     *
     * <p>The game is walked using its normal play/undo operations. Each branch
     * is undone in a {@code finally} block, so the board, turn, move history,
     * castling rights, and en-passant target are restored even if recursion
     * fails. Copying the move list also avoids iterating a list while the game
     * position is changing.
     *
     * @return one at depth zero, otherwise the number of legal move paths
     * @throws IllegalArgumentException if depth is negative
     */
    public static long count(Game game, int depth) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null");
        }
        if (depth < 0) {
            throw new IllegalArgumentException("Perft depth cannot be negative");
        }
        if (depth == 0) {
            return 1;
        }

        long nodes = 0;
        List<Move> moves = List.copyOf(game.legalMoves());
        for (Move move : moves) {
            game.play(move);
            try {
                nodes += count(game, depth - 1);
            } finally {
                game.undoLastMove();
            }
        }
        return nodes;
    }
}
