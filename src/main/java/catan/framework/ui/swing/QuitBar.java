package catan.framework.ui.swing;

import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel.Screen;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;
import java.util.function.Predicate;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * A strip with a Quit button that stays above every screen. During a game it asks before quitting,
 * so a game in progress is not lost by a stray click. The window's close button can use the same
 * check through {@link #closeButtonListener()}.
 */
public class QuitBar extends JPanel {
  /** The question asked before quitting a game in progress. */
  public static final String CONFIRM_MESSAGE = "A game is in progress. Quit anyway?";

  private final ViewManagerModel viewManager;
  private final Runnable quit;
  private final Predicate<Window> confirm;

  /**
   * Creates the bar. During a game it asks with a Yes/No dialog.
   *
   * @param viewManager tells which screen is showing, so the bar knows if a game is on
   * @param quit closes the program
   */
  public QuitBar(ViewManagerModel viewManager, Runnable quit) {
    this(viewManager, quit, QuitBar::askToQuit);
  }

  /**
   * Creates the bar with a custom way of asking. Tests use this so no dialog opens.
   *
   * @param viewManager tells which screen is showing, so the bar knows if a game is on
   * @param quit closes the program
   * @param confirm given the window the bar is in (or null), returns true to quit
   */
  public QuitBar(ViewManagerModel viewManager, Runnable quit, Predicate<Window> confirm) {
    this.viewManager = Objects.requireNonNull(viewManager, "viewManager");
    this.quit = Objects.requireNonNull(quit, "quit");
    this.confirm = Objects.requireNonNull(confirm, "confirm");

    JButton quitButton = new JButton("Quit");
    quitButton.setName("quit");
    quitButton.setToolTipText("Close the program");
    quitButton.addActionListener(event -> requestQuit());

    setLayout(new FlowLayout(FlowLayout.RIGHT));
    add(quitButton);
  }

  /**
   * Quits, first asking the player if a game is in progress. Does nothing if they say no. The Quit
   * button and the window's close button both call this.
   */
  public void requestQuit() {
    boolean gameInProgress = viewManager.getActiveScreen() == Screen.GAME;
    if (!gameInProgress || confirm.test(SwingUtilities.getWindowAncestor(this))) {
      quit.run();
    }
  }

  /**
   * Returns a listener for the window's close (X) button that goes through {@link #requestQuit()}.
   * The window must use {@code DO_NOTHING_ON_CLOSE}, so the listener decides whether to close.
   *
   * @return the listener to add to the window
   */
  public WindowAdapter closeButtonListener() {
    return new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent event) {
        requestQuit();
      }
    };
  }

  private static boolean askToQuit(Window owner) {
    int answer =
        JOptionPane.showConfirmDialog(
            owner, CONFIRM_MESSAGE, "Quit", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    return answer == JOptionPane.YES_OPTION;
  }
}
