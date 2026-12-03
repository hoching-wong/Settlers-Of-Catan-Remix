package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.controller.SelectStructureController;
import catan.interfaceadapter.viewmodel.BuildMenuViewModel;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The Build menu's window: titled Build, a fixed size, and closed by its X or the Build button.
 * Closing it stops placing a building; Cancel stops it and keeps it open. The window is made but
 * never shown, so no window appears while the tests run.
 */
class BuildMenuDialogTest {
  private final BuildMenuViewModel viewModel = new BuildMenuViewModel();
  private int cancels;
  private final BuildMenuPanel panel =
      new BuildMenuPanel(new SelectStructureController(data -> {}), viewModel, () -> cancels++);
  private BuildMenuDialog dialog;

  @BeforeEach
  void needsDisplay() {
    assumeFalse(GraphicsEnvironment.isHeadless());
  }

  @AfterEach
  void close() throws Exception {
    onSwing(
        () -> {
          if (dialog != null) {
            dialog.dispose();
          }
        });
  }

  /** Runs window work on the Swing thread, where Swing expects it, and waits for it. */
  private static void onSwing(Runnable task) throws Exception {
    SwingUtilities.invokeAndWait(task);
  }

  /** Waits until everything queued on the Swing thread, and anything that queues, has run. */
  private static void settle() {
    flush();
    flush();
  }

  /** Makes the menu's window ready, as opening it would, without showing it. */
  private void openWithoutShowing() throws Exception {
    onSwing(
        () -> {
          dialog = new BuildMenuDialog(null, panel);
          dialog.pack();
        });
  }

  @Test
  void isATitledBuildWindowThatCannotBeResizedAndDoesNotBlockTheGame() throws Exception {
    onSwing(
        () -> {
          dialog = new BuildMenuDialog(null, panel);

          assertEquals("Build", dialog.getTitle());
          assertFalse(dialog.isModal(), "the board can be clicked while it is open");
          assertFalse(dialog.isResizable());
          assertEquals(JDialog.DISPOSE_ON_CLOSE, dialog.getDefaultCloseOperation());
          assertEquals(dialog, SwingUtilities.getWindowAncestor(panel));
        });
  }


  @Test
  void cancelIsInTheBottomRightCorner() throws Exception {
    openWithoutShowing();

    onSwing(
        () -> {
          JButton cancel = find(dialog.getContentPane(), "cancel", JButton.class);
          int right =
              SwingUtilities.convertPoint(cancel, cancel.getWidth(), 0, dialog.getContentPane()).x;
          int top = SwingUtilities.convertPoint(cancel, 0, 0, dialog.getContentPane()).y;

          assertTrue(dialog.getContentPane().getWidth() - right < 30, "at the right");
          assertTrue(top > panel.getY() + panel.getHeight() - 1, "below the menu");
        });
  }


  @Test
  void cancelStopsPlacingAndKeepsTheMenuOpen() throws Exception {
    openWithoutShowing();

    onSwing(
        () -> {
          viewModel.setBuilding("ROAD");
          find(dialog.getContentPane(), "cancel", JButton.class).doClick();
        });
    settle();

    onSwing(
        () -> {
          assertEquals(1, cancels);
          assertFalse(viewModel.isBuilding());
          assertTrue(dialog.isDisplayable(), "still open");
        });
  }


  @Test
  void closingTheMenuWithItsXStopsPlacing() throws Exception {
    openWithoutShowing();

    onSwing(
        () -> {
          viewModel.setBuilding("SETTLEMENT");
          dialog.dispatchEvent(new WindowEvent(dialog, WindowEvent.WINDOW_CLOSING));
        });
    settle();

    onSwing(
        () -> {
          assertFalse(dialog.isDisplayable(), "closed");
          assertFalse(viewModel.isBuilding());
          assertEquals(1, cancels);
        });
  }


  @Test
  void theBuildButtonClosesAnOpenMenuAndStopsPlacing() throws Exception {
    openWithoutShowing();

    onSwing(
        () -> {
          viewModel.setBuilding("CITY");
          BuildMenuDialog.toggle(null, panel);
        });
    settle();

    onSwing(
        () -> {
          assertFalse(dialog.isDisplayable(), "closed");
          assertFalse(viewModel.isBuilding());
        });
  }


  @Test
  void closeClosesAnOpenMenu() throws Exception {
    openWithoutShowing();

    onSwing(() -> BuildMenuDialog.close(panel));
    settle();

    onSwing(() -> assertFalse(dialog.isDisplayable()));
  }


  @Test
  void closeDoesNothingWhenTheMenuIsNotOpen() throws Exception {
    onSwing(() -> BuildMenuDialog.close(panel));
    settle();

    assertEquals(0, cancels);
  }


  @Test
  void withRoomOnTheScreenItOpensBesideTheGameWindow() {
    Point corner =
        BuildMenuDialog.besideOrInside(
            new Rectangle(100, 50, 1100, 760),
            new Dimension(590, 300),
            new Rectangle(0, 0, 2560, 1440));

    assertEquals(new Point(100 + 1100 + BuildMenuDialog.CORNER_GAP, 50 + 72), corner);
  }

  @Test
  void withoutRoomItOpensInsideTheGameWindowsTopRightCorner() {
    Point corner =
        BuildMenuDialog.besideOrInside(
            new Rectangle(200, 50, 1100, 760),
            new Dimension(590, 300),
            new Rectangle(0, 0, 1512, 982));

    assertEquals(new Point(200 + 1100 - 590 - BuildMenuDialog.CORNER_GAP, 50 + 72), corner);
  }

  @Test
  void anOpenMenuGrowsTallerNotWiderForALongError() throws Exception {
    openWithoutShowing();
    Dimension[] before = new Dimension[1];

    onSwing(
        () -> {
          before[0] = dialog.getSize();
          // Long enough to need more than one line on any computer, whatever its fonts.
          viewModel.setError(
              "You do not have enough resources to build a settlement. You need 1 Lumber,"
                  + " 1 Brick, 1 Grain and 1 Wool, so trade at the shop or wait for your next"
                  + " roll. Roads only need 1 Lumber and 1 Brick, and a city needs 2 Grain and"
                  + " 3 Ore on top of a settlement you already have.");
        });
    settle();

    onSwing(
        () -> {
          String message = find(panel, "buildMessage", JLabel.class).getText();
          assertTrue(message.startsWith("<html>"), "the error wraps onto more lines");
          assertEquals(before[0].width, dialog.getWidth(), "no wider");
          assertTrue(dialog.getHeight() > before[0].height, "taller");
        });
  }
}
