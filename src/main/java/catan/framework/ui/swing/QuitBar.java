package catan.framework.ui.swing;

import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel.Screen;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.Objects;
import java.util.function.Predicate;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * A strip with a Quit button that stays above every screen. During a game it asks before quitting,
 * so a game in progress is not lost by a stray click.
 */
public class QuitBar extends JPanel {
  /** The question asked before quitting a game in progress. */
  public static final String CONFIRM_MESSAGE = "A game is in progress. Quit anyway?";

  private final ViewManagerModel viewManager;
  private final Runnable quit;
  private Predicate<Window> confirm = QuitBar::askToQuit;

  /**
   * Creates the bar.
   *
   * @param viewManager tells which screen is showing, so the bar knows if a game is on
   * @param quit closes the program
   */
  public QuitBar(ViewManagerModel viewManager, Runnable quit) {
    this.viewManager = Objects.requireNonNull(viewManager, "viewManager");
    this.quit = Objects.requireNonNull(quit, "quit");

    JButton quitButton = new JButton("Quit");
    quitButton.setName("quit");
    quitButton.setToolTipText("Close the program");
    quitButton.addActionListener(event -> quitPressed());

    setLayout(new FlowLayout(FlowLayout.RIGHT));
    add(quitButton);
  }

  /**
   * Changes how the player is asked before quitting a game. Tests use this so no dialog opens.
   *
   * @param confirm given the window the bar is in (or null), returns true to quit
   */
  void setConfirm(Predicate<Window> confirm) {
    this.confirm = Objects.requireNonNull(confirm, "confirm");
  }

  private void quitPressed() {
    boolean gameInProgress = viewManager.getActiveScreen() == Screen.GAME;
    if (!gameInProgress || confirm.test(SwingUtilities.getWindowAncestor(this))) {
      quit.run();
    }
  }

  private static boolean askToQuit(Window owner) {
    int answer =
        JOptionPane.showConfirmDialog(
            owner, CONFIRM_MESSAGE, "Quit", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    return answer == JOptionPane.YES_OPTION;
  }
}
