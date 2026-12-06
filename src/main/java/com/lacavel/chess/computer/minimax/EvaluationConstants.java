package com.lacavel.chess.computer.minimax;

/** Class containing the evaluation constants. */
class EvaluationConstants {

  /** Bonus for putting the opponent king in check. */
  static final int CHECK_BONUS = 50;

  /** Penalty per king escape square the opponent has (encourages restricting the king). */
  static final int KING_ESCAPE_PENALTY = 15;

  /** Flat penalty for moving the king in the middlegame (discourages wandering king). */
  static final int KING_MOVE_PENALTY = 40;

  /** Penalty for moving the same piece two turns in a row without tactical justification. */
  static final int PIECE_REPEAT_PENALTY = 30;

  static final int[][] PAWN_TABLE = {
    {0, 0, 0, 0, 0, 0, 0, 0},
    {50, 50, 50, 50, 50, 50, 50, 50},
    {10, 10, 20, 30, 30, 20, 10, 10},
    {5, 5, 10, 25, 25, 10, 5, 5},
    {0, 0, 10, 40, 40, 10, 0, 0},
    {5, -5, -10, 20, 20, -10, -5, 5},
    {5, 10, 10, -20, -20, 10, 10, 5},
    {0, 0, 0, 0, 0, 0, 0, 0}
  };

  static final int[][] KNIGHT_TABLE = {
    {-50, -40, -30, -30, -30, -30, -40, -50},
    {-40, -20, 0, 0, 0, 0, -20, -40},
    {-30, 0, 10, 15, 15, 10, 0, -30},
    {-30, 5, 20, 30, 30, 20, 5, -30},
    {-30, 0, 20, 40, 40, 20, 0, -30},
    {-30, 5, 10, 20, 20, 10, 5, -30},
    {-40, -20, 0, 5, 5, 0, -20, -40},
    {-50, -40, -20, -30, -30, -20, -40, -50}
  };

  /*
   * non final tables bishop, rook and queen scores will be introduced via board
   * evaluation.
   */
  static final int[][] BISHOP_TABLE = {
    {-20, -10, -10, -10, -10, -10, -10, -20},
    {-10, 0, 0, 0, 0, 0, 0, -10},
    {-10, 10, 10, 15, 15, 10, 10, -10},
    {-10, 5, 10, 20, 20, 10, 5, -10},
    {-10, 5, 10, 20, 20, 10, 5, -10},
    {-10, 5, 10, 10, 10, 10, 5, -10},
    {-10, 10, 0, 0, 0, 0, 10, -10},
    {-20, -10, -10, -10, -10, -10, -10, -20}
  };

  static final int[][] ROOK_TABLE = {
    {0, 0, 0, 0, 0, 0, 0, 0},
    {5, 10, 10, 10, 10, 10, 10, 5},
    {-5, 0, 0, 0, 0, 0, 0, -5},
    {-5, 0, 0, 0, 0, 0, 0, -5},
    {-5, 0, 0, 0, 0, 0, 0, -5},
    {-5, 0, 0, 0, 0, 0, 0, -5},
    {-5, 0, 0, 0, 0, 0, 0, -5},
    {0, 0, 0, 5, 5, 0, 0, 0}
  };

  static final int[][] QUEEN_TABLE = {
    {-20, -10, -10, -5, -5, -10, -10, -20},
    {-10, 0, 0, 0, 0, 0, 0, -10},
    {-10, 0, 5, 5, 5, 5, 0, -10},
    {-5, 0, 5, 5, 5, 5, 0, -5},
    {0, 0, 5, 5, 5, 5, 0, -5},
    {-10, 5, 5, 5, 5, 5, 0, -10},
    {-10, 0, 5, 0, 0, 0, 0, -10},
    {-20, -10, -10, -5, -5, -10, -10, -20}
  };

  static final int[][] KING_TABLE_MIDGAME = {
    {-30, -40, -40, -50, -50, -40, -40, -30},
    {-30, -40, -40, -50, -50, -40, -40, -30},
    {-30, -40, -40, -50, -50, -40, -40, -30},
    {-30, -40, -40, -50, -50, -40, -40, -30},
    {-20, -30, -30, -40, -40, -30, -30, -20},
    {-10, -20, -20, -20, -20, -20, -20, -10},
    {20, 20, 0, 0, 0, 0, 20, 20},
    {20, 30, 10, 0, 0, 10, 30, 20}
  };

  static final int[][] KING_TABLE_ENDGAME = {
    {-50, -40, -30, -20, -20, -30, -40, -50},
    {-30, -20, -10, 0, 0, -10, -20, -30},
    {-30, -10, 20, 30, 30, 20, -10, -30},
    {-30, -10, 30, 40, 40, 30, -10, -30},
    {-30, -10, 30, 40, 40, 30, -10, -30},
    {-30, -10, 20, 30, 30, 20, -10, -30},
    {-30, -30, 0, 0, 0, 0, -30, -30},
    {-50, -30, -30, -30, -30, -30, -30, -50}
  };
}
