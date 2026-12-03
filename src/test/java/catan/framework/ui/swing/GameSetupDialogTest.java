package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The window Play opens. Needs a display; skipped without one. */
class GameSetupDialogTest {

  private final StartMenuViewModel viewModel = new StartMenuViewModel(List.of("Toronto"));
  private final GameSetupPanel panel =
      new GameSetupPanel(viewModel, new StartGameController(data -> {}), Runnable::run);

  @BeforeEach
  void needsDisplay() {
    assumeFalse(GraphicsEnvironment.isHeadless());
  }

  @Test
  void isFixedSizeModalWindowTitledGameSetup() {
    GameSetupDialog dialog = new GameSetupDialog(null, panel);

    try {
      assertEquals("Game Setup", dialog.getTitle());
      assertTrue(dialog.isModal());
      assertFalse(dialog.isResizable());
      assertSame(dialog, SwingUtilities.getWindowAncestor(panel));
      assertEquals(JDialog.DISPOSE_ON_CLOSE, dialog.getDefaultCloseOperation());
      assertNotNull(find(dialog.getContentPane(), "start", JButton.class));
    } finally {
      dialog.dispose();
    }
  }

  @Test
  void closesOnceGameStarts() throws Exception {
    AtomicReference<GameSetupDialog> created = new AtomicReference<>();
    SwingUtilities.invokeAndWait(
        () -> {
          GameSetupDialog dialog = new GameSetupDialog(null, panel);
          dialog.setModalityType(Dialog.ModalityType.MODELESS);
          dialog.setVisible(true);
          created.set(dialog);
        });

    try {
      SwingUtilities.invokeAndWait(
          () -> viewModel.setGameStarted(List.of("Ann", "Bob"), "Toronto", "", ""));
      SwingUtilities.invokeAndWait(() -> {});

      assertFalse(created.get().isDisplayable());
    } finally {
      SwingUtilities.invokeAndWait(created.get()::dispose);
    }
  }

  @Test
  void anErrorKeepsTheWindowOpen() throws Exception {
    AtomicReference<GameSetupDialog> created = new AtomicReference<>();
    SwingUtilities.invokeAndWait(
        () -> {
          GameSetupDialog dialog = new GameSetupDialog(null, panel);
          dialog.setModalityType(Dialog.ModalityType.MODELESS);
          dialog.setVisible(true);
          created.set(dialog);
        });

    try {
      SwingUtilities.invokeAndWait(() -> viewModel.setError("Player 2 needs a name."));
      SwingUtilities.invokeAndWait(() -> {});

      assertTrue(created.get().isDisplayable());
    } finally {
      SwingUtilities.invokeAndWait(created.get()::dispose);
    }
  }

  @Test
  void growsToShowEveryNameFieldAndShrinksBack() throws Exception {
    AtomicReference<GameSetupDialog> created = new AtomicReference<>();
    SwingUtilities.invokeAndWait(() -> created.set(new GameSetupDialog(null, panel)));
    GameSetupDialog dialog = created.get();

    try {
      AtomicInteger twoPlayers = new AtomicInteger();
      AtomicInteger fourPlayers = new AtomicInteger();
      SwingUtilities.invokeAndWait(
          () -> {
            twoPlayers.set(dialog.getHeight());
            find(panel, "playerCount", JComboBox.class).setSelectedItem(4);
            fourPlayers.set(dialog.getHeight());
            assertTrue(find(panel, "name4", JTextField.class).isVisible());
            assertStartButtonIsInside(dialog);

            find(panel, "playerCount", JComboBox.class).setSelectedItem(2);
          });

      assertTrue(fourPlayers.get() > twoPlayers.get(), "the window grew for 4 name fields");
      SwingUtilities.invokeAndWait(() -> assertEquals(twoPlayers.get(), dialog.getHeight()));
    } finally {
      SwingUtilities.invokeAndWait(dialog::dispose);
    }
  }

  @Test
  void growsWhenAnErrorWrapsOntoTwoLines() throws Exception {
    AtomicReference<GameSetupDialog> created = new AtomicReference<>();
    SwingUtilities.invokeAndWait(() -> created.set(new GameSetupDialog(null, panel)));
    GameSetupDialog dialog = created.get();

    try {
      AtomicInteger before = new AtomicInteger();
      SwingUtilities.invokeAndWait(() -> before.set(dialog.getHeight()));

      SwingUtilities.invokeAndWait(
          () ->
              viewModel.setError(
                  "Player names must be different: \"WWWWWWWWWWWWWWWWWWWW\" is used twice."));
      SwingUtilities.invokeAndWait(
          () -> {
            assertTrue(dialog.getHeight() > before.get(), "the window grew for the error");
            assertStartButtonIsInside(dialog);
          });
    } finally {
      SwingUtilities.invokeAndWait(dialog::dispose);
    }
  }

  /** Checks that the whole Start Game button, with its margin, is inside the window. */
  private static void assertStartButtonIsInside(GameSetupDialog dialog) {
    dialog.validate();
    JButton start = find(dialog.getContentPane(), "start", JButton.class);
    Container content = dialog.getContentPane();
    Rectangle bounds =
        SwingUtilities.convertRectangle(start.getParent(), start.getBounds(), content);
    assertTrue(bounds.y + bounds.height < content.getHeight(), "Start Game is cut off");
  }

  @Test
  void closedWindowIsNotCalledBackByTheForm() throws Exception {
    AtomicReference<GameSetupDialog> created = new AtomicReference<>();
    SwingUtilities.invokeAndWait(() -> created.set(new GameSetupDialog(null, panel)));
    GameSetupDialog closed = created.get();

    SwingUtilities.invokeAndWait(
        () -> {
          closed.dispose();
          // A changed size used to pack the closed window, which brought it back to life.
          find(panel, "playerCount", JComboBox.class).setSelectedItem(4);
          viewModel.setError("Player 2 needs a name.");
        });
    SwingUtilities.invokeAndWait(() -> {});

    assertFalse(closed.isDisplayable(), "the closed window stays closed");
  }

  @Test
  void closingAnOldWindowAgainKeepsTheNewWindowConnected() throws Exception {
    AtomicReference<GameSetupDialog> first = new AtomicReference<>();
    AtomicReference<GameSetupDialog> second = new AtomicReference<>();
    SwingUtilities.invokeAndWait(
        () -> {
          first.set(new GameSetupDialog(null, panel));
          first.get().dispose();
          second.set(new GameSetupDialog(null, panel));
          second.get().setModalityType(Dialog.ModalityType.MODELESS);
          second.get().setVisible(true);
          first.get().dispose();
        });

    try {
      SwingUtilities.invokeAndWait(
          () -> viewModel.setGameStarted(List.of("Ann", "Bob"), "Toronto", "", ""));
      SwingUtilities.invokeAndWait(() -> {});

      assertFalse(second.get().isDisplayable(), "the open window still closes on a game start");
    } finally {
      SwingUtilities.invokeAndWait(second.get()::dispose);
    }
  }

  @Test
  void theSameFormCanBeOpenedAgain() {
    GameSetupDialog first = new GameSetupDialog(null, panel);
    first.dispose();

    GameSetupDialog second = new GameSetupDialog(null, panel);
    try {
      assertSame(second, SwingUtilities.getWindowAncestor(panel));
    } finally {
      second.dispose();
    }
  }

  @Test
  void rejectsNullPanel() {
    assertThrows(NullPointerException.class, () -> new GameSetupDialog(null, null));
  }
}
