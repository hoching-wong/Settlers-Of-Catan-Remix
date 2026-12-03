package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Window;
import java.util.Map;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The Rolled Dice window: titled, a fixed size, beside the game, and shown after a roll. */
class RolledDiceDialogTest {
  private final RolledDiceViewModel viewModel = new RolledDiceViewModel();
  private final RolledDicePanel panel = new RolledDicePanel(viewModel, new GameStatusViewModel());

  @AfterEach
  void closeWindows() throws Exception {
    if (!GraphicsEnvironment.isHeadless()) {
      SwingUtilities.invokeAndWait(
          () -> {
            for (Window window : Window.getWindows()) {
              window.dispose();
            }
          });
    }
  }

  private static void onSwing(Runnable task) throws Exception {
    SwingUtilities.invokeAndWait(task);
  }

  private JFrame showGame() throws Exception {
    JFrame game = new JFrame();
    onSwing(
        () -> {
          game.setBounds(0, 0, 1100, 760);
          game.setVisible(true);
        });
    return game;
  }

  @Test
  void withRoomOnTheScreenItOpensLeftOfTheGameWindow() {
    Point corner =
        RolledDiceDialog.besideOrInside(
            new Rectangle(700, 50, 1100, 760),
            new Dimension(440, 360),
            new Rectangle(0, 0, 2560, 1440));

    assertEquals(new Point(700 - RolledDiceDialog.CORNER_GAP - 440, 50 + 72), corner);
  }

  @Test
  void withoutRoomItOpensInsideTheGameWindowsTopLeftCorner() {
    Point corner =
        RolledDiceDialog.besideOrInside(
            new Rectangle(200, 50, 1100, 760),
            new Dimension(440, 360),
            new Rectangle(0, 0, 1512, 982));

    assertEquals(new Point(200 + RolledDiceDialog.CORNER_GAP, 50 + 72), corner);
  }

  @Test
  void isATitledWindowThatCannotBeResizedAndDoesNotBlockTheGame() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    RolledDiceDialog dialog = new RolledDiceDialog(null, panel);

    assertEquals("Rolled Dice", dialog.getTitle());
    assertFalse(dialog.isResizable());
    assertFalse(dialog.isModal());
    assertEquals(JDialog.DISPOSE_ON_CLOSE, dialog.getDefaultCloseOperation());
  }

  @Test
  void nothingOpensBeforeTheDiceAreRolled() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    JFrame game = showGame();

    onSwing(() -> RolledDiceDialog.show(game, panel));

    onSwing(() -> assertNull(SwingUtilities.getWindowAncestor(panel)));
  }

  @Test
  void aRollOpensTheMenuAndAnotherRollKeepsTheSameWindow() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    JFrame game = showGame();
    onSwing(() -> viewModel.setRoll(2, 3, 5, Map.of()));

    onSwing(() -> RolledDiceDialog.show(game, panel));
    Window[] first = new Window[1];
    onSwing(
        () -> {
          first[0] = SwingUtilities.getWindowAncestor(panel);
          assertTrue(first[0] instanceof RolledDiceDialog && first[0].isShowing());
          assertSame(game, first[0].getOwner());
        });

    onSwing(() -> RolledDiceDialog.show(game, panel));
    onSwing(() -> assertSame(first[0], SwingUtilities.getWindowAncestor(panel)));
  }

  @Test
  void closeClosesAnOpenMenu() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    JFrame game = showGame();
    onSwing(() -> viewModel.setRoll(2, 3, 5, Map.of()));
    onSwing(() -> RolledDiceDialog.show(game, panel));

    onSwing(() -> RolledDiceDialog.close(panel));

    onSwing(() -> assertFalse(SwingUtilities.getWindowAncestor(panel).isShowing()));
  }
}
