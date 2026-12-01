package catan.framework.ui.swing;

import java.awt.BorderLayout;
import java.awt.Window;
import java.util.Objects;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

/** Displays the resource shop in a modal pop-up window. */
public class ResourceShopDialog extends JDialog {

  private final ResourceShopPanel resourceShopPanel;

  /**
   * Creates a dialog containing the resource shop panel.
   *
   * @param owner the window that owns this dialog
   * @param resourceShopPanel the panel displaying the resource shop
   */
  public ResourceShopDialog(Window owner, ResourceShopPanel resourceShopPanel) {
    super(owner, "Resource Shop", ModalityType.APPLICATION_MODAL);

    this.resourceShopPanel = Objects.requireNonNull(resourceShopPanel);

    JButton close = new JButton("Close");
    close.setName("close");
    close.addActionListener(event -> dispose());

    JPanel buttons = new JPanel();
    buttons.add(close);

    setLayout(new BorderLayout());
    add(resourceShopPanel, BorderLayout.CENTER);
    add(buttons, BorderLayout.SOUTH);

    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    getRootPane().setDefaultButton(close);
    setResizable(false);
  }

  /** Refreshes the resource shop and displays the dialog. */
  public void open() {
    resourceShopPanel.prepareForDisplay();

    pack();
    setLocationRelativeTo(getOwner());
    setVisible(true);
  }
}
