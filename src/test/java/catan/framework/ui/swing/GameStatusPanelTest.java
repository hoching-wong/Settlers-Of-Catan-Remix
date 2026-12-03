package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.GameStatusViewModel.PlayerStatus;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the game overview and its responses to view model updates. */
class GameStatusPanelTest {
  private final GameStatusViewModel status = new GameStatusViewModel();
  private final StartMenuViewModel menu = new StartMenuViewModel(List.of("Toronto", "London"));
  private final PlayerStatus alice = new PlayerStatus("Alice", 2, Map.of("LUMBER", 3));
  private final PlayerStatus bob = new PlayerStatus("Bob", 1, Map.of());
  private final PlayerStatus longName = new PlayerStatus("WWWWWWWWWWWWWWWWWWWW", 0, Map.of());
  private GameStatusPanel panel;

  @BeforeEach
  void setUp() throws Exception {
    SwingUtilities.invokeAndWait(() -> panel = new GameStatusPanel(status, menu));
  }

  @Test
  void displaysInitialState() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      assertNotNull(findLabel(panel, "Game Overview"));
      assertNotNull(findLabel(panel, "Unavailable"));
      assertNotNull(findLabel(panel, "No Bonus"));
      assertNull(findNamed(panel, "player-card-Alice"));
    });
  }

  @Test
  void cityUpdatesAndResets() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      menu.setGameStarted(List.of("Alice", "Bob"), "Toronto", "", "");
      assertNotNull(findLabel(panel, "Toronto"));

      menu.setGameStarted(List.of("Alice", "Bob"), "London", "", "");
      assertNotNull(findLabel(panel, "London"));
      assertNull(findLabel(panel, "Toronto"));

      menu.reset();
      assertNull(findLabel(panel, "London"));
    });
  }

  @Test
  void displaysPlayerResourcesAndUpdatesCurrentTurn() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, bob), "Alice", "Weather: Sunny", "Bonus: Lumber x2");

      final Component aliceCard = findNamed(panel, "player-card-Alice");
      assertNotNull(aliceCard);
      assertNotNull(findLabel(aliceCard, "Current Turn"));
      assertEquals("2", ((JLabel) findNamed(aliceCard, "victory-points-value")).getText());
      assertEquals("3", resourceCount(aliceCard, "LUMBER"));
      assertEquals("0", resourceCount(aliceCard, "ORE"));
      assertNull(findLabel(findNamed(panel, "player-card-Bob"), "Current Turn"));

      PlayerStatus updated = new PlayerStatus("Alice", 3, Map.of("LUMBER", 1));
      status.setStatus(List.of(updated, bob), "Bob", "Weather: Sunny", "Bonus: Lumber x2");

      final Component updatedCard = findNamed(panel, "player-card-Alice");
      assertNotNull(updatedCard);
      assertEquals("3", ((JLabel) findNamed(updatedCard, "victory-points-value")).getText());
      assertEquals("1", resourceCount(updatedCard, "LUMBER"));
      assertNull(findLabel(updatedCard, "Current Turn"));
      assertNotNull(findLabel(findNamed(panel, "player-card-Bob"), "Current Turn"));
    });
  }

  @Test
  void displaysErrorAndClearsItAfterSuccess() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setError("No game is in progress.");
      assertNotNull(findLabel(panel, "No game is in progress."));

      status.setStatus(List.of(alice, bob), "Alice", "Weather: Fog", "Bonus: None");
      assertNull(findLabel(panel, "No game is in progress."));
      assertNotNull(findLabel(panel, "Fog"));
    });
  }

  @Test
  void ignoresUnrelatedEvents() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, bob), "Alice", "Weather: Sunny", "Bonus: Lumber x2");
      final Component card = findNamed(panel, "player-card-Alice");
      assertNotNull(card);

      menu.setError("Invalid city");
      panel.propertyChange(new PropertyChangeEvent(status, "unrelated", null, null));
      panel.propertyChange(new PropertyChangeEvent(new Object(), "status", null, null));

      assertSame(card, findNamed(panel, "player-card-Alice"));
      assertNull(findLabel(panel, "Invalid city"));
    });
  }

  @Test
  void refreshesAfterUpdateOutsideSwingThread() throws Exception {
    assertFalse(SwingUtilities.isEventDispatchThread());
    status.setStatus(List.of(alice, bob), "Bob", "Weather: Cloudy", "Bonus: Brick x2");

    SwingUtilities.invokeAndWait(() -> {
      assertNotNull(findLabel(panel, "Cloudy"));
      assertNotNull(findLabel(panel, "Brick ×2"));
      assertNotNull(findLabel(findNamed(panel, "player-card-Bob"), "Current Turn"));
    });
  }

  @Test
  void unknownBonusDoesNotDisplayResourceIcon() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice), "Alice", "Weather: Sunny", "Bonus: Unknown x2");

      JLabel label = findLabel(panel, "Unknown ×2");
      assertNotNull(label);
      assertNull(label.getIcon());
    });
  }

  @Test
  void displaysAndPaintsWeatherAndBonusIcons() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final String[] conditions = {"Sunny", "Cloudy", "Rainy", "Snowy", "Stormy", "Fog", "None"};
      final String[] bonuses = {"Lumber", "Brick", "Grain", "Wool", "Ore", "None", "None"};
      for (int index = 0; index < conditions.length; index++) {
        final String weather = conditions[index];
        final String bonus = bonuses[index];
        String bonusText = "Bonus: None";
        if (!"None".equals(bonus)) {
          bonusText = "Bonus: " + bonus + " x2";
        }
        status.setStatus(List.of(alice), "Alice", "Weather: " + weather, bonusText);

        if ("None".equals(weather)) {
          assertNotNull(findLabel(panel, "Unavailable"));
        } else {
          assertNotNull(findLabel(panel, weather));
        }
        assertIconPaints(findLabel(panel, "Weather"));
        if ("None".equals(bonus)) {
          JLabel label = findLabel(panel, "No Bonus");
          assertNotNull(label);
          assertNull(label.getIcon());
        } else {
          assertIconPaints(findLabel(panel, bonus + " ×2"));
        }
      }
    });
  }

  @Test
  void replacesLongestRoadPanel() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final LongestRoadPanel first = new LongestRoadPanel(new LongestRoadViewModel());
      final LongestRoadPanel second = new LongestRoadPanel(new LongestRoadViewModel());
      panel.setLongestRoadPanel(first);
      final Container parent = first.getParent();
      assertNotNull(parent);

      panel.setLongestRoadPanel(second);

      assertNull(first.getParent());
      assertSame(parent, second.getParent());
    });
  }

  @Test
  void shortNamesKeepTheDefaultSize() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, bob), "Alice", "Weather: Sunny", "Bonus: Lumber x2");

      assertEquals(
          new Dimension(GameStatusPanel.DEFAULT_WIDTH, GameStatusPanel.DEFAULT_HEIGHT),
          panel.getPreferredSize());
    });
  }

  @Test
  void twentyCharacterNameAndCurrentTurnBadgeAreNotCutOff() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, longName), longName.playerName(), "", "");

      assertTrue(panel.getPreferredSize().width > GameStatusPanel.DEFAULT_WIDTH);
      layOutAtPreferredSize(panel);

      Component card = findNamed(panel, "player-card-" + longName.playerName());
      assertFullyShown(findLabel(card, longName.playerName()));
      assertFullyShown(findLabel(card, "Current Turn"));
    });
  }

  @Test
  void theWidthStaysTheSameWhenTheTurnPasses() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, longName), "Alice", "", "");
      final int width = panel.getPreferredSize().width;

      status.setStatus(List.of(alice, longName), longName.playerName(), "", "");

      assertEquals(width, panel.getPreferredSize().width);
    });
  }

  @Test
  void theLongestRoadHolderNameFitsAndKeepsTheWidth() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final LongestRoadViewModel road = new LongestRoadViewModel();
      panel.setLongestRoadPanel(new LongestRoadPanel(road));
      status.setStatus(List.of(alice, longName), "Alice", "", "");
      final int width = panel.getPreferredSize().width;

      road.updateState(longName.playerName(), 6);
      assertEquals(width, panel.getPreferredSize().width);

      layOutAtPreferredSize(panel);
      assertFullyShown((JLabel) findNamed(panel, "longest-road-holder"));
    });
  }

  @Test
  void aTwentyCharacterLongestRoadHolderNeedsNoMoreRoomThanThePlayerCards() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, longName), "Alice", "", "");
      final int cardsOnly = panel.getPreferredSize().width;

      panel.setLongestRoadPanel(new LongestRoadPanel(new LongestRoadViewModel()));

      // The overview is as wide as the cards make it, so it does not jump wider later on.
      assertEquals(cardsOnly, panel.getPreferredSize().width);
    });
  }

  @Test
  void cardsStayInsideThePanelWhenItIsNarrowerThanItWants() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, longName), longName.playerName(), "", "");
      panel.setSize(GameStatusPanel.DEFAULT_WIDTH, GameStatusPanel.DEFAULT_HEIGHT);
      layOutAll(panel);

      Component card = findNamed(panel, "player-card-" + longName.playerName());
      JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, card);
      assertTrue(card.getWidth() <= viewport.getWidth());
    });
  }

  @Test
  void cityAndWeatherStayOnTheRightOfTheBoxWhenThePanelIsWide() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      menu.setGameStarted(List.of("Alice", longName.playerName()), "Toronto", "", "");
      status.setStatus(List.of(alice, longName), "Alice", "Weather: Sunny", "");
      assertTrue(panel.getPreferredSize().width > GameStatusPanel.DEFAULT_WIDTH);
      layOutAtPreferredSize(panel);

      for (String text : List.of("Toronto", "Sunny")) {
        JLabel label = findLabel(panel, text);
        assertNotNull(label, text);
        assertEquals(SwingConstants.RIGHT, label.getHorizontalAlignment(), text);
        assertEquals(label.getParent().getWidth(), label.getX() + label.getWidth(), text);
      }
    });
  }

  @Test
  void longestRoadRoomIsOnlyReservedAgainWhenThePlayersChange() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final CountingLongestRoadPanel road = new CountingLongestRoadPanel();
      panel.setLongestRoadPanel(road);
      status.setStatus(List.of(alice, bob), "Alice", "", "");
      final int afterFirstStatus = road.reservations;

      status.setStatus(List.of(alice, bob), "Bob", "", "");
      PlayerStatus aliceLater = new PlayerStatus("Alice", 3, Map.of("ORE", 2));
      status.setStatus(List.of(aliceLater, bob), "Alice", "", "");
      assertEquals(afterFirstStatus, road.reservations, "same players, nothing to work out again");

      status.setStatus(List.of(alice, longName), "Alice", "", "");
      assertEquals(afterFirstStatus + 1, road.reservations);
      assertEquals(List.of("Alice", longName.playerName()), road.lastNames);
    });
  }

  @Test
  void newGameWithDifferentPlayersChangesTheWidth() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, longName), "Alice", "", "");
      final int wide = panel.getPreferredSize().width;
      assertTrue(wide > GameStatusPanel.DEFAULT_WIDTH);

      status.setStatus(List.of(alice, bob), "Alice", "", "");
      assertEquals(GameStatusPanel.DEFAULT_WIDTH, panel.getPreferredSize().width);

      status.setStatus(List.of(alice, longName), longName.playerName(), "", "");
      assertEquals(wide, panel.getPreferredSize().width);
    });
  }

  @Test
  void showsOneCardPerPlayerAndOneBadge() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, longName), "Alice", "", "");
      status.setStatus(List.of(alice, longName), longName.playerName(), "", "");

      int cards = 0;
      int headers = 0;
      for (Component card : findAllNamed(panel, "player-card-")) {
        cards++;
        headers += countLabels(card, "Current Turn");
      }
      assertEquals(2, cards);
      assertEquals(1, headers, "only the current player shows the badge");
    });
  }

  @Test
  void cardsAreWideEnoughForTheBadgeWhoeverTakesTheTurn() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(longName, alice), "Alice", "", "");
      final int width = panel.getPreferredSize().width;

      status.setStatus(List.of(longName, alice), longName.playerName(), "", "");
      assertEquals(width, panel.getPreferredSize().width);

      layOutAtPreferredSize(panel);
      Component card = findNamed(panel, "player-card-" + longName.playerName());
      assertFullyShown(findLabel(card, longName.playerName()));
      assertFullyShown(findLabel(card, "Current Turn"));
    });
  }

  private static List<Component> findAllNamed(Component component, String prefix) {
    List<Component> found = new ArrayList<>();
    if (component.getName() != null && component.getName().startsWith(prefix)) {
      found.add(component);
    }
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        found.addAll(findAllNamed(child, prefix));
      }
    }
    return found;
  }

  private static int countLabels(Component component, String text) {
    int count = component instanceof JLabel label && text.equals(label.getText()) ? 1 : 0;
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        count += countLabels(child, text);
      }
    }
    return count;
  }

  /** Counts how often the status panel asks it to make room for names. */
  private static final class CountingLongestRoadPanel extends LongestRoadPanel {
    int reservations;
    List<String> lastNames;

    CountingLongestRoadPanel() {
      super(new LongestRoadViewModel());
    }

    @Override
    public void reserveWidthFor(List<String> names) {
      reservations++;
      lastNames = names;
      super.reserveWidthFor(names);
    }
  }

  @Test
  void sizeSetFromOutsideIsKept() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      status.setStatus(List.of(alice, longName), "Alice", "", "");
      panel.setPreferredSize(new Dimension(200, 300));

      assertEquals(new Dimension(200, 300), panel.getPreferredSize());
    });
  }

  private static void layOutAtPreferredSize(Container container) {
    container.setSize(container.getPreferredSize());
    layOutAll(container);
  }

  private static void layOutAll(Container container) {
    container.doLayout();
    for (Component child : container.getComponents()) {
      if (child instanceof Container childContainer) {
        layOutAll(childContainer);
      }
    }
  }

  /** Checks the label has its full width and is not hidden past the edge of a scroll pane. */
  private static void assertFullyShown(JLabel label) {
    assertNotNull(label);
    assertTrue(
        label.getWidth() >= label.getPreferredSize().width,
        () -> "\"" + label.getText() + "\" is shortened");

    JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, label);
    if (viewport != null) {
      Rectangle bounds =
          SwingUtilities.convertRectangle(label.getParent(), label.getBounds(), viewport);
      assertTrue(
          bounds.x + bounds.width <= viewport.getWidth(),
          () -> "\"" + label.getText() + "\" goes past the edge");
    }
  }

  private static String resourceCount(Component card, String resource) {
    Component block = findNamed(card, "resource-" + resource);
    assertNotNull(block);
    JLabel label = (JLabel) findNamed(block, "resource-count");
    assertNotNull(label);
    return label.getText();
  }

  private static JLabel findLabel(Component component, String text) {
    if (component instanceof JLabel label && text.equals(label.getText())) {
      return label;
    }
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        JLabel result = findLabel(child, text);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }

  private static Component findNamed(Component component, String name) {
    if (name.equals(component.getName())) {
      return component;
    }
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        Component result = findNamed(child, name);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }

  private static void assertIconPaints(JLabel label) {
    assertNotNull(label);
    final Icon icon = label.getIcon();
    assertNotNull(icon);
    final int width = icon.getIconWidth();
    final int height = icon.getIconHeight();
    final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    try {
      icon.paintIcon(label, graphics, 0, 0);
    } finally {
      graphics.dispose();
    }
    int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
    assertTrue(Arrays.stream(pixels).anyMatch(pixel -> pixel != 0));
  }
}
