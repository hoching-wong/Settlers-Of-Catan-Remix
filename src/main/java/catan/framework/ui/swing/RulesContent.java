package catan.framework.ui.swing;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** The text of the game rules, split into the sections the rules window shows as cards. */
final class RulesContent {

  /**
   * A coloured resource chip, such as "1 Lumber" in a building cost.
   *
   * @param resource the resource, such as "LUMBER", which picks the chip's colour and icon
   * @param text what the chip says
   */
  record Chip(String resource, String text) {

    /** Checks that neither part is null. */
    Chip {
      Objects.requireNonNull(resource, "resource");
      Objects.requireNonNull(text, "text");
    }

    /**
     * A chip for part of a cost, such as "2 Grain".
     *
     * @param count how many of the resource
     * @param resource the resource, such as "GRAIN"
     * @return the chip
     */
    static Chip cost(int count, String resource) {
      return new Chip(resource, count + " " + displayName(resource));
    }

    /**
     * A chip for a resource on its own, such as "Lumber".
     *
     * @param resource the resource, such as "LUMBER"
     * @return the chip
     */
    static Chip of(String resource) {
      return new Chip(resource, displayName(resource));
    }

    /**
     * A chip for a resource the weather doubles, such as "Lumber ×2".
     *
     * @param resource the resource, such as "LUMBER"
     * @return the chip
     */
    static Chip doubled(String resource) {
      return new Chip(resource, displayName(resource) + " ×2");
    }
  }

  /**
   * One rule. A plain rule is a sentence. A rule with a label or chips, such as a building and its
   * cost, is an item of a bulleted list: its bold label first, then its chips.
   *
   * @param label the bold name in front of the rule, or null for none
   * @param chips the resources shown after the label; empty for none
   * @param text the explanation; empty for none
   */
  record Rule(String label, List<Chip> chips, String text) {

    /** Copies the chips and checks that the text is not null. */
    Rule {
      chips = List.copyOf(chips);
      Objects.requireNonNull(text, "text");
    }

    /**
     * A plain rule: a sentence, or a step when its section is numbered.
     *
     * @param text the rule
     * @return the rule
     */
    static Rule plain(String text) {
      return new Rule(null, List.of(), text);
    }

    /**
     * A rule with a bold label and resource chips.
     *
     * @param label the bold name, such as "Road"
     * @param text the explanation, or empty
     * @param chips the resources shown after the label
     * @return the rule
     */
    static Rule labelled(String label, String text, Chip... chips) {
      return new Rule(Objects.requireNonNull(label, "label"), List.of(chips), text);
    }

    /**
     * A list item that is just a resource, such as "Lumber".
     *
     * @param resource the resource, such as "LUMBER"
     * @return the rule
     */
    static Rule resource(String resource) {
      return new Rule(null, List.of(Chip.of(resource)), "");
    }

    /** Returns whether the rule has a bold label. */
    boolean hasLabel() {
      return label != null;
    }

    /** Returns whether the rule is an item of a bulleted list rather than a sentence. */
    boolean isListItem() {
      return label != null || !chips.isEmpty();
    }
  }

  /**
   * One card of the rules.
   *
   * @param title the heading, such as "Building Costs"
   * @param numbered whether the rules are steps, shown as 1, 2, 3 instead of bullet points
   * @param rules the rules in order
   */
  record Section(String title, boolean numbered, List<Rule> rules) {

    /** Copies the rules and checks that the title is not null. */
    Section {
      Objects.requireNonNull(title, "title");
      rules = List.copyOf(rules);
    }
  }

