package catan.framework.ui.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Window;
import java.util.Objects;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;

/**
 * Shows the {@link RolledDicePanel} in a window that cannot be resized but can be moved, and that
 * does not block the game window. Its X closes it. Rolling the dice opens it again.
 */
public class RolledDiceDialog extends JDialog {

  /** How far the menu opens from the game window's left edge and top. */
  static final int CORNER_GAP = 24;

  private final RolledDicePanel panel;

  /**
   * Creates the dialog around the menu, without showing it.
   *
   * @param owner the window it opens over, or null
   * @param panel the Rolled Dice menu
   */
  public RolledDiceDialog(Window owner, RolledDicePanel panel) {
    super(owner, RolledDicePanel.TITLE, ModalityType.MODELESS);
    this.panel = Objects.requireNonNull(panel, "panel");
    setLayout(new BorderLayout());
    add(panel, BorderLayout.CENTER);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setResizable(false);
    // There is nothing to type or press in it, so the game window keeps the keyboard shortcuts.
    setAutoRequestFocus(false);
  }

  /**
   * Shows the menu beside the game window's left side if the screen has room, so the board stays
   * in view, or otherwise just inside its top left corner.
   */
  public void open() {
    pack();
    Window owner = getOwner();
    if (owner != null && owner.isShowing()) {
      Rectangle screen = owner.getGraphicsConfiguration().getBounds();
      setLocation(besideOrInside(owner.getBounds(), getSize(), screen));
    } else {
      setLocationRelativeTo(owner);
    }
    setVisible(true);
  }

  /**
   * Where the menu opens: just left of the game window if it fits on the screen, otherwise just
   * inside the game window's top left corner.
   *
   * @param game the game window's position and size
   * @param menu the menu's size
   * @param screen the screen's position and size
   * @return the menu's top left corner
   */
  static Point besideOrInside(Rectangle game, Dimension menu, Rectangle screen) {
    int y = game.y + CORNER_GAP * 3;
    int beside = game.x - CORNER_GAP - menu.width;
    if (beside >= screen.x) {
      return new Point(beside, y);
    }
    return new Point(game.x + CORNER_GAP, y);
  }

  /**
   * Shows the menu after a roll: opens it, or brings it to the front if it is already open. Does
   * nothing if the dice have not been rolled.
   *
   * @param owner the game window
   * @param panel the Rolled Dice menu
   */
  public static void show(Window owner, RolledDicePanel panel) {
    if (!panel.hasRoll()) {
      return;
    }
    RolledDiceDialog open = openDialog(panel);
    if (open != null) {
      open.toFront();
    } else {
      new RolledDiceDialog(owner, panel).open();
    }
  }

  /**
   * Closes the menu if it is open.
   *
   * @param panel the Rolled Dice menu
   */
  public static void close(RolledDicePanel panel) {
    SwingThread.run(
        () -> {
          RolledDiceDialog dialog = openDialog(panel);
          if (dialog != null) {
            dialog.dispose();
          }
        });
  }

  /**
   * The dialog the menu is in, or null if it is closed. A dialog counts as open from when it is
   * made until it is closed, so this can be checked without showing a window.
   */
  private static RolledDiceDialog openDialog(RolledDicePanel panel) {
    Window window = SwingUtilities.getWindowAncestor(Objects.requireNonNull(panel, "panel"));
    return window instanceof RolledDiceDialog dialog && dialog.isDisplayable() ? dialog : null;
  }
}
