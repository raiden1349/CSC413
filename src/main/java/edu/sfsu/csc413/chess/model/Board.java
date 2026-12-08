package edu.sfsu.csc413.chess.model;
import java.util.ArrayList;
import java.util.List;

public class Board {
    private final Piece[][] squares = new Piece[Position.BOARD_SIZE][Position.BOARD_SIZE];

    public Piece pieceAt(Position position){
        return squares[position.file()][position.rank()];}

    public boolean isEmpty(Position position){
        return this.pieceAt(position)==null;
    }
    
    public void place(Position position, Piece piece){
        squares[position.file()][position.rank()] = piece;
        
    }
    public List<Position> positionsOf(Color color){
        List<Position> list = new ArrayList<>();
        for (int i = 0; i<Position.BOARD_SIZE; i++){
            for (int j = 0; j<Position.BOARD_SIZE; j++){
                if (squares[i][j] != null){
                    if(squares[i][j].color() == color){
                       list.add(new Position(i,j)); 
                    }
                    
                }
            }
        }
        return list;
    }


    @Override public String toString(){
        StringBuilder text = new StringBuilder("");
        int emptySquares = 0;
        for (int rank = Position.BOARD_SIZE - 1; rank>=0; rank --)
        {
            for (int file = 0; file<Position.BOARD_SIZE; file ++){
                if(squares[file][rank] == null){
                    emptySquares++;
                }
                else{
                    if (emptySquares==0)
                    {
                       text.append(squares[file][rank].symbol()); 
                    }
                    else{
                    text.append(emptySquares);
                    emptySquares = 0;
                    text.append(squares[file][rank].symbol()); 
                    }
                    
                }
            }
            if (emptySquares>0){
                text.append(emptySquares);
                emptySquares = 0;
            }
            if (rank >0) text.append('/');
        }
        return text.toString();
    }

    public void apply(Move move) {
        squares[move.from().file()][move.from().rank()] = null;

        if (move.isEnPassant()) {
            // The captured pawn is on the rank the moving pawn started from.
            squares[move.to().file()][move.from().rank()] = null;
        }

        if (move.isCastle()) {
            int rank = move.from().rank();
            boolean kingSide = move.to().file() > move.from().file();
            Position rookFrom = new Position(kingSide ? 7 : 0, rank);
            Position rookTo = new Position(kingSide ? 5 : 3, rank);
            squares[rookTo.file()][rookTo.rank()] = squares[rookFrom.file()][rookFrom.rank()];
            squares[rookFrom.file()][rookFrom.rank()] = null;
        }

        if (move.promotesTo() != null) {
            switch (move.promotesTo()) {
                case PieceType.QUEEN -> squares[move.to().file()][move.to().rank()] = new Queen(move.moved().color());
                case PieceType.BISHOP -> squares[move.to().file()][move.to().rank()] = new Bishop(move.moved().color());
                case PieceType.ROOK -> squares[move.to().file()][move.to().rank()] = new Rook(move.moved().color());
                case PieceType.KNIGHT -> squares[move.to().file()][move.to().rank()] = new Knight(move.moved().color());
                default -> throw new IllegalArgumentException("Invalid promotion type: " + move.promotesTo());
            }
        } else {
            squares[move.to().file()][move.to().rank()] = move.moved();
        }
    }

    public void undo(Move move) {
        if (move.isCastle()) {
            int rank = move.from().rank();
            boolean kingSide = move.to().file() > move.from().file();
            Position rookFrom = new Position(kingSide ? 7 : 0, rank);
            Position rookTo = new Position(kingSide ? 5 : 3, rank);
            squares[rookFrom.file()][rookFrom.rank()] = squares[rookTo.file()][rookTo.rank()];
            squares[rookTo.file()][rookTo.rank()] = null;
        }

        if (move.isEnPassant()) {
            squares[move.to().file()][move.to().rank()] = null;
            squares[move.from().file()][move.from().rank()] = move.moved();
            squares[move.to().file()][move.from().rank()] = move.captured();
        } else {
            squares[move.to().file()][move.to().rank()] = move.captured();
            squares[move.from().file()][move.from().rank()] = move.moved();
        }
    }

    /* Returns a Position object for where the king is on the board, based on the color. If there is no king, return a null object. */
    public Position kingPosition(Color color){
        List<Position> pieces = positionsOf(color);
        for (Position piece : pieces){
            if (Character.toUpperCase(pieceAt(piece).symbol()) == 'K'){
                return piece;
            }
        }
        return null;
    }

}
