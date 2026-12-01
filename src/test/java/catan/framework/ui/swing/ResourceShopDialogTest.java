package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.controller.ResourceShopController;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.ResourceShopViewModel;
import java.awt.GraphicsEnvironment;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the resource shop dialog and its closing behavior. */
class ResourceShopDialogTest {

  private final ResourceShopViewModel viewModel = new ResourceShopViewModel(4, 1);

  private final ResourceShopPanel panel =
      new ResourceShopPanel(
          new ResourceShopController(inputData -> {}), viewModel, new GameStatusViewModel());

  @BeforeEach
  void needsDisplay() {
    assumeFalse(GraphicsEnvironment.isHeadless());
  }

  @Test
  void createsModalDialogContainingShopPanel() {
    ResourceShopDialog dialog = new ResourceShopDialog(null, panel);

    try {
      assertEquals("Resource Shop", dialog.getTitle());
      assertTrue(dialog.isModal());
      assertFalse(dialog.isResizable());
      assertSame(dialog, SwingUtilities.getWindowAncestor(panel));
      assertEquals(JDialog.DISPOSE_ON_CLOSE, dialog.getDefaultCloseOperation());
    } finally {
      dialog.dispose();
    }
  }

  @Test
  void closeButtonDisposesDialog() {
    ResourceShopDialog dialog = new ResourceShopDialog(null, panel);

    try {
      dialog.pack();

      JButton close = find(dialog.getContentPane(), "close", JButton.class);

      assertNotNull(close);
      assertTrue(dialog.isDisplayable());

      close.doClick();

      assertFalse(dialog.isDisplayable());
    } finally {
      dialog.dispose();
    }
  }
}
