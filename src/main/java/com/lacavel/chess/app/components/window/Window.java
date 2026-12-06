package com.lacavel.chess.app.components.window;

import com.lacavel.chess.app.components.renderer.AssetManager;
import com.lacavel.chess.app.components.renderer.GameRendererComponent;
import com.lacavel.chess.app.game.GameController;
import com.lacavel.chess.computer.ChessAIFactory;
import com.lacavel.chess.computer.Opponent;
import com.lacavel.chess.core.state.GameState;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** The main window of the application. */
public class Window extends JFrame {

  /** Constructor. */
  public Window() {
    new WindowInputHandler(this);
    setTitle("CRT Chess");
    add(new GamePanel());
    pack();
    setMinimumSize(this.getPreferredSize());
    setIconImage(AssetManager.getInstance().getImage("icons_0").getSubimage(16, 0, 48, 48));
    setLocationRelativeTo(null);
    setVisible(true);
  }

  /** The game panel. */
  private class GamePanel extends JPanel {
    private GameController activeController;

    /** Constructor. */
    private GamePanel() {
      setLayout(new BorderLayout());
      initializeGame();
    }

    /** Initializes the game. */
    private void initializeGame() {
      GameState gameState = new GameState();
      GameRendererComponent rendererComponent = new GameRendererComponent(8, 8);
      rendererComponent.updatePieces(gameState.getPieces());

      rendererComponent.setOnGameStart(config -> {
        if (activeController != null) activeController.dispose();

        activeController =
            new GameController(
                gameState,
                rendererComponent,
                config.playAsWhite()
                    ? null
                    : (config.opponent() != Opponent.LOCAL
                        ? ChessAIFactory.create(config.opponent(), true)
                        : null),
                config.playAsWhite()
                    ? (config.opponent() != Opponent.LOCAL
                        ? ChessAIFactory.create(config.opponent(), false)
                        : null)
                    : null,
                config.timerMode());
      });

      rendererComponent.setOnExit(() -> System.exit(0));
      this.add(rendererComponent, BorderLayout.CENTER);
      rendererComponent.setFocusable(true);
      rendererComponent.requestFocusInWindow();
    }
  }
}
