package edu.sfsu.csc413.chess.engine;

import java.util.ArrayList;
import java.util.List;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.King;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Pawn;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Rook;

/** Generates the moves a side may play in a given position. */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Every move the current player may legally play, including moves whose
     * availability depends on the game's history (castling and en passant).
     */
    public static List<Move> legalMoves(Game game) {
        Board board = game.board();
        Color color = game.sideToMove();
        List<Move> moves = pseudoLegalMoves(board, color);
        moves.addAll(enPassantMoves(game));
        moves.addAll(castlingMoves(game));
        return filterLegalMoves(board, color, moves);
    }

    /**
     * The board-only entry point retained for earlier tests and callers. It
     * cannot offer historical moves because a Board alone has no game state.
     */
    public static List<Move> legalMoves(Board board, Color color) {
        return filterLegalMoves(board, color, pseudoLegalMoves(board, color));
    }

    /** Filters pseudo-legal moves by applying each move and checking king safety. */
    private static List<Move> filterLegalMoves(Board board, Color color, List<Move> candidates) {
        List<Move> legal = new ArrayList<>();
        for (Move move : candidates) {
            board.apply(move);
            boolean leavesKingInCheck = isInCheck(board, color);
            board.undo(move);
            if (!leavesKingInCheck) {
                legal.add(move);
            }
        }
        return legal;
    }

    /** Every geometrically possible move for {@code color}, king safety aside. */
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        List<Move> moves = new ArrayList<>();
        for (Position from : board.positionsOf(color)) {
            moves.addAll(board.pieceAt(from).pseudoLegalMoves(board, from));
        }
        return moves;
    }

    /** Adds an en-passant capture only when the FEN/game target permits it now. */
    private static List<Move> enPassantMoves(Game game) {
        List<Move> moves = new ArrayList<>();
        Position target = game.enPassantTarget();
        if (target == null || !game.board().isEmpty(target)) {
            return moves;
        }

        Board board = game.board();
        Color movingColor = game.sideToMove();
        int direction = movingColor.pawnDirection();
        Position capturedSquare = target.offsetOrNull(0, -direction);
        if (capturedSquare == null) {
            return moves;
        }
        Piece captured = board.pieceAt(capturedSquare);
        if (captured == null || captured.type() != PieceType.PAWN
                || captured.color() != movingColor.opposite()) {
            return moves;
        }

        for (int fileDelta : new int[] {-1, 1}) {
            Position from = capturedSquare.offsetOrNull(fileDelta, 0);
            if (from == null) {
                continue;
            }
            Piece pawn = board.pieceAt(from);
            if (pawn instanceof Pawn && pawn.color() == movingColor) {
                moves.add(Move.enPassantCapture(from, target, pawn, captured));
            }
        }
        return moves;
    }

    /** Adds castles whose rights, path, rook, and king-safety conditions hold. */
    private static List<Move> castlingMoves(Game game) {
        List<Move> moves = new ArrayList<>();
        Board board = game.board();
        Color color = game.sideToMove();
        int rank = color == Color.WHITE ? 0 : 7;
        int kingSideRight = color == Color.WHITE
                ? Game.WHITE_KING_SIDE : Game.BLACK_KING_SIDE;
        int queenSideRight = color == Color.WHITE
                ? Game.WHITE_QUEEN_SIDE : Game.BLACK_QUEEN_SIDE;
        Position kingFrom = new Position(4, rank);
        Piece king = board.pieceAt(kingFrom);

        if (!(king instanceof King) || king.color() != color
                || isAttacked(board, kingFrom, color.opposite())) {
            return moves;
        }

        if (game.hasCastlingRight(kingSideRight)
                && board.pieceAt(new Position(7, rank)) instanceof Rook rook
                && rook.color() == color
                && board.isEmpty(new Position(5, rank))
                && board.isEmpty(new Position(6, rank))
                && kingCanSafelyCross(board, kingFrom, new Position(5, rank), king,
                                      color.opposite())
                && kingCanSafelyCross(board, kingFrom, new Position(6, rank), king,
                                      color.opposite())) {
            moves.add(Move.castle(kingFrom, new Position(6, rank), king));
        }

        if (game.hasCastlingRight(queenSideRight)
                && board.pieceAt(new Position(0, rank)) instanceof Rook rook
                && rook.color() == color
                && board.isEmpty(new Position(1, rank))
                && board.isEmpty(new Position(2, rank))
                && board.isEmpty(new Position(3, rank))
                && kingCanSafelyCross(board, kingFrom, new Position(3, rank), king,
                                      color.opposite())
                && kingCanSafelyCross(board, kingFrom, new Position(2, rank), king,
                                      color.opposite())) {
            moves.add(Move.castle(kingFrom, new Position(2, rank), king));
        }
        return moves;
    }

    /**
     * Tests a king square with the king temporarily moved there. Moving it
     * matters: otherwise the king on its starting square could hide a sliding
     * attack on the square it is about to cross.
     */
    private static boolean kingCanSafelyCross(Board board, Position from,
                                               Position to, Piece king,
                                               Color attacker) {
        board.place(from, null);
        board.place(to, king);
        boolean safe = !isAttacked(board, to, attacker);
        board.place(to, null);
        board.place(from, king);
        return safe;
    }

    /** True if the given color's king is currently attacked. */
    public static boolean isInCheck(Board board, Color color) {
        Position king = board.kingPosition(color);
        return king != null && isAttacked(board, king, color.opposite());
    }

    /** True if any piece of {@code attacker} attacks {@code target}. */
    public static boolean isAttacked(Board board, Position target, Color attacker) {
        for (Position from : board.positionsOf(attacker)) {
            if (board.pieceAt(from).attacks(board, from, target)) {
                return true;
            }
        }
        return false;
    }

    /** Board-only status API retained for existing tests. */
    public static GameStatus status(Board board, Color sideToMove) {
        if (isInCheck(board, sideToMove)) {
            return legalMoves(board, sideToMove).isEmpty()
                    ? GameStatus.CHECKMATE : GameStatus.CHECK;
        }
        return legalMoves(board, sideToMove).isEmpty()
                ? GameStatus.STALEMATE : GameStatus.IN_PROGRESS;
    }
}
