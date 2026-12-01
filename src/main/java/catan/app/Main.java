package catan.app;

import javax.swing.SwingUtilities;

/** Starts the Catan Remix desktop app. */
public class Main {

  /** Opens the game window on the Swing event thread. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new AppBuilder().buildWindow().setVisible(true));
  }
}
