package edu.sfsu.csc413.chess.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/** Published perft counts for the M8 positions, plus the restoration contract. */
class PerftTest {

    @ParameterizedTest(name = "{0} at depth {1} has {2} nodes")
    @CsvSource({
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1, 1, 20",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1, 2, 400",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1, 3, 8902",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1, 4, 197281",
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1, 1, 48",
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1, 2, 2039",
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1, 3, 97862",
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1, 1, 14",
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1, 2, 191",
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1, 3, 2812",
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1, 4, 43238"
    })
    @DisplayName("matches the published M8 perft counts")
    void matchesPublishedCounts(String fen, int depth, long expected) {
        assertEquals(expected, Perft.count(Fen.load(fen), depth));
    }

    @Test
    @DisplayName("perft restores the complete loaded game state")
    void restoresGameAfterCounting() {
        Game game = Fen.load("r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 1");
        String boardBefore = game.board().toString();
        Color sideBefore = game.sideToMove();
        var historyBefore = game.history();
        Position targetBefore = game.enPassantTarget();

        assertTrue(game.findLegalMove("e5d6").isPresent());
        assertTrue(game.findLegalMove("e1g1").isPresent());
        assertTrue(game.findLegalMove("e1c1").isPresent());

        Perft.count(game, 2);

        assertEquals(boardBefore, game.board().toString());
        assertEquals(sideBefore, game.sideToMove());
        assertEquals(historyBefore, game.history());
        assertEquals(targetBefore, game.enPassantTarget());
        assertEquals(0, game.history().size());
        assertTrue(game.findLegalMove("e5d6").isPresent());
        assertTrue(game.findLegalMove("e1g1").isPresent());
        assertTrue(game.findLegalMove("e1c1").isPresent());
    }
    @Test
    @DisplayName("perft also restores a game that already has move history")
    void restoresExistingHistory() {
        Game game = new Game();
        game.play(game.findLegalMove("e2e4").orElseThrow());
        game.play(game.findLegalMove("e7e5").orElseThrow());

        String boardBefore = game.board().toString();
        Color sideBefore = game.sideToMove();
        var historyBefore = game.history();
        Position targetBefore = game.enPassantTarget();

        Perft.count(game, 2);

        assertEquals(boardBefore, game.board().toString());
        assertEquals(sideBefore, game.sideToMove());
        assertEquals(historyBefore, game.history());
        assertEquals(targetBefore, game.enPassantTarget());
        assertEquals(2, game.history().size());
    }

}
