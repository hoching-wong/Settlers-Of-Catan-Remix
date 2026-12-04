package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.GameStatusViewModel.PlayerStatus;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;
import java.util.Map;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * The Rolled Dice window: titled, a fixed size, beside the game, and shown after a roll. The
 * window is made but never shown, so no window appears while the tests run.
 */
class RolledDiceDialogTest {
  private final RolledDiceViewModel viewModel = new RolledDiceViewModel();
  private final GameStatusViewModel players = new GameStatusViewModel();
  private final RolledDicePanel panel = new RolledDicePanel(viewModel, players);
  private RolledDiceDialog dialog;

  @AfterEach
  void close() throws Exception {
    if (!GraphicsEnvironment.isHeadless()) {
      onSwing(
          () -> {
            if (dialog != null) {
              dialog.dispose();
            }
          });
    }
  }

  /** Runs window work on the Swing thread, where Swing expects it, and waits for it. */
  private static void onSwing(Runnable task) throws Exception {
    SwingUtilities.invokeAndWait(task);
  }

  /** Waits until everything queued on the Swing thread, and anything that queues, has run. */
  private static void settle() {
    SwingTestSupport.flush();
    SwingTestSupport.flush();
  }

  /** Makes the menu's window ready, as opening it would, without showing it. */
  private void openWithoutShowing() throws Exception {
    onSwing(
        () -> {
          dialog = new RolledDiceDialog(null, panel);
          dialog.pack();
        });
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
  void isATitledWindowThatCannotBeResizedAndDoesNotBlockTheGame() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    onSwing(
        () -> {
          dialog = new RolledDiceDialog(null, panel);

          assertEquals("Rolled Dice", dialog.getTitle());
          assertFalse(dialog.isResizable());
          assertFalse(dialog.isModal());
          assertEquals(JDialog.DISPOSE_ON_CLOSE, dialog.getDefaultCloseOperation());
        });
  }


  @Test
  void nothingOpensBeforeTheDiceAreRolled() throws Exception {
    onSwing(() -> RolledDiceDialog.show(null, panel));

    onSwing(() -> assertNull(SwingUtilities.getWindowAncestor(panel)));
  }


  @Test
  void anotherRollUsesTheMenuThatIsAlreadyOpen() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    openWithoutShowing();

    onSwing(
        () -> {
          viewModel.setRoll(2, 3, 5, Map.of());
          RolledDiceDialog.show(null, panel);

          assertSame(dialog, SwingUtilities.getWindowAncestor(panel), "no second window");
        });
  }


  @Test
  void closeClosesAnOpenMenu() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    openWithoutShowing();

    onSwing(() -> RolledDiceDialog.close(panel));
    settle();

    onSwing(() -> assertFalse(dialog.isDisplayable()));
  }


  @Test
  void anOpenMenuGrowsTallerWhenMorePlayersAreListed() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    onSwing(
        () ->
            players.setStatus(
                List.of(
                    new PlayerStatus("Ann", 0, Map.of()), new PlayerStatus("Bob", 0, Map.of())),
                "Ann",
                "Sunny",
                "Lumber x2"));
    openWithoutShowing();
    int[] twoPlayers = new int[1];

    onSwing(
        () -> {
          twoPlayers[0] = dialog.getHeight();
          players.setStatus(
              List.of(
                  new PlayerStatus("Ann", 0, Map.of()),
                  new PlayerStatus("Bob", 0, Map.of()),
                  new PlayerStatus("Cat", 0, Map.of()),
                  new PlayerStatus("Dan", 0, Map.of())),
              "Ann",
              "Sunny",
              "Lumber x2");
        });
    settle();

    onSwing(() -> assertTrue(dialog.getHeight() > twoPlayers[0]));
  }

}
