package com.lacavel.chess.computer.uci;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lacavel.chess.core.state.GameState;
import com.lacavel.chess.core.state.Positions;
import org.junit.jupiter.api.Test;

class FenBuilderTest {

  @Test
  void startPosition() {
    assertEquals(
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        FenBuilder.build(new GameState()));
  }

  @Test
  void doublePawnPushSetsEnPassantSquare() {
    GameState state = new GameState();
    Positions.play(state, "e2e4");
    assertEquals(
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1", FenBuilder.build(state));
  }

  @Test
  void movedKingAndRookLoseCastlingRights() {
    GameState state = new GameState();
    Positions.play(state, "h2h4", "a7a5", "h1h3", "a8a6", "h3h1", "e7e6", "e2e3", "e8e7");
    assertEquals(
        "1nbq1bnr/1pppkppp/r3p3/p7/7P/4P3/PPPP1PP1/RNBQKBNR w Q - 0 1", FenBuilder.build(state));
  }

  @Test
  void roundTripsTestPositions() {
    String fen = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq -";
    assertEquals(fen + " 0 1", FenBuilder.build(Positions.fromFen(fen)));
  }
}
