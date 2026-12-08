package edu.sfsu.csc413.chess.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

class SpecialMovesTest {

    @Test
    @DisplayName("FEN loads the side to move and en-passant target")
    void fenLoadsHistoricalFields() {
        Game game = Fen.load(
                "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");

        assertEquals(Color.BLACK, game.sideToMove());
        assertEquals(Position.parse("e3"), game.enPassantTarget());
    }

    @Test
    @DisplayName("en passant captures the pawn beside the destination and undo restores it")
    void enPassantAndUndo() {
        Game game = Fen.load("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");
        String before = game.board().toString();

        assertTrue(game.findLegalMove("e5d6").isPresent());
        game.play(game.findLegalMove("e5d6").orElseThrow());
        assertNull(game.board().pieceAt(Position.parse("d5")));
        assertEquals(PieceType.PAWN, game.board().pieceAt(Position.parse("d6")).type());
        assertNull(game.enPassantTarget());

        game.undoLastMove();
        assertEquals(before, game.board().toString());
        assertEquals(Position.parse("d6"), game.enPassantTarget());
        assertEquals(Color.WHITE, game.sideToMove());
    }

    @Test
    @DisplayName("en passant expires when the player makes a different move")
    void enPassantExpires() {
        Game game = Fen.load("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");
        game.play(game.findLegalMove("e1f1").orElseThrow());
        assertNull(game.enPassantTarget());
    }

    @Test
    @DisplayName("castling moves the rook and undo restores the board and rights")
    void castleAndUndo() {
        Game game = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        String before = game.board().toString();

        assertTrue(game.findLegalMove("e1g1").isPresent());
        assertTrue(game.findLegalMove("e1c1").isPresent());
        game.play(game.findLegalMove("e1g1").orElseThrow());
        assertEquals(PieceType.KING, game.board().pieceAt(Position.parse("g1")).type());
        assertEquals(PieceType.ROOK, game.board().pieceAt(Position.parse("f1")).type());
        assertNull(game.board().pieceAt(Position.parse("h1")));
        assertTrue(game.findLegalMove("e8c8").isPresent());

        game.undoLastMove();
        assertEquals(before, game.board().toString());
        assertTrue(game.findLegalMove("e1g1").isPresent());
    }

    @Test
    @DisplayName("a king cannot castle through an attacked square")
    void cannotCastleThroughCheck() {
        Game game = Fen.load("4kr2/8/8/8/8/8/8/4K2R w K - 0 1");
        assertFalse(game.findLegalMove("e1g1").isPresent());
    }

    @Test
    @DisplayName("a rook cannot regain castling rights by returning to its home square")
    void movingRookRemovesRightPermanently() {
        Game game = Fen.load("4k3/8/8/8/8/8/8/4K2R w K - 0 1");
        game.play(game.findLegalMove("h1h2").orElseThrow());
        game.play(game.findLegalMove("e8e7").orElseThrow());
        game.play(game.findLegalMove("h2h1").orElseThrow());
        game.play(game.findLegalMove("e7e8").orElseThrow());

        assertFalse(game.findLegalMove("e1g1").isPresent());
    }

    @Test
    @DisplayName("capturing a rook on its home square removes that castling right")
    void capturingHomeRookRemovesRight() {
        Game game = Fen.load("4k3/8/8/8/8/8/6b1/4K2R b K - 0 1");
        assertTrue(game.findLegalMove("g2h1").isPresent());
        game.play(game.findLegalMove("g2h1").orElseThrow());

        assertFalse(game.findLegalMove("e1g1").isPresent());
        game.undoLastMove();
        game.play(game.findLegalMove("g2f3").orElseThrow());
        assertTrue(game.findLegalMove("e1g1").isPresent());
    }
}
