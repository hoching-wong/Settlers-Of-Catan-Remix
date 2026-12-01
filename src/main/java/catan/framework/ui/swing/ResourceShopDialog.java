package catan.framework.ui.swing;

import java.awt.Dialog;
import java.awt.Window;
import java.util.Objects;
import javax.swing.JDialog;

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
    super(owner, "Resource Shop", Dialog.ModalityType.APPLICATION_MODAL);

    this.resourceShopPanel = Objects.requireNonNull(resourceShopPanel);

    setContentPane(resourceShopPanel);
    setDefaultCloseOperation(HIDE_ON_CLOSE);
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
