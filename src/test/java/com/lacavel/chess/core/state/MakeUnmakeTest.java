package com.lacavel.chess.core.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lacavel.chess.core.ChessPiece;
import com.lacavel.chess.core.ChessPiece.PieceType;
import java.awt.Point;
import org.junit.jupiter.api.Test;

class MakeUnmakeTest {

  @Test
  void promotionCreatesQueenAndUnmakeRestoresPawn() {
    GameState state = Positions.fromFen("8/P6k/8/8/8/8/8/K7 w - -");
    String before = MoveGenerationTest.snapshot(state);

    MoveUndo undo = state.makeMove(0, 6, 0, 7);
    assertEquals(PieceType.QUEEN, state.getPieceAt(0, 7).getPieceType());
    assertTrue(state.getPieceAt(0, 7).isWhite());

    state.unmakeMove(undo);
    assertEquals(PieceType.PAWN, state.getPieceAt(0, 6).getPieceType());
    assertNull(state.getPieceAt(0, 7));
    assertEquals(before, MoveGenerationTest.snapshot(state));
  }

  @Test
  void captureWithPromotionUnmakeRestoresCapturedPiece() {
    GameState state = Positions.fromFen("1r5k/P7/8/8/8/8/8/K7 w - -");
    String before = MoveGenerationTest.snapshot(state);

    MoveUndo undo = state.makeMove(0, 6, 1, 7);
    assertEquals(PieceType.QUEEN, state.getPieceAt(1, 7).getPieceType());

    state.unmakeMove(undo);
    assertEquals(before, MoveGenerationTest.snapshot(state));
  }

  @Test
  void castlingMovesRookAndUnmakeRestoresIt() {
    GameState state = Positions.fromFen("4k3/8/8/8/8/8/8/R3K2R w KQ -");
    String before = MoveGenerationTest.snapshot(state);

    MoveUndo undo = state.makeMove(4, 0, 6, 0);
    assertEquals(PieceType.KING, state.getPieceAt(6, 0).getPieceType());
    assertEquals(PieceType.ROOK, state.getPieceAt(5, 0).getPieceType());
    assertNull(state.getPieceAt(7, 0));
    assertEquals(new Point(6, 0), state.findKing(true));

    state.unmakeMove(undo);
    assertFalse(state.getPieceAt(7, 0).hasMoved());
    assertFalse(state.getPieceAt(4, 0).hasMoved());
    assertEquals(before, MoveGenerationTest.snapshot(state));
  }

  @Test
  void enPassantRemovesPawnAndUnmakeRestoresIt() {
    GameState state = Positions.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6");
    String before = MoveGenerationTest.snapshot(state);

    MoveUndo undo = state.makeMove(4, 4, 3, 5);
    assertNull(state.getPieceAt(3, 4));
    assertEquals(PieceType.PAWN, state.getPieceAt(3, 5).getPieceType());

    state.unmakeMove(undo);
    ChessPiece restored = state.getPieceAt(3, 4);
    assertEquals(PieceType.PAWN, restored.getPieceType());
    assertFalse(restored.isWhite());
    assertEquals(before, MoveGenerationTest.snapshot(state));
  }

  @Test
  void makeMoveUpdatesCheckFlags() {
    GameState state = Positions.fromFen("4k3/8/8/8/8/8/8/R3K3 w - -");
    MoveUndo undo = state.makeMove(0, 0, 0, 7);
    assertTrue(state.isBlackKingInCheck());
    assertTrue(state.isCheck());

    state.unmakeMove(undo);
    assertFalse(state.isBlackKingInCheck());
  }
}
