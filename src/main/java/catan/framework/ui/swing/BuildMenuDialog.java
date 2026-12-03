package catan.framework.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

/**
 * Shows the {@link BuildMenuPanel} in a modal window that cannot be resized. The X closes it, and
 * Cancel in the bottom right corner also leaves build mode. Create one each time it is needed.
 */
public class BuildMenuDialog extends JDialog {

  private static final Color PANEL_COLOR = new Color(0xF7F5F0);

  private final BuildMenuPanel panel;

  /**
   * Creates the dialog around the menu, without showing it.
   *
   * @param owner the window it opens over, or null
   * @param panel the Build menu
   */
  public BuildMenuDialog(Window owner, BuildMenuPanel panel) {
    super(owner, BuildMenuPanel.TITLE, ModalityType.APPLICATION_MODAL);
    this.panel = Objects.requireNonNull(panel, "panel");

    JButton cancel = new JButton("Cancel");
    cancel.setName("cancel");
    cancel.setToolTipText("Stop building and close the Build menu");
    cancel.addActionListener(
        event -> {
          panel.cancelBuilding();
          dispose();
        });

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    buttons.setBackground(PANEL_COLOR);
    buttons.setBorder(BorderFactory.createEmptyBorder(0, 16, 14, 16));
    buttons.add(cancel);

    setLayout(new BorderLayout());
    add(panel, BorderLayout.CENTER);
    add(buttons, BorderLayout.SOUTH);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setResizable(false);
  }

  /** Clears any old error, then shows the menu and waits until it is closed. */
  public void open() {
    panel.prepareForDisplay();
    pack();
    setLocationRelativeTo(getOwner());
    setVisible(true);
  }
}
