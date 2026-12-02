package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel.Screen;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import org.junit.jupiter.api.Test;

/** The Quit button. Quitting and the question are replaced, so nothing closes or opens. */
class QuitBarTest {
  private final ViewManagerModel viewManager = new ViewManagerModel();
  private int quits;
  private final List<Window> asked = new ArrayList<>();
  private boolean answerYes;
  private final QuitBar bar =
      new QuitBar(
          viewManager,
          () -> quits++,
          window -> {
            asked.add(window);
            return answerYes;
          });

  private void pressQuit() {
    find(bar, "quit", JButton.class).doClick();
  }

  @Test
  void hasQuitButton() {
    JButton quit = find(bar, "quit", JButton.class);
    assertNotNull(quit);
    assertEquals("Quit", quit.getText());
  }

  @Test
  void onTheStartMenuItQuitsWithoutAsking() {
    pressQuit();
    assertEquals(1, quits);
    assertTrue(asked.isEmpty());
  }

  @Test
  void onTheVictoryScreenItQuitsWithoutAsking() {
    viewManager.setActiveScreen(Screen.GAME_OVER);
    pressQuit();
    assertEquals(1, quits);
    assertTrue(asked.isEmpty());
  }

  @Test
  void duringGameItAsksAndQuitsOnYes() {
    viewManager.setActiveScreen(Screen.GAME);
    answerYes = true;

    pressQuit();

    assertEquals(1, asked.size());
    assertNull(asked.get(0), "the bar is not inside a window in this test");
    assertEquals(1, quits);
  }

  @Test
  void duringGameNoKeepsPlaying() {
    viewManager.setActiveScreen(Screen.GAME);
    answerYes = false;

    pressQuit();

    assertEquals(1, asked.size());
    assertEquals(0, quits);
    assertEquals(Screen.GAME, viewManager.getActiveScreen());
  }

  @Test
  void theCloseButtonListenerUsesTheSameCheck() {
    viewManager.setActiveScreen(Screen.GAME);

    answerYes = false;
    bar.closeButtonListener().windowClosing(null); // the listener does not read the event
    assertEquals(0, quits);

    answerYes = true;
    bar.closeButtonListener().windowClosing(null); // the listener does not read the event
    assertEquals(1, quits);
    assertEquals(2, asked.size());
  }

  @Test
  void rejectsNulls() {
    assertThrows(NullPointerException.class, () -> new QuitBar(null, () -> {}));
    assertThrows(NullPointerException.class, () -> new QuitBar(viewManager, null));
    assertThrows(NullPointerException.class, () -> new QuitBar(viewManager, () -> {}, null));
  }
}
