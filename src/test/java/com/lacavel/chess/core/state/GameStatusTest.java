package com.lacavel.chess.core.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import com.lacavel.chess.core.state.GameState.GameStatus;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

class GameStatusTest {

  @Test
  void startPositionIsInProgress() {
    assertEquals(GameStatus.IN_PROGRESS, new GameState().getGameStatus());
  }

  @Test
  void foolsMateIsCheckmateForBlack() {
    GameState state = new GameState();
    Positions.play(state, "f2f3", "e7e5", "g2g4", "d8h4");
    assertEquals(GameStatus.CHECKMATE_BLACK_WINS, state.getGameStatus());
  }

  @Test
  void backRankMateIsCheckmateForWhite() {
    GameState state = Positions.fromFen("6k1/5ppp/8/8/8/8/8/R5K1 w - -");
    Positions.play(state, "a1a8");
    assertEquals(GameStatus.CHECKMATE_WHITE_WINS, state.getGameStatus());
  }

  @Test
  void stalemateIsDetected() {
    GameState state = Positions.fromFen("k7/2Q5/1K6/8/8/8/8/8 b - -");
    assertEquals(GameStatus.STALEMATE, state.getGameStatus());
  }

  @TestFactory
  Stream<DynamicTest> insufficientMaterialIsDrawWhileMovesRemain() {
    return statusCases(
        GameStatus.DRAW_INSUFFICIENT_MATERIAL,
        new String[][] {
          {"king vs king", "4k3/8/8/8/8/8/8/4K3 w - -"},
          {"king and bishop vs king", "4k3/8/8/8/8/8/8/2B1K3 w - -"},
          {"king and knight vs king", "4k3/8/8/8/8/8/8/1N2K3 b - -"},
          {"same colour bishops", "2b1k3/8/8/8/8/8/8/3BK3 w - -"}
        });
  }

  @TestFactory
  Stream<DynamicTest> sufficientMaterialIsInProgress() {
    return statusCases(
        GameStatus.IN_PROGRESS,
        new String[][] {
          {"king and rook vs king", "4k3/8/8/8/8/8/8/R3K3 w - -"},
          {"king and pawn vs king", "4k3/8/8/8/8/8/4P3/4K3 w - -"},
          {"opposite colour bishops", "3bk3/8/8/8/8/8/8/3BK3 w - -"}
        });
  }

  private static Stream<DynamicTest> statusCases(GameStatus expected, String[][] cases) {
    return Stream.of(cases)
        .map(c ->
            dynamicTest(
                c[0], () -> assertEquals(expected, Positions.fromFen(c[1]).getGameStatus())));
  }
}
