package catan.framework.ui.swing;

import java.awt.BorderLayout;
import java.awt.Window;
import java.util.Objects;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;

/**
 * A modal window around the {@link GameSetupPanel}, opened by the Play button. It closes itself
 * once a game has started. Create one each time it is needed.
 */
public class GameSetupDialog extends JDialog {

  private final GameSetupPanel panel;

  /**
   * Creates the dialog around the form, without showing it.
   *
   * @param owner the window it opens over, or null
   * @param panel the game setup form
   */
  public GameSetupDialog(Window owner, GameSetupPanel panel) {
    super(owner, GameSetupPanel.TITLE, ModalityType.APPLICATION_MODAL);
    this.panel = Objects.requireNonNull(panel, "panel");

    // The game screen takes over once a game starts, so the form is no longer needed.
    panel.setOnGameStarted(this::dispose);
    // The player cannot resize the window, so it grows and shrinks with the form: more name
    // fields, or an error on two lines, would otherwise be cut off at the bottom.
    panel.setOnSizeChanged(this::pack);

    setLayout(new BorderLayout());
    add(panel, BorderLayout.CENTER);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    // A fixed size: no resizing from the edges and no zoom button.
    setResizable(false);
    pack();
    setLocationRelativeTo(owner);
  }

  /** Shows the dialog and waits until it is closed or a game starts. */
  public void open() {
    setVisible(true);
  }

  /**
   * Closes the window and stops the form from calling back into it, so the closed window is not
   * kept in memory or packed again. The form is reused by the next window Play opens, so its
   * callbacks are only cleared while it is still inside this one.
   */
  @Override
  public void dispose() {
    if (SwingUtilities.getWindowAncestor(panel) == this) {
      panel.setOnGameStarted(() -> {});
      panel.setOnSizeChanged(() -> {});
    }
    super.dispose();
  }
}
