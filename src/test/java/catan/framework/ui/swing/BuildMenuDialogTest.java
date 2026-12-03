package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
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
import java.awt.Window;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The Build menu's window: titled Build, a fixed size, open beside the game, and closed by its X
 * or the Build button. Closing it stops placing a building; Cancel stops it and keeps it open.
 */
class BuildMenuDialogTest {
  private final BuildMenuViewModel viewModel = new BuildMenuViewModel();
  private int cancels;
  private final BuildMenuPanel panel =
      new BuildMenuPanel(new SelectStructureController(data -> {}), viewModel, () -> cancels++);

  @BeforeEach
  void needsDisplay() {
    assumeFalse(GraphicsEnvironment.isHeadless());
  }

  @AfterEach
  void closeWindows() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          for (Window window : Window.getWindows()) {
            window.dispose();
          }
        });
  }

  private BuildMenuDialog openDialog() throws Exception {
    BuildMenuDialog[] dialog = new BuildMenuDialog[1];
    SwingUtilities.invokeAndWait(
        () -> {
          dialog[0] = new BuildMenuDialog(null, panel);
          dialog[0].open();
        });
    return dialog[0];
  }

  private static void onSwing(Runnable task) throws Exception {
    SwingUtilities.invokeAndWait(task);
  }

  @Test
  void isATitledBuildWindowThatCannotBeResizedAndDoesNotBlockTheGame() {
    BuildMenuDialog dialog = new BuildMenuDialog(null, panel);
    assertEquals("Build", dialog.getTitle());
    assertFalse(dialog.isModal(), "the board can be clicked while it is open");
    assertFalse(dialog.isResizable());
    assertEquals(JDialog.DISPOSE_ON_CLOSE, dialog.getDefaultCloseOperation());
    assertEquals(dialog, SwingUtilities.getWindowAncestor(panel));
  }

  @Test
  void cancelIsInTheBottomRightCorner() {
    BuildMenuDialog dialog = new BuildMenuDialog(null, panel);
    dialog.pack();
    JButton cancel = find(dialog.getContentPane(), "cancel", JButton.class);
    int right =
        SwingUtilities.convertPoint(cancel, cancel.getWidth(), 0, dialog.getContentPane()).x;
    int top = SwingUtilities.convertPoint(cancel, 0, 0, dialog.getContentPane()).y;

    assertTrue(dialog.getContentPane().getWidth() - right < 30, "at the right");
    assertTrue(top > panel.getY() + panel.getHeight() - 1, "below the menu");
  }

  @Test
  void cancelStopsPlacingAndKeepsTheMenuOpen() throws Exception {
    BuildMenuDialog dialog = openDialog();
    onSwing(() -> viewModel.setBuilding("ROAD"));

    onSwing(() -> find(dialog.getContentPane(), "cancel", JButton.class).doClick());

    onSwing(
        () -> {
          assertEquals(1, cancels);
          assertFalse(viewModel.isBuilding());
          assertTrue(dialog.isShowing());
        });
  }

  @Test
  void closingTheMenuWithItsXStopsPlacing() throws Exception {
    BuildMenuDialog dialog = openDialog();
    onSwing(() -> viewModel.setBuilding("SETTLEMENT"));

    onSwing(
        () -> dialog.dispatchEvent(new WindowEvent(dialog, WindowEvent.WINDOW_CLOSING)));

    onSwing(
        () -> {
          assertFalse(dialog.isShowing());
          assertFalse(viewModel.isBuilding());
          assertEquals(1, cancels);
        });
  }

  @Test
  void theBuildButtonOpensTheMenuAndThenClosesIt() throws Exception {
    JFrame game = new JFrame();
    onSwing(
        () -> {
          game.setSize(1100, 760);
          game.setVisible(true);
        });

    onSwing(() -> BuildMenuDialog.toggle(game, panel));
    onSwing(
        () -> {
          Window menu = SwingUtilities.getWindowAncestor(panel);
          assertTrue(menu instanceof BuildMenuDialog && menu.isShowing(), "open");
          assertEquals(game, menu.getOwner());
          viewModel.setBuilding("CITY");
        });

    onSwing(() -> BuildMenuDialog.toggle(game, panel));
    onSwing(
        () -> {
          assertFalse(SwingUtilities.getWindowAncestor(panel).isShowing(), "closed");
          assertFalse(viewModel.isBuilding(), "closing stopped the placing");
        });

    onSwing(() -> BuildMenuDialog.toggle(game, panel));
    onSwing(() -> assertTrue(SwingUtilities.getWindowAncestor(panel).isShowing(), "open again"));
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
  void itOpensOnTheRightOfTheGameWindow() throws Exception {
    JFrame game = new JFrame();
    onSwing(
        () -> {
          game.setBounds(0, 0, 1100, 760);
          game.setVisible(true);
          BuildMenuDialog.toggle(game, panel);
        });

    onSwing(
        () -> {
          Window menu = SwingUtilities.getWindowAncestor(panel);
          assertTrue(menu.getX() > game.getX() + game.getWidth() / 3, "on the right");
        });
  }

  @Test
  void closeDoesNothingWhenTheMenuIsNotOpen() throws Exception {
    onSwing(() -> BuildMenuDialog.close(panel));

    onSwing(() -> assertEquals(0, cancels));
  }

  @Test
  void anOpenMenuGrowsTallerNotWiderForALongError() throws Exception {
    BuildMenuDialog dialog = openDialog();
    Dimension[] before = new Dimension[1];
    onSwing(() -> before[0] = dialog.getSize());

    onSwing(
        () ->
            viewModel.setError(
                "You do not have enough resources to build a settlement. You need 1 Lumber,"
                    + " 1 Brick, 1 Grain and 1 Wool, so trade at the shop first."));

    onSwing(
        () -> {
          assertEquals(before[0].width, dialog.getWidth());
          assertTrue(dialog.getHeight() > before[0].height);
        });
  }
}
