package com.lacavel.chess.computer;

/**
 * Identifies which opponent the human is playing against.
 *
 * <p>Each value names an opponent, not a "difficulty" — some opponents are the built-in minimax
 * engine at different search depths, others are external UCI engines. {@link ChessAIFactory} maps
 * each value to the concrete {@link ChessAI} that backs it, so adding a new opponent (e.g. a Maia
 * rating level or Leela) is one new enum value plus one factory branch.
 */
public enum Opponent {
  /** Built-in minimax engine, shallow search (weaker). */
  CRT_EASY,
  /** Built-in minimax engine, deeper search (stronger). */
  CRT_HARD,
  /** Stockfish UCI engine. */
  STOCKFISH,
  /** Berserk UCI engine (strong, distinct NNUE style). */
  BERSERK,
  /** Local players. */
  LOCAL
}
