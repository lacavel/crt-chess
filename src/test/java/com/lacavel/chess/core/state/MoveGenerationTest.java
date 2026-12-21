package com.lacavel.chess.core.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import com.lacavel.chess.core.ChessPiece;
import java.awt.Point;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

class MoveGenerationTest {

  private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -";
  private static final String KIWIPETE =
      "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq -";
  private static final String ENDGAME = "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - -";

  @TestFactory
  Stream<DynamicTest> perftWithMakeUnmakeMatchesReferenceCounts() {
    Object[][] cases = {
      {"START", 1, 20L},
      {"START", 2, 400L},
      {"START", 3, 8902L},
      {"START", 4, 197281L},
      {"KIWIPETE", 1, 48L},
      {"KIWIPETE", 2, 2039L},
      {"KIWIPETE", 3, 97862L},
      {"ENDGAME", 1, 14L},
      {"ENDGAME", 2, 191L},
      {"ENDGAME", 3, 2812L},
      {"ENDGAME", 4, 43238L}
    };
    return Stream.of(cases)
        .map(c ->
            dynamicTest(
                c[0] + " depth " + c[1],
                () ->
                    assertEquals(
                        (long) c[2],
                        perftMakeUnmake(Positions.fromFen(fen((String) c[0])), (int) c[1]))));
  }

  @TestFactory
  Stream<DynamicTest> perftWithMovePieceMatchesReferenceCounts() {
    Object[][] cases = {{"START", 3, 8902L}, {"KIWIPETE", 2, 2039L}, {"ENDGAME", 3, 2812L}};
    return Stream.of(cases)
        .map(c ->
            dynamicTest(
                c[0] + " depth " + c[1],
                () ->
                    assertEquals(
                        (long) c[2],
                        perftMovePiece(Positions.fromFen(fen((String) c[0])), (int) c[1]))));
  }

  @TestFactory
  Stream<DynamicTest> makeUnmakeRestoresPositionExactly() {
    return Stream.of("START", "KIWIPETE", "ENDGAME")
        .map(name ->
            dynamicTest(
                name,
                () -> {
                  GameState state = Positions.fromFen(fen(name));
                  String before = snapshot(state);
                  perftMakeUnmake(state, 3);
                  assertEquals(before, snapshot(state));
                }));
  }

  private static String fen(String name) {
    return switch (name) {
      case "START" -> START;
      case "KIWIPETE" -> KIWIPETE;
      case "ENDGAME" -> ENDGAME;
      default -> throw new IllegalArgumentException(name);
    };
  }

  static long perftMakeUnmake(GameState state, int depth) {
    if (depth == 0) return 1;
    long nodes = 0;
    for (int f = 0; f < 8; f++) {
      for (int r = 0; r < 8; r++) {
        ChessPiece piece = state.getPieceAt(f, r);
        if (piece == null || piece.isWhite() != state.isWhiteToMove()) continue;
        for (Point to : state.getLegalMovesForPiece(f, r)) {
          MoveUndo undo = state.makeMove(f, r, to.x, to.y);
          nodes += perftMakeUnmake(state, depth - 1);
          state.unmakeMove(undo);
        }
      }
    }
    return nodes;
  }

  private static long perftMovePiece(GameState state, int depth) {
    if (depth == 0) return 1;
    long nodes = 0;
    for (int f = 0; f < 8; f++) {
      for (int r = 0; r < 8; r++) {
        ChessPiece piece = state.getPieceAt(f, r);
        if (piece == null || piece.isWhite() != state.isWhiteToMove()) continue;
        for (Point to : state.getLegalMovesForPiece(f, r)) {
          GameState child = state.copy();
          if (child.movePiece(f, r, to.x, to.y) == GameState.MoveResult.PROMOTION_REQUIRED)
            child.promotePawn(to.x, to.y, ChessPiece.PieceType.QUEEN);
          nodes += perftMovePiece(child, depth - 1);
        }
      }
    }
    return nodes;
  }

  static String snapshot(GameState state) {
    StringBuilder sb = new StringBuilder();
    for (int f = 0; f < 8; f++) {
      for (int r = 0; r < 8; r++) {
        ChessPiece p = state.getPieceAt(f, r);
        if (p == null) {
          sb.append('.');
        } else {
          sb.append(p.isWhite() ? 'w' : 'b')
              .append(p.getPieceType().name().charAt(0))
              .append(p.hasMoved() ? 'm' : 'u')
              .append(p.getFile())
              .append(p.getRank());
        }
        sb.append(',');
      }
    }
    sb.append(state.isWhiteToMove())
        .append(state.getEnPassantTargetSquare())
        .append(state.findKing(true))
        .append(state.findKing(false))
        .append(state.isWhiteKingInCheck())
        .append(state.isBlackKingInCheck());
    return sb.toString();
  }
}