  /** The rules, in the order they are shown. Written for someone who has never played. */
  static final List<Section> SECTIONS =
      List.of(
          new Section(
              "Goal of the Game",
              false,
              List.of(
                  Rule.plain(
                      "Be the first player to reach 10 victory points. You earn points by"
                          + " building settlements and cities on the board, and by having the"
                          + " longest road."),
                  Rule.plain(
                      "Building costs resources. You collect resources from the tiles next to"
                          + " your settlements and cities whenever the dice land on their"
                          + " number."))),
          new Section(
              "The Board",
              false,
              List.of(
                  Rule.plain(
                      "The board is made of six-sided tiles. Each tile produces one of five"
                          + " resources:"),
                  Rule.resource("LUMBER"),
                  Rule.resource("BRICK"),
                  Rule.resource("GRAIN"),
                  Rule.resource("WOOL"),
                  Rule.resource("ORE"),
                  Rule.plain("The desert tile in the middle produces nothing."),
                  Rule.plain(
                      "Each resource tile has a number from 2 to 12, excluding 7. The desert has"
                          + " no number. When the two dice add up to a tile's number, the tile"
                          + " produces its resource."),
                  Rule.plain(
                      "Although 7 is the most frequently rolled number, it does not produce any"
                          + " resources. Among resource-producing numbers, 6 and 8 are rolled most"
                          + " often, while 2 and 12 are rolled least often, so tiles with 6 or 8"
                          + " are the best ones to build next to."),
                  Rule.plain(
                      "Settlements and cities go on the corners where tiles meet. Roads go on"
                          + " the edges between two corners."))),
          new Section(
              "Setup",
              false,
              List.of(
                  Rule.plain(
                      "2 to 4 players share one computer and take turns. Each player needs a"
                          + " unique name of at most 20 characters, including spaces. Leading and"
                          + " trailing spaces are removed."),
                  Rule.plain(
                      "Pick a city before you start. Its real weather right now decides which"
                          + " resource gets a bonus for the whole game (see Weather Bonus)."),
                  Rule.plain(
                      "Each player places 2 settlements and 2 roads for free. Click a corner to"
                          + " place a settlement, then click an edge touching it to place its"
                          + " road."),
                  Rule.plain(
                      "The order goes forward and then back, so the last player places twice in"
                          + " a row. With 3 players it is P1, P2, P3, P3, P2, P1."),
                  Rule.plain(
                      "Your second settlement gives you your first resources: 1 for each tile it"
                          + " touches. The desert gives nothing."),
                  Rule.plain("The Distance Rule (see Building Costs) applies here too."))),
          new Section(
              "Your Turn",
              true,
              List.of(
                  Rule.plain("Click Roll Dice."),
                  Rule.plain(
                      "Every tile with the rolled number produces, for every player and not just"
                          + " you: each settlement touching it collects 1 of its resource and"
                          + " each city collects 2. A roll of 7 produces nothing."),
                  Rule.plain(
                      "If you need a different resource, click Shop to trade (see Resource"
                          + " Shop)."),
                  Rule.plain(
                      "To build, click Build under the board, choose Road, Settlement or City,"
                          + " then click one of the highlighted spots. You can build as many times"
                          + " as you can afford."),
                  Rule.plain(
                      "Click End Turn. Play passes to the next player (P1, P2, P3, P4, then back"
                          + " to P1)."))),
          new Section(
              "Building Costs",
              false,
              List.of(
                  Rule.labelled(
                      "Road",
                      "Goes on an edge, and must join one of your roads, settlements or cities.",
                      Chip.cost(1, "LUMBER"),
                      Chip.cost(1, "BRICK")),
                  Rule.labelled(
                      "Settlement",
                      "Goes on a corner, and must touch one of your roads. Worth 1 victory point.",
                      Chip.cost(1, "LUMBER"),
                      Chip.cost(1, "BRICK"),
                      Chip.cost(1, "GRAIN"),
                      Chip.cost(1, "WOOL")),
                  Rule.labelled(
                      "City",
                      "Replaces one of your own settlements. Worth 2 victory points, and"
                          + " collects 2 resources instead of 1.",
                      Chip.cost(2, "GRAIN"),
                      Chip.cost(3, "ORE")),
                  Rule.labelled(
                      "Distance Rule",
                      "A settlement or city must be at least 2 edges away from every other"
                          + " settlement or city, including your own. The corners right next to"
                          + " a building always stay empty."))),
          new Section(
              "Weather Bonus",
              false,
              List.of(
                  Rule.plain(
                      "When the game starts, it looks up the weather in your city right now. The"
                          + " weather stays the same for the whole game and doubles one"
                          + " resource:"),
                  Rule.labelled("Sunny", "", Chip.doubled("LUMBER")),
                  Rule.labelled("Cloudy", "", Chip.doubled("BRICK")),
                  Rule.labelled("Rainy", "", Chip.doubled("GRAIN")),
                  Rule.labelled("Snowy", "", Chip.doubled("WOOL")),
                  Rule.labelled("Stormy", "", Chip.doubled("ORE")),
                  Rule.labelled("Fog", "No bonus."),
                  Rule.plain(
                      "When a tile of the bonus resource is rolled, everyone next to it collects"
                          + " double: 2 for a settlement and 4 for a city."),
                  Rule.plain(
                      "The bonus only counts on dice rolls, not for your first resources in"
                          + " setup."),
                  Rule.plain(
                      "If the weather cannot be loaded, there is no bonus and everything"
                          + " produces as normal."))),
          new Section(
              "Resource Shop",
              false,
              List.of(
                  Rule.plain(
                      "On your turn, after rolling, you can trade with the bank: trade 4 of one"
                          + " resource for 1 of a different resource."),
                  Rule.plain(
                      "Click Shop, choose what to give and what to receive, then click Exchange"
                          + " Resources."),
                  Rule.plain(
                      "You can trade as many times as you can afford. The weather does not"
                          + " change the rate."),
                  Rule.plain(
                      "Only the player whose turn it is can trade, and not during setup or after"
                          + " the game ends."))),
          new Section(
              "Longest Road",
              false,
              List.of(
                  Rule.plain(
                      "The player with the longest unbroken road gets 2 bonus points, once the"
                          + " road is at least 5 segments long."),
                  Rule.plain(
                      "A segment is one road piece on one edge. Only the longest single path"
                          + " counts, so branches do not add up, and each segment counts once."),
                  Rule.plain(
                      "An opponent's settlement or city in the middle of your road splits it"
                          + " into two shorter roads."),
                  Rule.plain(
                      "To take the bonus from someone, you need a strictly longer road. A tie"
                          + " keeps it with the current holder."),
                  Rule.plain(
                      "If players tie for the longest road and none of them holds it, nobody"
                          + " gets it."),
                  Rule.plain(
                      "If nobody has a road of at least 5 segments, nobody gets the bonus."))),
          new Section(
              "Winning",
              false,
              List.of(
                  Rule.labelled("Settlement", "1 victory point"),
                  Rule.labelled("City", "2 victory points"),
                  Rule.labelled("Longest Road", "2 victory points"),
                  Rule.plain(
                      "The first player to reach 10 victory points wins straight away, even in"
                          + " the middle of their turn."))));

