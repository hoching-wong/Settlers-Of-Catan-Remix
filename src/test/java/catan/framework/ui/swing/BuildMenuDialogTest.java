package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.controller.SelectStructureController;
import catan.interfaceadapter.viewmodel.BuildMenuViewModel;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The Build menu's window: titled Build, a fixed size, and closed by the X or by Cancel. */
class BuildMenuDialogTest {
  private final BuildMenuViewModel viewModel = new BuildMenuViewModel();
  private int cancels;
  private final BuildMenuPanel panel =
      new BuildMenuPanel(new SelectStructureController(data -> {}), viewModel, () -> cancels++);

  @BeforeEach
  void needsDisplay() {
    assumeFalse(GraphicsEnvironment.isHeadless());
  }

  @Test
  void isAModalWindowTitledBuildThatCannotBeResized() {
    BuildMenuDialog dialog = new BuildMenuDialog(null, panel);
    try {
      assertEquals("Build", dialog.getTitle());
      assertTrue(dialog.isModal());
      assertFalse(dialog.isResizable());
      assertEquals(JDialog.DISPOSE_ON_CLOSE, dialog.getDefaultCloseOperation());
      assertEquals(dialog, SwingUtilities.getWindowAncestor(panel));
    } finally {
      dialog.dispose();
    }
  }

  @Test
  void cancelIsInTheBottomRightCorner() {
    BuildMenuDialog dialog = new BuildMenuDialog(null, panel);
    try {
      dialog.pack();
      JButton cancel = find(dialog.getContentPane(), "cancel", JButton.class);
      int right =
          SwingUtilities.convertPoint(cancel, cancel.getWidth(), 0, dialog.getContentPane()).x;
      int top = SwingUtilities.convertPoint(cancel, 0, 0, dialog.getContentPane()).y;

      assertTrue(dialog.getContentPane().getWidth() - right < 30, "at the right");
      assertTrue(top > panel.getY() + panel.getHeight() - 1, "below the menu");
    } finally {
      dialog.dispose();
    }
  }

  @Test
  void cancelLeavesBuildModeAndCloses() {
    BuildMenuDialog dialog = new BuildMenuDialog(null, panel);
    try {
      dialog.pack();

      find(dialog.getContentPane(), "cancel", JButton.class).doClick();

      assertEquals(1, cancels);
      assertFalse(dialog.isDisplayable());
    } finally {
      dialog.dispose();
    }
  }

  @Test
  void anOpenMenuGrowsTallerNotWiderForALongError() throws Exception {
    BuildMenuDialog dialog = new BuildMenuDialog(null, panel);
    try {
      SwingUtilities.invokeAndWait(
          () -> {
            dialog.setModalityType(Dialog.ModalityType.MODELESS);
            dialog.pack();
            dialog.setVisible(true);
          });
      final Dimension before = dialog.getSize();

      SwingUtilities.invokeAndWait(
          () ->
              viewModel.setError(
                  "You do not have enough resources to build a settlement. You need 1 Lumber,"
                      + " 1 Brick, 1 Grain and 1 Wool, so trade at the shop first."));

      SwingUtilities.invokeAndWait(
          () -> {
            assertEquals(before.width, dialog.getWidth());
            assertTrue(dialog.getHeight() > before.height);
          });
    } finally {
      SwingUtilities.invokeAndWait(dialog::dispose);
    }
  }

  @Test
  void choosingAStructureClosesTheMenu() throws Exception {
    BuildMenuDialog dialog = new BuildMenuDialog(null, panel);
    try {
      SwingUtilities.invokeAndWait(
          () -> {
            dialog.setModalityType(Dialog.ModalityType.MODELESS);
            dialog.pack();
            dialog.setVisible(true);
          });

      SwingUtilities.invokeAndWait(() -> viewModel.setChosen("CITY"));

      SwingUtilities.invokeAndWait(() -> assertFalse(dialog.isShowing()));
    } finally {
      SwingUtilities.invokeAndWait(dialog::dispose);
    }
  }
}
