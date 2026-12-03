package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.framework.ui.swing.RulesContent.Chip;
import catan.framework.ui.swing.RulesContent.Rule;
import catan.framework.ui.swing.RulesContent.Section;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests how the rules are stored and turned into text. */
class RulesContentTest {

  @Test
  void everySectionHasTitleAndRules() {
    Set<String> titles = new HashSet<>();

    for (Section section : RulesContent.SECTIONS) {
      assertFalse(section.title().isBlank());
      assertFalse(section.rules().isEmpty(), section.title());
      assertTrue(titles.add(section.title()), "two sections are called " + section.title());
    }
  }

  @Test
  void everyChipIsKnownResource() {
    for (Section section : RulesContent.SECTIONS) {
      for (Rule rule : section.rules()) {
        for (Chip chip : rule.chips()) {
          assertTrue(UiStyle.resourceColor(chip.resource()) != null, chip.resource());
        }
      }
    }
  }

  @Test
  void textHasEveryTitleInCapitalsFollowedByItsRules() {
    String text = RulesContent.asText();

    for (Section section : RulesContent.SECTIONS) {
      String title = section.title().toUpperCase(Locale.ROOT) + "\n";
      assertTrue(text.contains(title), title);

      Rule first = section.rules().get(0);
      String marker = RulesContent.marker(section, first, 0);
      assertTrue(text.contains(title + marker + RulesContent.ruleText(first)), section.title());
    }
  }

  @Test
  void sentencesHaveNoMarkerAndListItemsHaveDash() {
    Section section =
        new Section("Board", false, List.of(Rule.plain("Tiles."), Rule.resource("LUMBER")));

    assertEquals("", RulesContent.marker(section, section.rules().get(0), 0));
    assertEquals("- ", RulesContent.marker(section, section.rules().get(1), 1));

    Section steps = new Section("Turn", true, List.of(Rule.plain("Roll.")));
    assertEquals("1. ", RulesContent.marker(steps, steps.rules().get(0), 0));
  }

  @Test
  void onlyRulesWithLabelOrChipsAreListItems() {
    assertFalse(Rule.plain("Roll.").isListItem());
    assertTrue(Rule.resource("ORE").isListItem());
    assertTrue(Rule.labelled("City", "2 victory points").isListItem());
  }

  @Test
  void numberedSectionsCountUpFromOne() {
    List<String> steps = new ArrayList<>();
    for (Section section : RulesContent.SECTIONS) {
      if (section.numbered()) {
        for (int i = 0; i < section.rules().size(); i++) {
          steps.add((i + 1) + ". " + RulesContent.ruleText(section.rules().get(i)));
        }
      }
    }

    assertFalse(steps.isEmpty());
    for (String step : steps) {
      assertTrue(RulesContent.asText().contains(step), step);
    }
  }

  @Test
  void chipsDescribeCostsAndDoubledResources() {
    assertEquals(new Chip("GRAIN", "2 Grain"), Chip.cost(2, "GRAIN"));
    assertEquals(new Chip("LUMBER", "Lumber ×2"), Chip.doubled("LUMBER"));
    assertEquals(new Chip("ORE", "Ore"), Chip.of("ORE"));
  }

  @Test
  void labelledRuleTextListsItsChipsThenItsExplanation() {
    Rule road = Rule.labelled("Road", "Joins your roads.", Chip.cost(1, "LUMBER"));
    Rule sunny = Rule.labelled("Sunny", "", Chip.doubled("LUMBER"));
    Rule fog = Rule.labelled("Fog", "No bonus.");

    assertEquals("Road: 1 Lumber. Joins your roads.", RulesContent.ruleText(road));
    assertEquals("Sunny: Lumber ×2", RulesContent.ruleText(sunny));
    assertEquals("Fog: No bonus.", RulesContent.ruleText(fog));
    assertEquals("Roll.", RulesContent.ruleText(Rule.plain("Roll.")));
    assertEquals("Lumber", RulesContent.ruleText(Rule.resource("LUMBER")));
  }

  @Test
  void rulesKeepTheirOwnCopyOfChipsAndRules() {
    List<Chip> chips = new ArrayList<>(List.of(Chip.cost(1, "ORE")));
    Rule rule = new Rule("City", chips, "");
    chips.clear();
    assertEquals(1, rule.chips().size());

    List<Rule> rules = new ArrayList<>(List.of(rule));
    Section section = new Section("Build", false, rules);
    rules.clear();
    assertEquals(1, section.rules().size());
  }

  @Test
  void missingPartsAreRejected() {
    assertThrows(NullPointerException.class, () -> new Chip(null, "1 Ore"));
    assertThrows(NullPointerException.class, () -> new Chip("ORE", null));
    assertThrows(NullPointerException.class, () -> Rule.plain(null));
    assertThrows(NullPointerException.class, () -> Rule.labelled(null, "text"));
    assertThrows(NullPointerException.class, () -> new Section(null, false, List.of()));
  }

  @Test
  void displayNameCapitalisesTheFirstLetterOnly() {
    assertEquals("Lumber", RulesContent.displayName("LUMBER"));
  }

  @Test
  void buildingCostGivesTheChipsUnderBuildingCosts() {
    assertEquals(
        List.of(Chip.cost(1, "LUMBER"), Chip.cost(1, "BRICK")), RulesContent.buildingCost("Road"));
    assertEquals(
        List.of(Chip.cost(2, "GRAIN"), Chip.cost(3, "ORE")), RulesContent.buildingCost("City"));
    assertEquals(4, RulesContent.buildingCost("Settlement").size());
  }

  @Test
  void buildingCostRejectsSomethingWithNoCost() {
    assertThrows(IllegalArgumentException.class, () -> RulesContent.buildingCost("Castle"));
    assertThrows(
        IllegalArgumentException.class, () -> RulesContent.buildingCost("Distance Rule"));
  }
}
