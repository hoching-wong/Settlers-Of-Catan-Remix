package catan.framework.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Shows the {@link BuildMenuPanel} in a window that cannot be resized but can be moved. It does not
 * block the game window, so the player can click the board while it is open. Cancel in the bottom
 * right corner stops placing a building and keeps the menu open. Closing the menu also stops
 * placing a building.
 */
public class BuildMenuDialog extends JDialog {

  /** How far the menu opens from the game window's right edge and top. */
  static final int CORNER_GAP = 24;

  private static final Color PANEL_COLOR = new Color(0xF7F5F0);

  private final BuildMenuPanel panel;

  /**
   * Creates the dialog around the menu, without showing it.
   *
   * @param owner the window it opens over, or null
   * @param panel the Build menu
   */
  public BuildMenuDialog(Window owner, BuildMenuPanel panel) {
    super(owner, BuildMenuPanel.TITLE, ModalityType.MODELESS);
    this.panel = Objects.requireNonNull(panel, "panel");

    JButton cancel = new JButton("Cancel");
    cancel.setName("cancel");
    cancel.setToolTipText("Stop placing the building");
    cancel.addActionListener(event -> panel.cancelBuilding());

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    buttons.setBackground(PANEL_COLOR);
    buttons.setBorder(BorderFactory.createEmptyBorder(0, 16, 14, 16));
    buttons.add(cancel);

    setLayout(new BorderLayout());
    add(panel, BorderLayout.CENTER);
    add(buttons, BorderLayout.SOUTH);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setResizable(false);

    // Closing the menu, with its X or the Build button, stops placing a building.
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowClosed(WindowEvent event) {
            panel.cancelBuilding();
          }
        });
  }

  /**
   * Clears any old error, then shows the menu beside the game window if the screen has room, so
   * the whole board stays in view. Otherwise it opens in the game window's top right corner.
   */
  public void open() {
    panel.prepareForDisplay();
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
   * Where the menu opens: just right of the game window if it fits on the screen, otherwise just
   * inside the game window's top right corner.
   *
   * @param game the game window's position and size
   * @param menu the menu's size
   * @param screen the screen's position and size
   * @return the menu's top left corner
   */
  static Point besideOrInside(Rectangle game, Dimension menu, Rectangle screen) {
    int y = game.y + CORNER_GAP * 3;
    int beside = game.x + game.width + CORNER_GAP;
    if (beside + menu.width <= screen.x + screen.width) {
      return new Point(beside, y);
    }
    return new Point(game.x + game.width - menu.width - CORNER_GAP, y);
  }

  /**
   * Opens the menu, or closes it if it is already open. The game screen's Build button does this.
   *
   * @param owner the game window
   * @param panel the Build menu
   */
  public static void toggle(Window owner, BuildMenuPanel panel) {
    if (openDialog(panel) != null) {
      close(panel);
    } else {
      new BuildMenuDialog(owner, panel).open();
    }
  }

  /**
   * Closes the menu if it is open, which stops placing a building.
   *
   * @param panel the Build menu
   */
  public static void close(BuildMenuPanel panel) {
    SwingThread.run(
        () -> {
          BuildMenuDialog dialog = openDialog(panel);
          if (dialog != null) {
            dialog.dispose();
          }
        });
  }

  /**
   * The dialog the menu is in, or null if it is closed. A dialog counts as open from when it is
   * made until it is closed, so this can be checked without showing a window.
   */
  private static BuildMenuDialog openDialog(BuildMenuPanel panel) {
    Window window = SwingUtilities.getWindowAncestor(Objects.requireNonNull(panel, "panel"));
    return window instanceof BuildMenuDialog dialog && dialog.isDisplayable() ? dialog : null;
  }
}
