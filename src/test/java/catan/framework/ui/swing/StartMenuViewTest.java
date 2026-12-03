package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.controller.LeaderboardController;
import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.usecase.startgame.StartGameInputData;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import org.junit.jupiter.api.Test;

/**
 * The first screen: the title near the top and Play, Rules and Leaderboard stacked in the middle.
 * No window is opened.
 */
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

  /** The red of the sky at the top of the photo behind the menu. */
  private static final Color SKY_RED = new Color(0xC41E26);

  /** How much lighter one colour is than another, from 1 (the same) to 21 (white on black). */
  private static double contrast(Color first, Color second) {
    double lighter = Math.max(luminance(first), luminance(second));
    double darker = Math.min(luminance(first), luminance(second));
    return (lighter + 0.05) / (darker + 0.05);
  }

  private static double luminance(Color colour) {
    float[] parts = colour.getRGBColorComponents(null);
    double[] linear = new double[3];
    for (int i = 0; i < 3; i++) {
      linear[i] =
          parts[i] <= 0.03928 ? parts[i] / 12.92 : Math.pow((parts[i] + 0.055) / 1.055, 2.4);
    }
    return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2];
  }

  private JLabel title() {
    return find(view, "menuTitle", JLabel.class);
  }

  @Test
  void theTitleIsCatanRemix() {
    assertEquals("Catan Remix", title().getText());
  }

  @Test
  void theTitleIsBigAndBold() {
    assertTrue(title().getFont().getSize2D() >= 48, "big");
    assertTrue(title().getFont().isBold(), "bold");
  }

  @Test
  void theTitleIsAYellowThatStandsOutOnTheRedSky() {
    Color colour = title().getForeground();

    assertEquals(StartMenuView.TITLE_COLOR, colour);
    boolean yellow = colour.getRed() > 200 && colour.getGreen() > 200 && colour.getBlue() < 150;
    assertTrue(yellow, "yellow");
    assertTrue(contrast(colour, SKY_RED) >= 4.5, "contrast " + contrast(colour, SKY_RED));
  }

  @Test
  void theTitleIsNearTheTopAboveTheButtons() {
    showLeaderboardButton();
    layOut();

    JLabel title = title();
    int middle = title.getX() + title.getWidth() / 2;

    assertTrue(title.getY() < view.getHeight() / 4, "in the top quarter");
    assertTrue(title.getY() + title.getHeight() <= button("play").getY(), "above the buttons");
    assertTrue(Math.abs(middle - view.getWidth() / 2) <= 1, "centred");
  }

  @Test
  void theButtonsStayInTheMiddleOfTheSpaceBelowTheTitle() {
    showLeaderboardButton();
    layOut();

    int spaceTop = title().getY() + title().getHeight();
    int spaceBottom = view.getHeight() - view.getInsets().bottom;
    int columnTop = button("play").getY();
    int columnBottom = button("leaderboard").getY() + button("leaderboard").getHeight();

    int above = columnTop - spaceTop;
    int below = spaceBottom - columnBottom;
    assertTrue(Math.abs(above - below) <= 2, above + " above and " + below + " below");
  }

  @Test
  void thePhotoCreditIsHiddenUntilItIsShown() {
    assertFalse(find(view, "backgroundCredit", JPanel.class).isVisible());

    view.showBackgroundCredit();

    assertTrue(find(view, "backgroundCredit", JPanel.class).isVisible());
  }

  @Test
  void thePhotoCreditNamesTheArtist() {
    String credit = find(view, "backgroundCreditText", JLabel.class).getText();

    assertTrue(credit.contains("sergsev"), credit);
    assertTrue(credit.contains("u/sergsev on Reddit"), credit);
  }

  @Test
  void thePhotoCreditIsInTheBottomRightCorner() {
    view.showBackgroundCredit();
    layOut();

    JPanel credit = find(view, "backgroundCredit", JPanel.class);
    int rightGap = view.getWidth() - (credit.getX() + credit.getWidth());
    int bottomGap = view.getHeight() - (credit.getY() + credit.getHeight());

    // The layout can leave a spare pixel when it shares out the height.
    assertTrue(Math.abs(rightGap - view.getInsets().right) <= 1, "right gap " + rightGap);
    assertTrue(Math.abs(bottomGap - view.getInsets().bottom) <= 1, "bottom gap " + bottomGap);
  }

  @Test
  void theMenuIsSeeThroughSoThePhotoShows() {
    assertFalse(view.isOpaque());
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
