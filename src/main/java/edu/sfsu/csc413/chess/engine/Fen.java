package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

/** Loads a complete game position from Forsyth-Edwards Notation (FEN). */
public final class Fen {

    private Fen() {
    }

    /**
     * Loads the board, active color, castling rights, and en-passant target.
     * The halfmove clock and fullmove number are accepted but not tracked by
     * this milestone.
     *
     * @throws IllegalArgumentException if the FEN does not contain six valid fields
     */
    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }

        String[] fields = fen.trim().split("\\s+");
        if (fields.length != 6) {
            throw new IllegalArgumentException("FEN must contain six fields");
        }

        Board board = BoardFactory.fromFen(fields[0]);
        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException("Invalid FEN side to move: " + fields[1]);
        };
        int castlingRights = parseCastlingRights(fields[2]);
        Position enPassantTarget = parseEnPassantTarget(fields[3], sideToMove, board);

        // Fields five and six are intentionally ignored by M8. Check their
        // numeric form so malformed FEN is not silently accepted.
        try {
            if (Integer.parseInt(fields[4]) < 0 || Integer.parseInt(fields[5]) < 1) {
                throw new IllegalArgumentException("Invalid FEN move counters");
            }
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid FEN move counters", exception);
        }

        return new Game(board, sideToMove, castlingRights, enPassantTarget);
    }

    private static int parseCastlingRights(String field) {
        if (field.equals("-")) {
            return 0;
        }

        int rights = 0;
        for (char right : field.toCharArray()) {
            int bit = switch (right) {
                case 'K' -> Game.WHITE_KING_SIDE;
                case 'Q' -> Game.WHITE_QUEEN_SIDE;
                case 'k' -> Game.BLACK_KING_SIDE;
                case 'q' -> Game.BLACK_QUEEN_SIDE;
                default -> throw new IllegalArgumentException("Invalid FEN castling right: " + right);
            };
            if ((rights & bit) != 0) {
                throw new IllegalArgumentException("Duplicate FEN castling right: " + right);
            }
            rights |= bit;
        }
        return rights;
    }

    private static Position parseEnPassantTarget(String field, Color sideToMove, Board board) {
        if (field.equals("-")) {
            return null;
        }
        if (!field.matches("[a-h][36]")) {
            throw new IllegalArgumentException("Invalid FEN en-passant target: " + field);
        }

        Position target = Position.parse(field);
        int expectedRank = sideToMove == Color.WHITE ? 5 : 2;
        if (target.rank() != expectedRank || !board.isEmpty(target)) {
            throw new IllegalArgumentException("Inconsistent FEN en-passant target: " + field);
        }

        Position pawnSquare = target.offsetOrNull(0, -sideToMove.pawnDirection());
        Piece pawn = pawnSquare == null ? null : board.pieceAt(pawnSquare);
        if (pawn == null || pawn.type() != PieceType.PAWN
                || pawn.color() != sideToMove.opposite()) {
            throw new IllegalArgumentException("FEN en-passant target has no pawn to capture: " + field);
        }
        return target;
    }
}
