package com.lacavel.chess.app.components.renderer.projection;

import com.lacavel.chess.app.components.renderer.AssetManager;
import com.lacavel.chess.core.ChessPiece;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Renders the chess pieces on the board.
 *
 * @param <ProjectionRenderer> the type of renderer
 */
class PiecesRenderer implements ProjectionRenderer {

  private ChessPiece[][] pieces;
  private final Map<String, BufferedImage> pieceSprites = new HashMap<>();
  private BufferedImage shadowSprite;

  /** Creates a new instance of the PiecesRenderer. */
  PiecesRenderer() {
    loadSprites();
  }

  /** Loads the sprites for the chess pieces. */
  private void loadSprites() {
    BufferedImage sheet = AssetManager.getInstance().getImage("chess_pieces_0");
    if (sheet == null) return;

    int width = sheet.getWidth() / 7;
    int height = sheet.getHeight() / 2;

    for (int i = 0; i < 6; i++) {
      pieceSprites.put(
          "WHITE_" + ChessPiece.PieceType.values()[i].name(),
          sheet.getSubimage(i * width, 0, width, height));
      pieceSprites.put(
          "BLACK_" + ChessPiece.PieceType.values()[i].name(),
          sheet.getSubimage(i * width, height, width, height));
    }
    shadowSprite = sheet.getSubimage(192, 0, width, height);
  }

  /**
   * Sets the pieces to render.
   *
   * @param pieces The pieces to render
   */
  void setPieces(ChessPiece[][] pieces) {
    this.pieces = pieces;
  }

  private ChessPiece draggedPiece;
  private Vector3 draggedPosition;

  private static final double BASE_RADIUS = 0.25;

  /**
   * Sets the piece that is being dragged.
   *
   * @param piece The piece to set as dragged
   * @param position The position of the dragged piece
   */
  void setDraggedPiece(ChessPiece piece, Vector3 position) {
    this.draggedPiece = piece;
    this.draggedPosition = position;
  }

  /**
   * Renders the chess pieces on the board.
   *
   * @param g2d The graphics context to draw on
   * @param viewProjection The view-projection matrix
   * @param width The width of the board
   * @param height The height of the board
   */
  @Override
  public void render(Graphics2D g2d, Matrix4 viewProjection, int width, int height) {
    if (pieces == null) return;

    List<PieceRenderCommand> renderCommands = new ArrayList<>();

    for (int col = 0; col < 8; col++) {
      for (int row = 0; row < 8; row++) {
        ChessPiece piece = pieces[col][row];
        if (piece != null && piece != draggedPiece) {
          Vector3 pos = new Vector3(piece.getFile() + 0.5, 0, piece.getRank() + 0.5);

          Vector3 proj = viewProjection.multiply(pos);

          renderCommands.add(new PieceRenderCommand(piece, pos, proj.w));
        }
      }
    }

    if (draggedPiece != null && draggedPosition != null) {
      Vector3 proj = viewProjection.multiply(draggedPosition);
      renderCommands.add(new PieceRenderCommand(draggedPiece, draggedPosition, proj.w));
    }

    renderCommands.sort((a, b) -> Double.compare(b.depth, a.depth));

    for (PieceRenderCommand cmd : renderCommands)
      drawPiece(g2d, viewProjection, width, height, cmd.piece, cmd.position);
  }

  /** Represents a command to render a piece. */
  private static class PieceRenderCommand {
    ChessPiece piece;
    Vector3 position;
    double depth;

    PieceRenderCommand(ChessPiece piece, Vector3 position, double depth) {
      this.piece = piece;
      this.position = position;
      this.depth = depth;
    }
  }

  /**
   * Draws a piece on the board.
   *
   * @param g2d The graphics context to draw on
   * @param viewProjection The view-projection matrix
   * @param w The width of the board
   * @param h The height of the board
   * @param piece The piece to draw
   * @param customPos The custom position of the piece
   */
  private void drawPiece(
      Graphics2D g2d, Matrix4 viewProjection, int w, int h, ChessPiece piece, Vector3 customPos) {
    if (piece.getPieceType() == null) return;
    String key = (piece.isWhite() ? "WHITE_" : "BLACK_") + piece.getPieceType().name();
    BufferedImage sprite = pieceSprites.get(key);
    if (sprite == null) return;

    Vector3 basePos;
    if (customPos != null) basePos = customPos;
    else basePos = new Vector3(piece.getFile() + 0.5, 0, piece.getRank() + 0.5);

    if (shadowSprite != null) {
      Vector3 shadowWorldPos = new Vector3(basePos.x, 0, basePos.z);
      drawAnchored(g2d, shadowSprite, viewProjection, w, h, shadowWorldPos);
    }

    drawAnchored(g2d, sprite, viewProjection, w, h, basePos);
  }

  private static void drawAnchored(
      Graphics2D g2d, BufferedImage image, Matrix4 viewProjection, int w, int h, Vector3 pos) {
    Vector3 proj = viewProjection.multiply(pos);
    double sx = (proj.x + 1) * 0.5 * w;
    double sy = toScreenY(proj, h) + anchorShift(viewProjection, pos, h);

    double spriteHeight = h / Math.abs(proj.w);
    double spriteWidth = spriteHeight * image.getWidth() / image.getHeight();

    int left = (int) Math.round(sx - spriteWidth / 2);
    int right = (int) Math.round(sx + spriteWidth / 2);
    int top = (int) Math.round(sy - spriteHeight);
    int bottom = (int) Math.round(sy);

    g2d.drawImage(image, left, top, right - left, bottom - top, null);
  }

  private static double anchorShift(Matrix4 viewProjection, Vector3 pos, int h) {
    double alongX =
        screenYAt(viewProjection, pos.x + BASE_RADIUS, pos.y, pos.z, h)
            - screenYAt(viewProjection, pos.x - BASE_RADIUS, pos.y, pos.z, h);
    double alongZ =
        screenYAt(viewProjection, pos.x, pos.y, pos.z + BASE_RADIUS, h)
            - screenYAt(viewProjection, pos.x, pos.y, pos.z - BASE_RADIUS, h);
    return Math.hypot(alongX, alongZ) / 2;
  }

  private static double screenYAt(Matrix4 viewProjection, double x, double y, double z, int h) {
    return toScreenY(viewProjection.multiply(new Vector3(x, y, z)), h);
  }

  private static double toScreenY(Vector3 proj, int h) {
    return (1 - (proj.y + 1) * 0.5) * h;
  }
}
