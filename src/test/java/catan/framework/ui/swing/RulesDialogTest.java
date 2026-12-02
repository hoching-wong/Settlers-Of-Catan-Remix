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
import catan.entity.Settlement;
import catan.entity.StructureType;
import catan.entity.Vertex;
import catan.usecase.resourceshop.ResourceShopInteractor;
import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;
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
  void playerCountAndWinningPointsMatchGame() {
    assertRulesSay(Game.MIN_PLAYERS + " to " + Game.MAX_PLAYERS + " players");
    assertRulesSay("reach " + Game.WINNING_POINTS + " points");
  }

  @Test
  void pointsPerPieceMatchTheEntities() {
    Player player = new Player("Ann");
    int settlement = new Settlement(player, new Vertex(0)).getVictoryPoints();
    int city = new City(player, new Vertex(1)).getVictoryPoints();
    player.setHasLongestRoad(true);
    int longestRoad = player.getVictoryPoints();

    assertRulesSay(
        "Settlement = "
            + settlement
            + " point, city = "
            + city
            + " points, Longest Road = "
            + longestRoad
            + " points");
  }

  @Test
  void longestRoadMatchesLongestRoadCalculator() {
    assertRulesSay("at least " + LongestRoadCalculator.MIN_ROAD_LENGTH + " segments to get");
    assertRulesSay(
        "If nobody has a road of at least "
            + LongestRoadCalculator.MIN_ROAD_LENGTH
            + " segments, nobody holds the bonus");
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
  void sevenAndSpacingRulesAreStated() {
    assertRulesSay("A roll of 7 produces nothing");
    assertRulesSay("at least 2 edges");
  }

  @Test
  void isModalDialogShowingTheRulesReadOnly() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    RulesDialog dialog = new RulesDialog(null);

    assertEquals("Game Rules", dialog.getTitle());
    assertTrue(dialog.isModal());
    assertFalse(dialog.isResizable());
    JTextArea text = find(dialog.getContentPane(), "rulesText", JTextArea.class);
    assertNotNull(text);
    assertEquals(RulesDialog.RULES, text.getText());
    assertFalse(text.isEditable());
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
    assertEquals(
        BorderLayout.NORTH,
        ((BorderLayout) dialog.getContentPane().getLayout()).getConstraints(heading));
    dialog.dispose();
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
