package edu.sfsu.csc413.chess.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} owns the board, move history, side to move, and the small
 * amount of historical state required by castling and en passant.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    private Color sideToMove;

    // Four FEN castling-right bits. A right is removed permanently when its
    // king or rook moves, or when that rook is captured on its home square.
    static final int WHITE_KING_SIDE = 1;
    static final int WHITE_QUEEN_SIDE = 1 << 1;
    static final int BLACK_KING_SIDE = 1 << 2;
    static final int BLACK_QUEEN_SIDE = 1 << 3;
    static final int ALL_CASTLING_RIGHTS = WHITE_KING_SIDE | WHITE_QUEEN_SIDE
            | BLACK_KING_SIDE | BLACK_QUEEN_SIDE;

    private record RuleState(int castlingRights, Position enPassantTarget) {}

    private RuleState ruleState;
    private final List<RuleState> previousRuleStates = new ArrayList<>();

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE, ALL_CASTLING_RIGHTS, null);
    }

    /**
     * Starts a game from a given position — used by tests and FEN loading.
     */
    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, 0, null);
    }

    /** Starts from a complete FEN position, including its rule history fields. */
    Game(Board board, Color sideToMove, int castlingRights, Position enPassantTarget) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.ruleState = new RuleState(castlingRights, enPassantTarget);
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    /** The square a pawn just crossed, available for en passant this turn. */
    public Position enPassantTarget() {
        return ruleState.enPassantTarget();
    }

    boolean hasCastlingRight(int right) {
        return (ruleState.castlingRights() & right) != 0;
    }

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Every move the side to move may play right now, including special moves
     * whose availability depends on the game's history.
     */
    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(this);
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move moves: this.legalMoves()){
            if (moves.toString().equals(notation)){
                return Optional.of(moves);
            }
        }
        return Optional.empty();
        /*throw new UnsupportedOperationException("M3: implement Game.findLegalMove");*/
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
        if(!legalMoves().contains(move)){
            throw new IllegalArgumentException("Not a legal move: "+ move);
        }

        previousRuleStates.add(ruleState);
        board.apply(move);
        history.add(move);
        updateRuleState(move);
        sideToMove = sideToMove.opposite();
    }

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */
    public Optional<Move> undoLastMove() {
        if (!history.isEmpty()){
            Optional<Move> lastMove = Optional.of(history.get(history.size()-1));
            board.undo(history.get(history.size()-1));
            history.remove(history.size()-1);
            sideToMove = sideToMove.opposite();
            ruleState = previousRuleStates.remove(previousRuleStates.size() - 1);
            return lastMove;
            
        }
        return Optional.empty();
    }

    public GameStatus status(){
        boolean inCheck = MoveGenerator.isInCheck(board, sideToMove);
        if (inCheck) {
            return legalMoves().isEmpty() ? GameStatus.CHECKMATE : GameStatus.CHECK;
        }
        return legalMoves().isEmpty() ? GameStatus.STALEMATE : GameStatus.IN_PROGRESS;
    }

    /** Updates the historical rights that cannot be reconstructed from a board. */
    private void updateRuleState(Move move) {
        int rights = ruleState.castlingRights();
        Color movedColor = move.moved().color();

        if (move.moved().type() == PieceType.KING) {
            rights &= movedColor == Color.WHITE
                    ? ~(WHITE_KING_SIDE | WHITE_QUEEN_SIDE)
                    : ~(BLACK_KING_SIDE | BLACK_QUEEN_SIDE);
        }
        if (move.moved().type() == PieceType.ROOK) {
            rights &= ~rookRight(move.from(), movedColor);
        }
        if (move.captured() != null
                && move.captured().type() == PieceType.ROOK) {
            rights &= ~rookRight(move.to(), move.captured().color());
        }

        Position enPassantTarget = null;
        if (move.moved().type() == PieceType.PAWN
                && Math.abs(move.to().rank() - move.from().rank()) == 2) {
            enPassantTarget = new Position(move.from().file(),
                    (move.from().rank() + move.to().rank()) / 2);
        }
        ruleState = new RuleState(rights, enPassantTarget);
    }

    /** Returns the castling-right bit associated with a rook's original square. */
    private static int rookRight(Position square, Color color) {
        if (color == Color.WHITE && square.rank() == 0 && square.file() == 7) return WHITE_KING_SIDE;
        if (color == Color.WHITE && square.rank() == 0 && square.file() == 0) return WHITE_QUEEN_SIDE;
        if (color == Color.BLACK && square.rank() == 7 && square.file() == 7) return BLACK_KING_SIDE;
        if (color == Color.BLACK && square.rank() == 7 && square.file() == 0) return BLACK_QUEEN_SIDE;
        return 0;
    }

    public boolean isGameOver(){
        return (status().isGameOver());
    }
}