  private RulesContent() {}

  /**
   * Returns what a building costs, as the rules show it under Building Costs.
   *
   * @param building the building's name, such as "Road"
   * @return its cost, one chip per resource
   * @throws IllegalArgumentException if the rules give no cost for it
   */
  static List<Chip> buildingCost(String building) {
    for (Section section : SECTIONS) {
      if (section.title().equals("Building Costs")) {
        for (Rule rule : section.rules()) {
          if (building.equals(rule.label()) && !rule.chips().isEmpty()) {
            return rule.chips();
          }
        }
      }
    }
    throw new IllegalArgumentException("The rules give no cost for " + building);
  }

  /**
   * Returns the rules as plain text: each title in capitals, then its rules. Sentences are plain
   * lines, list items start with "- " and steps with their number.
   *
   * @return the rules as text
   */
  static String asText() {
    List<String> lines = new ArrayList<>();

    for (Section section : SECTIONS) {
      if (!lines.isEmpty()) {
        lines.add("");
      }
      lines.add(section.title().toUpperCase(Locale.ROOT));

      for (int i = 0; i < section.rules().size(); i++) {
        Rule rule = section.rules().get(i);
        lines.add(marker(section, rule, i) + ruleText(rule));
      }
    }

    return String.join("\n", lines) + "\n";
  }

  /**
   * Returns what goes in front of a rule in the plain text: its step number, "- " for a list item,
   * or nothing for a sentence.
   *
   * @param section the section the rule is in
   * @param rule the rule
   * @param index where the rule is in its section, from 0
   * @return the marker
   */
  static String marker(Section section, Rule rule, int index) {
    if (section.numbered()) {
      return (index + 1) + ". ";
    }
    return rule.isListItem() ? "- " : "";
  }

  /**
   * Returns one rule as text, such as "Road: 1 Lumber + 1 Brick. It must connect to your roads".
   *
   * @param rule the rule
   * @return the rule as text
   */
  static String ruleText(Rule rule) {
    if (!rule.isListItem()) {
      return rule.text();
    }

    List<String> parts = new ArrayList<>();

    for (Chip chip : rule.chips()) {
      parts.add(chip.text());
    }

    String chips = String.join(" + ", parts);
    String text = rule.hasLabel() ? rule.label() + ": " + chips : chips;

    if (rule.text().isEmpty()) {
      return text;
    }

    return chips.isEmpty() ? text + rule.text() : text + ". " + rule.text();
  }

  /**
   * Returns a resource's name as players read it, such as "Lumber" for "LUMBER".
   *
   * @param resource the resource
   * @return the name
   */
  static String displayName(String resource) {
    return resource.charAt(0) + resource.substring(1).toLowerCase(Locale.ROOT);
  }
}
