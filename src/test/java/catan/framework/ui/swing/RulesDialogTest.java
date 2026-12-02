package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.entity.BuildCost;
import catan.entity.City;
import catan.entity.Game;
import catan.entity.LongestRoadCalculator;
import catan.entity.Player;
import catan.entity.ResourceType;
import catan.entity.Settlement;
import catan.entity.StandardPieces;
import catan.entity.StructureType;
import catan.entity.TerrainType;
import catan.entity.Tile;
import catan.entity.Vertex;
import catan.entity.WeatherData;
import catan.usecase.resourceshop.ResourceShopInteractor;
import java.awt.Dialog;
import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** Builds the dialog but never opens it. Tests that need a display are skipped without one. */
class RulesDialogTest {

  private static void assertRulesSay(String expected) {
    assertTrue(RulesDialog.RULES.contains(expected), () -> "The rules should say: " + expected);
  }

  /** For example "City: 2 Grain + 3 Ore", built from the real cost. */
  private static String costLine(String name, StructureType type) {
    return name
        + ": "
        + BuildCost.of(type).entrySet().stream()
            .map(e -> e.getValue() + " " + capitalise(e.getKey().name()))
            .collect(Collectors.joining(" + "));
  }

  private static String capitalise(String word) {
    return word.charAt(0) + word.substring(1).toLowerCase(Locale.ROOT);
  }

  @Test
  void rulesCoverEveryPartOfTheGame() {
    for (String section :
        new String[] {
          "GOAL OF THE GAME",
          "THE BOARD",
          "SETUP",
          "YOUR TURN",
          "BUILDING COSTS",
          "WEATHER BONUS",
          "RESOURCE SHOP",
          "LONGEST ROAD",
          "WINNING"
        }) {
      assertRulesSay(section);
    }
  }

  @Test
  void buildCostsMatchBuildCost() {
    assertRulesSay(costLine("Road", StructureType.ROAD));
    assertRulesSay(costLine("Settlement", StructureType.SETTLEMENT));
    assertRulesSay(costLine("City", StructureType.CITY));
  }

  @Test
  void nameRulesMatchTheStartMenu() {
    assertRulesSay("unique name of at most 20 characters, including spaces");
    assertRulesSay("Leading and trailing spaces are removed.");
  }

  @Test
  void playerCountAndWinningPointsMatchGame() {
    assertRulesSay(Game.MIN_PLAYERS + " to " + Game.MAX_PLAYERS + " players");
    assertRulesSay("reach " + Game.WINNING_POINTS + " victory points");
    assertRulesSay("\nThe first player to reach " + Game.WINNING_POINTS + " victory points wins");
  }

  @Test
  void pointsPerPieceMatchTheEntities() {
    Player player = new Player("Ann");
    int settlement = new Settlement(player, new Vertex(0)).getVictoryPoints();
    int city = new City(player, new Vertex(1)).getVictoryPoints();
    player.setHasLongestRoad(true);
    int longestRoad = player.getVictoryPoints();

    assertRulesSay("- Settlement: " + settlement + " victory point\n");
    assertRulesSay("- City: " + city + " victory points\n");
    assertRulesSay("- Longest Road: " + longestRoad + " victory points\n");
    assertRulesSay("Worth " + settlement + " victory point.");
    assertRulesSay("Worth " + city + " victory points");
    assertRulesSay("gets " + longestRoad + " bonus points");
  }

  @Test
  void longestRoadMatchesLongestRoadCalculator() {
    assertRulesSay("at least " + LongestRoadCalculator.MIN_ROAD_LENGTH + " segments long");
    assertRulesSay(
        "If nobody has a road of at least "
            + LongestRoadCalculator.MIN_ROAD_LENGTH
            + " segments, nobody gets the bonus");
    assertRulesSay("If players tie for the longest road and none of them holds it, nobody gets it");
    assertRulesSay("A tie keeps it with the current holder");
  }

  @Test
  void resourceShopMatchesResourceShopInteractor() {
    assertRulesSay(
        "trade "
            + ResourceShopInteractor.OFFERED_AMOUNT
            + " of one resource for "
            + ResourceShopInteractor.REQUESTED_AMOUNT
            + " of a different resource");
    assertRulesSay("after rolling");
    assertRulesSay("not during setup or after the game ends");
  }

  @Test
  void theBoardListsEveryResourceAndThatTheDesertGivesNothing() {
    String board = RulesDialog.RULES.split("THE BOARD\n", 2)[1].split("\n\n", 2)[0];

    for (ResourceType resource : ResourceType.values()) {
      assertTrue(board.contains("- " + capitalise(resource.name()) + "\n"), resource.name());
    }
    assertEquals(null, Tile.resourceFor(TerrainType.DESERT));
    assertTrue(board.contains("The desert tile in the middle produces nothing."));
  }

