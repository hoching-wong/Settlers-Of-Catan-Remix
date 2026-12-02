package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.viewmodel.LeaderboardViewModel;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Builds the dialog but never opens it. Skipped where there is no display. */
class LeaderboardDialogTest {

  private final LeaderboardPanel panel = new LeaderboardPanel(new LeaderboardViewModel());

  @BeforeEach
  void needsDisplay() {
    assumeFalse(GraphicsEnvironment.isHeadless());
  }

  @Test
  void isModalDialogTitledLeaderboardHoldingThePanel() {
    LeaderboardDialog dialog = new LeaderboardDialog(null, panel);

    assertEquals("Leaderboard", dialog.getTitle());
    assertTrue(dialog.isModal());
    assertSame(dialog, SwingUtilities.getWindowAncestor(panel));
    dialog.dispose();
  }

  @Test
  @Timeout(20)
  void openShowsTheDialogUntilItIsClosed() throws Exception {
    LeaderboardDialog dialog = new LeaderboardDialog(null, panel);
    AtomicBoolean wasShowing = new AtomicBoolean();
    // open() blocks until the dialog is closed, so another thread closes it once it is on screen.
    Thread closer =
        new Thread(
            () -> {
              long giveUp = System.currentTimeMillis() + 10_000;
              while (!dialog.isShowing() && System.currentTimeMillis() < giveUp) {
                try {
                  Thread.sleep(10);
                } catch (InterruptedException e) {
                  Thread.currentThread().interrupt();
                  break;
                }
              }
              wasShowing.set(dialog.isShowing());
              SwingUtilities.invokeLater(dialog::dispose);
            });
    closer.start();

    dialog.open();
    closer.join();

    assertTrue(wasShowing.get());
    assertFalse(dialog.isShowing());
  }

  @Test
  void theCloseButtonDisposesTheDialog() {
    LeaderboardDialog dialog = new LeaderboardDialog(null, panel);
    JButton close = find(dialog.getContentPane(), "close", JButton.class);

    assertNotNull(close);
    close.doClick();

    assertFalse(dialog.isDisplayable());
  }
}
