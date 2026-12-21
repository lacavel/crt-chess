package com.lacavel.chess.computer.minimax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lacavel.chess.core.state.GameState;
import com.lacavel.chess.core.state.GameState.GameStatus;
import com.lacavel.chess.core.state.Positions;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

class MinimaxAITest {

  private static final String WHITE_MATE_OR_STALEMATE = "k7/8/1K6/8/8/8/8/2Q5 w - -";
  private static final String BLACK_MATE_IN_ONE = "2q5/8/8/8/8/1k6/8/K7 b - -";

  @RepeatedTest(5)
  void easyWhitePlaysMateInOneInsteadOfStalemate() {
    GameState state = Positions.fromFen(WHITE_MATE_OR_STALEMATE);
    assertTrue(MinimaxAI.easy(true).makeMove(state));
    assertEquals(GameStatus.CHECKMATE_WHITE_WINS, state.getGameStatus());
  }

  @RepeatedTest(5)
  void easyBlackPlaysMateInOne() {
    GameState state = Positions.fromFen(BLACK_MATE_IN_ONE);
    assertTrue(MinimaxAI.easy(false).makeMove(state));
    assertEquals(GameStatus.CHECKMATE_BLACK_WINS, state.getGameStatus());
  }

  @RepeatedTest(2)
  void hardPlaysFastestMate() {
    GameState state = Positions.fromFen(WHITE_MATE_OR_STALEMATE);
    assertTrue(MinimaxAI.hard(true).makeMove(state));
    assertEquals(GameStatus.CHECKMATE_WHITE_WINS, state.getGameStatus());
  }

  @Test
  void refusesToMoveOnOpponentsTurn() {
    GameState state = new GameState();
    assertFalse(MinimaxAI.easy(false).makeMove(state));
    assertTrue(state.isWhiteToMove());
  }

  @Test
  void searchDoesNotModifyTheRealPositionBeyondItsMove() {
    GameState state = new GameState();
    assertTrue(MinimaxAI.easy(true).makeMove(state));
    assertFalse(state.isWhiteToMove());
    assertEquals(GameStatus.IN_PROGRESS, state.getGameStatus());
    int white = 0, black = 0;
    for (int f = 0; f < 8; f++) {
      for (int r = 0; r < 8; r++) {
        var p = state.getPieceAt(f, r);
        if (p != null && p.isWhite()) white++;
        if (p != null && !p.isWhite()) black++;
      }
    }
    assertEquals(16, white);
    assertEquals(16, black);
  }

  @Test
  void easyVersusEasyPlaysLegalGame() {
    GameState state = new GameState();
    for (int ply = 0; ply < 40 && state.getGameStatus() == GameStatus.IN_PROGRESS; ply++) {
      boolean white = state.isWhiteToMove();
      assertTrue(MinimaxAI.easy(white).makeMove(state), "AI failed to move at ply " + ply);
      assertEquals(!white, state.isWhiteToMove());
    }
  }
}
