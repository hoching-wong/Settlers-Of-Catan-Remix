package catan.framework.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

/** A modal window that shows the game rules. Create one each time it is needed. */
public class RulesDialog extends JDialog {
  /** The window title, also shown as the heading at the top. */
  public static final String TITLE = "Game Rules";

  /** The rules as plain text, the same as the cards the window shows. */
  public static final String RULES = RulesContent.asText();

  private static final Color PANEL_COLOR = new Color(0xF7F5F0);

  /**
   * Creates the dialog without showing it.
   *
   * @param owner the window it opens over, or null
   */
  public RulesDialog(Window owner) {
    super(owner, TITLE, ModalityType.APPLICATION_MODAL);

    JButton close = new JButton("Close");
    close.setName("close");
    close.addActionListener(event -> dispose());
    JPanel buttons = new JPanel();
    buttons.setBackground(PANEL_COLOR);
    buttons.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
    buttons.add(close);

    setLayout(new BorderLayout());
    add(new RulesPanel(TITLE, RulesContent.SECTIONS), BorderLayout.CENTER);
    add(buttons, BorderLayout.SOUTH);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    getRootPane().setDefaultButton(close);
    // A fixed size: no resizing from the edges and no zoom button.
    setResizable(false);
    pack();
    setLocationRelativeTo(owner);
  }

  /** Shows the dialog and waits until the player closes it. */
  public void open() {
    setVisible(true);
  }
}
