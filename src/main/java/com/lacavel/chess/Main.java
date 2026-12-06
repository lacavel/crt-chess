package com.lacavel.chess;

import com.lacavel.chess.app.components.window.Window;
import javax.swing.SwingUtilities;

/** Main class for the chess application. */
public class Main {

  private Main() {}

  /**
   * Main method.
   *
   * @param args the command line arguments
   */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(Window::new);
  }
}
