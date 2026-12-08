package edu.sfsu.csc413.chess.model;

/**
 * A single move: which piece went where, and what happened as a result.
 *
 * <p>A move records enough information to be undone. The special-move flags
 * distinguish en passant (where the captured pawn is not on {@code to}) and
 * castling (where a rook moves as well as the king). The five-argument
 * constructor is retained for the ordinary moves used by earlier milestones.
 *
 * @param from       the square the piece left
 * @param to         the square the piece arrived on
 * @param moved      the piece that moved
 * @param captured   the piece removed by this move, or null for a quiet move
 * @param promotesTo the type a pawn became, or null if this is not a promotion
 * @param enPassant  whether this is an en-passant capture
 * @param castle     whether this is a castling move
 */
public record Move(Position from, Position to, Piece moved, Piece captured,
                   PieceType promotesTo, boolean enPassant, boolean castle) {

    /** Keeps the original constructor available to existing code and tests. */
    public Move(Position from, Position to, Piece moved, Piece captured,
                PieceType promotesTo) {
        this(from, to, moved, captured, promotesTo, false, false);
    }

    /** A move to an empty square. */
    public static Move quiet(Position from, Position to, Piece moved) {
        return new Move(from, to, moved, null, null);
    }

    /** A move that removes an enemy piece from the destination square. */
    public static Move capture(Position from, Position to, Piece moved, Piece captured) {
        return new Move(from, to, moved, captured, null);
    }

    /** A pawn reaching the far rank and becoming {@code promotesTo}. */
    public static Move promotion(Position from, Position to, Piece moved,
                                 Piece captured, PieceType promotesTo) {
        return new Move(from, to, moved, captured, promotesTo);
    }

    /** An en-passant capture; {@code captured} is beside, not on, {@code to}. */
    public static Move enPassantCapture(Position from, Position to,
                                        Piece moved, Piece captured) {
        return new Move(from, to, moved, captured, null, true, false);
    }

    /** A castle written as the king's two-square move. */
    public static Move castle(Position from, Position to, Piece king) {
        return new Move(from, to, king, null, null, false, true);
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return promotesTo != null;
    }

    public boolean isEnPassant() {
        return enPassant;
    }

    public boolean isCastle() {
        return castle;
    }

    /** Long algebraic notation, e.g. {@code e2e4}, {@code e5d6}, or {@code e1g1}. */
    @Override
    public String toString() {
        if (isPromotion()) {
            return from.toString() + to.toString()
                    + String.valueOf(promotesTo.symbol()).toLowerCase();
        }
        return from.toString() + to.toString();
    }
}
