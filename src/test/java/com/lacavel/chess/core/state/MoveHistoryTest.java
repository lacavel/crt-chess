package com.lacavel.chess.core.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.lacavel.chess.core.ChessPiece;
import com.lacavel.chess.core.ChessPiece.PieceType;
import com.lacavel.chess.core.moves.Move;
import org.junit.jupiter.api.Test;

class MoveHistoryTest {

  @Test
  void newGameHasNoLastMove() {
    assertNull(new GameState().getLastMove());
  }

  @Test
  void quietMoveIsRecorded() {
    GameState state = new GameState();
    Positions.play(state, "g1f3");
    Move last = state.getLastMove();
    assertEquals(new Move(6, 0, 5, 2, last.piece(), null), last);
    assertEquals(PieceType.KNIGHT, last.piece().getPieceType());
  }

  @Test
  void normalCaptureRecordsCapturedPiece() {
    GameState state = new GameState();
    Positions.play(state, "e2e4", "d7d5");
    ChessPiece blackPawn = state.getPieceAt(3, 4);
    Positions.play(state, "e4d5");
    Move last = state.getLastMove();
    assertEquals(4, last.fromFile());
    assertEquals(3, last.fromRank());
    assertEquals(3, last.toFile());
    assertEquals(4, last.toRank());
    assertSame(blackPawn, last.capturedPiece());
  }

  @Test
  void enPassantCaptureIsRecordedWithCapturedPawn() {
    GameState state = new GameState();
    Positions.play(state, "e2e4", "a7a6", "e4e5", "d7d5");
    ChessPiece whitePawn = state.getPieceAt(4, 4);
    ChessPiece blackPawn = state.getPieceAt(3, 4);

    Positions.play(state, "e5d6");

    Move last = state.getLastMove();
    assertEquals(new Move(4, 4, 3, 5, whitePawn, blackPawn), last);
    assertFalse(last.capturedPiece().isWhite());
    assertNull(state.getPieceAt(3, 4));
  }

  @Test
  void enPassantForBlackIsRecordedWithCapturedPawn() {
    GameState state = new GameState();
    Positions.play(state, "a2a3", "e7e5", "a3a4", "e5e4", "d2d4");
    ChessPiece blackPawn = state.getPieceAt(4, 3);
    ChessPiece whitePawn = state.getPieceAt(3, 3);

    Positions.play(state, "e4d3");

    assertEquals(new Move(4, 3, 3, 2, blackPawn, whitePawn), state.getLastMove());
    assertNull(state.getPieceAt(3, 3));
  }

  @Test
  void resetClearsHistory() {
    GameState state = new GameState();
    Positions.play(state, "e2e4");
    state.reset();
    assertNull(state.getLastMove());
  }
}
