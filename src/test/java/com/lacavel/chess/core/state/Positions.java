package com.lacavel.chess.core.state;

import com.lacavel.chess.core.ChessPiece;
import com.lacavel.chess.core.ChessPiece.PieceType;
import java.awt.Point;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class Positions {

  private Positions() {}

  public static GameState fromFen(String fen) {
    String[] parts = fen.trim().split("\\s+");
    GameState state = new GameState();
    ChessPiece[][] pieces = state.getPieces();
    for (int f = 0; f < 8; f++) for (int r = 0; r < 8; r++) pieces[f][r] = null;
    state.getCapturedPieces().clear();

    String[] rows = parts[0].split("/");
    for (int i = 0; i < 8; i++) {
      int rank = 7 - i;
      int file = 0;
      for (char c : rows[i].toCharArray()) {
        if (Character.isDigit(c)) {
          file += c - '0';
          continue;
        }
        ChessPiece piece = new ChessPiece(Character.isUpperCase(c), typeOf(c), file, rank);
        if (!isOnStartSquare(piece, file, rank)) piece.markAsMoved();
        pieces[file][rank] = piece;
        file++;
      }
    }

    String castling = parts.length > 2 ? parts[2] : "-";
    applyCastlingRights(pieces, castling);

    if (parts.length > 1 && parts[1].equals("b")) state.toggleTurn();

    Point enPassant = null;
    if (parts.length > 3 && !parts[3].equals("-"))
      enPassant = new Point(parts[3].charAt(0) - 'a', parts[3].charAt(1) - '1');
    context(state).setEnPassantTargetSquare(enPassant);

    invoke(state, "updateKingPositionCache");
    invoke(state, "updateCheckStatus");
    return state;
  }

  private static boolean isOnStartSquare(ChessPiece piece, int file, int rank) {
    return switch (piece.getPieceType()) {
      case PAWN -> rank == (piece.isWhite() ? 1 : 6);
      case KING, ROOK -> true;
      default -> false;
    };
  }

  private static void applyCastlingRights(ChessPiece[][] pieces, String castling) {
    boolean whiteKing = castling.contains("K"), whiteQueen = castling.contains("Q");
    boolean blackKing = castling.contains("k"), blackQueen = castling.contains("q");
    for (int f = 0; f < 8; f++) {
      for (int r = 0; r < 8; r++) {
        ChessPiece p = pieces[f][r];
        if (p == null) continue;
        if (p.getPieceType() == PieceType.KING) {
          boolean rights = p.isWhite() ? (whiteKing || whiteQueen) : (blackKing || blackQueen);
          int homeRank = p.isWhite() ? 0 : 7;
          if (!rights || f != 4 || r != homeRank) p.markAsMoved();
        } else if (p.getPieceType() == PieceType.ROOK) {
          int homeRank = p.isWhite() ? 0 : 7;
          boolean rights =
              r == homeRank
                  && ((f == 7 && (p.isWhite() ? whiteKing : blackKing))
                      || (f == 0 && (p.isWhite() ? whiteQueen : blackQueen)));
          if (!rights) p.markAsMoved();
        }
      }
    }
  }

  private static PieceType typeOf(char c) {
    return switch (Character.toLowerCase(c)) {
      case 'p' -> PieceType.PAWN;
      case 'n' -> PieceType.KNIGHT;
      case 'b' -> PieceType.BISHOP;
      case 'r' -> PieceType.ROOK;
      case 'q' -> PieceType.QUEEN;
      case 'k' -> PieceType.KING;
      default -> throw new IllegalArgumentException("Bad FEN piece: " + c);
    };
  }

  private static GameContext context(GameState state) {
    try {
      Field field = GameState.class.getDeclaredField("context");
      field.setAccessible(true);
      return (GameContext) field.get(state);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private static void invoke(GameState state, String method) {
    try {
      Method m = GameState.class.getDeclaredMethod(method);
      m.setAccessible(true);
      m.invoke(state);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  public static void play(GameState state, String... uciMoves) {
    for (String uci : uciMoves) {
      int ff = uci.charAt(0) - 'a', fr = uci.charAt(1) - '1';
      int tf = uci.charAt(2) - 'a', tr = uci.charAt(3) - '1';
      GameState.MoveResult result = state.movePiece(ff, fr, tf, tr);
      if (result == GameState.MoveResult.INVALID)
        throw new IllegalArgumentException("Illegal move in test setup: " + uci);
      if (result == GameState.MoveResult.PROMOTION_REQUIRED)
        state.promotePawn(tf, tr, PieceType.QUEEN);
    }
  }
}