  @Test
  void numberTokensMatchTheStandardPieces() {
    List<Integer> tokens = StandardPieces.tokenPool();
    int lowest = tokens.stream().min(Integer::compare).orElseThrow();
    int highest = tokens.stream().max(Integer::compare).orElseThrow();

    assertFalse(tokens.contains(7), "no tile has a 7");
    assertEquals(StandardPieces.resourceTerrainPool().size(), tokens.size(), "the desert has none");
    assertRulesSay(
        "Each resource tile has a number from " + lowest + " to " + highest + ", excluding 7.");
    assertRulesSay("The desert has no number.");
  }

  @Test
  void diceOddsMatchTwoSixSidedDice() {
    // How many of the 36 ways two dice can land give each total.
    int[] ways = new int[13];
    for (int first = 1; first <= 6; first++) {
      for (int second = 1; second <= 6; second++) {
        ways[first + second]++;
      }
    }

    for (int total = 2; total <= 12; total++) {
      if (total == 7) {
        continue;
      }
      assertTrue(ways[7] > ways[total], "7 is rolled most");
      assertTrue(ways[6] >= ways[total] && ways[8] >= ways[total], "6 and 8 come next");
      assertTrue(ways[2] <= ways[total] && ways[12] <= ways[total], "2 and 12 are the least");
    }
    assertRulesSay("Although 7 is the most frequently rolled number, it does not produce any");
    assertRulesSay("6 and 8 are rolled most often, while 2 and 12 are rolled least often");
  }

  @Test
  void everyWeatherShowsTheResourceItDoubles() {
    for (int code : new int[] {0, 2, 61, 71, 95}) {
      WeatherData weather = WeatherData.fromWmoCode(code);
      assertRulesSay(
          capitalise(weather.getCondition().name())
              + ": "
              + capitalise(weather.getBonusResource().name())
              + " ×"
              + weather.getMultiplier()
              + "\n");
    }

    WeatherData fog = WeatherData.fromWmoCode(45);
    assertFalse(fog.hasBonus());
    assertRulesSay(capitalise(fog.getCondition().name()) + ": No bonus.");
  }

  @Test
  void sevenAndSpacingRulesAreStated() {
    assertRulesSay("A roll of 7 produces nothing");
    assertRulesSay("at least 2 edges");
  }

  @Test
  void isFixedSizeModalDialogShowingTheRulesAsCards() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    RulesDialog dialog = new RulesDialog(null);

    assertEquals("Game Rules", dialog.getTitle());
    assertTrue(dialog.isModal());
    assertFalse(dialog.isResizable());
    assertNotNull(find(dialog.getContentPane(), "rulesCards", JPanel.class));
    assertNotNull(find(dialog.getContentPane(), "rules-section-Setup", JPanel.class));
    dialog.dispose();
  }

  @Test
  void showsGameRulesTitleAtTheTop() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    RulesDialog dialog = new RulesDialog(null);

    JLabel heading = find(dialog.getContentPane(), "rulesTitle", JLabel.class);
    assertNotNull(heading);
    assertEquals("Game Rules", heading.getText());
    assertTrue(heading.getFont().isBold());
    assertEquals(0, SwingUtilities.convertPoint(heading, 0, 0, dialog.getContentPane()).y);
    dialog.dispose();
  }

  @Test
  void opensScrolledToTheTop() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    // Built on the Swing thread, as the Rules button does: only there does a text area's caret
    // follow its text, which is what used to scroll the window down.
    AtomicReference<RulesDialog> created = new AtomicReference<>();
    SwingUtilities.invokeAndWait(() -> created.set(new RulesDialog(null)));
    RulesDialog dialog = created.get();
    JScrollPane scroll = find(dialog.getContentPane(), "rulesScroll", JScrollPane.class);

    try {
      SwingUtilities.invokeAndWait(
          () -> {
            dialog.setModalityType(Dialog.ModalityType.MODELESS);
            dialog.setVisible(true);
          });
      // The window takes a moment to appear on screen, which is when it used to scroll down.
      for (int i = 0; i < 20; i++) {
        Thread.sleep(50);
        SwingUtilities.invokeAndWait(() -> {});
      }

      AtomicInteger top = new AtomicInteger(-1);
      SwingUtilities.invokeAndWait(() -> top.set(scroll.getViewport().getViewPosition().y));
      assertEquals(0, top.get(), "scrolled down");
    } finally {
      SwingUtilities.invokeAndWait(dialog::dispose);
    }
  }

  @Test
  void theCloseButtonDisposesTheDialog() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    RulesDialog dialog = new RulesDialog(null);
    JButton close = find(dialog.getContentPane(), "close", JButton.class);

    assertNotNull(close);
    close.doClick();

    assertFalse(dialog.isDisplayable());
  }
}
