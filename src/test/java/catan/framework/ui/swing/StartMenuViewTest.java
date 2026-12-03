package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.controller.LeaderboardController;
import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.usecase.startgame.StartGameInputData;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTextField;
import org.junit.jupiter.api.Test;

/** The first screen: Play, Rules and Leaderboard stacked in the middle. No window is opened. */
class StartMenuViewTest {

  private final List<StartGameInputData> started = new ArrayList<>();
  private final GameSetupPanel setup =
      new GameSetupPanel(
          new StartMenuViewModel(List.of("Toronto")),
          new StartGameController(started::add),
          Runnable::run);
  private final StartMenuView view = new StartMenuView(setup);

  private JButton button(String name) {
    return find(view, name, JButton.class);
  }

  private void showLeaderboardButton() {
    view.setLeaderboard(new LeaderboardController(data -> {}), window -> {});
  }

  private void layOut() {
    view.setSize(1000, 800);
    view.doLayout();
  }

  @Test
  void showsPlayRulesAndLeaderboard() {
    showLeaderboardButton();

    assertEquals("Play", button("play").getText());
    assertEquals("Rules", button("rules").getText());
    assertEquals("Leaderboard", button("leaderboard").getText());
    assertTrue(button("play").isVisible());
    assertTrue(button("rules").isVisible());
    assertTrue(button("leaderboard").isVisible());
  }

  @Test
  void theButtonsAreStackedInThatOrder() {
    showLeaderboardButton();
    layOut();

    JButton play = button("play");
    JButton rules = button("rules");
    JButton leaderboard = button("leaderboard");

    assertTrue(play.getY() + play.getHeight() <= rules.getY(), "Rules is below Play");
    assertTrue(rules.getY() + rules.getHeight() <= leaderboard.getY(), "Leaderboard is last");
    assertEquals(play.getX(), rules.getX());
    assertEquals(play.getX(), leaderboard.getX());
  }

  @Test
  void theButtonsAreTheSameSizeAndInTheMiddle() {
    showLeaderboardButton();
    layOut();

    for (String name : List.of("play", "rules", "leaderboard")) {
      JButton button = button(name);
      assertEquals(StartMenuView.BUTTON_SIZE, button.getSize(), name);

      int middle = button.getX() + button.getWidth() / 2;
      assertTrue(Math.abs(middle - view.getWidth() / 2) <= 1, name + " is centred");
    }

    int top = button("play").getY();
    int bottom = button("leaderboard").getY() + button("leaderboard").getHeight();
    assertTrue(top > 0 && bottom < view.getHeight(), "the column is away from the edges");
  }

  @Test
  void theMenuHasNoGameSetupFormOfItsOwn() {
    assertNull(find(view, "name1", JTextField.class));
    assertNull(find(view, "start", JButton.class));
  }

  @Test
  void playOpensTheSetupFormAndStartsNoGame() {
    List<Window> opened = new ArrayList<>();
    view.setSetupOpener(opened::add);

    button("play").doClick();

    assertEquals(1, opened.size());
    assertNull(opened.get(0), "the menu is not inside a window in this test");
    assertTrue(started.isEmpty());
  }

  @Test
  void playOpensOverTheWindowThatHoldsTheMenu() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    List<Window> opened = new ArrayList<>();
    JFrame frame = new JFrame();
    try {
      frame.add(view);
      view.setSetupOpener(opened::add);

      button("play").doClick();

      assertSame(frame, opened.get(0));
    } finally {
      frame.dispose();
    }
  }

  @Test
  void rejectsNulls() {
    assertThrows(NullPointerException.class, () -> new StartMenuView(null));
    assertThrows(NullPointerException.class, () -> view.setSetupOpener(null));
  }
}
