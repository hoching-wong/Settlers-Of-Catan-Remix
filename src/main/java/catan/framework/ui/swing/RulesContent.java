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
   * One rule. A rule with a label, such as a building or a kind of weather, shows the label in bold
   * and its chips after it.
   *
   * @param label the bold name in front of the rule, or null for a plain rule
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
     * A plain rule, shown as a bullet point or a numbered step.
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

    /** Returns whether the rule has a bold label. */
    boolean hasLabel() {
      return label != null;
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

  /** The rules, in the order they are shown. */
  static final List<Section> SECTIONS =
      List.of(
          new Section(
              "Setup",
              false,
              List.of(
                  Rule.plain("2 to 4 players, each with a different name."),
                  Rule.plain(
                      "Pick a city. Its current weather gives one resource a bonus for the whole"
                          + " game."),
                  Rule.plain(
                      "Players place one settlement and then one road next to it, in snake order:"
                          + " forward, then backward (for 3 players: P1, P2, P3, P3, P2, P1)."),
                  Rule.plain(
                      "Setup placements are free. Your second settlement gives you 1 resource for"
                          + " each resource tile next to it."))),
          new Section(
              "Your Turn",
              true,
              List.of(
                  Rule.plain("Roll the dice."),
                  Rule.plain(
                      "Every tile with the rolled number produces: 1 resource for each settlement"
                          + " and 2 for each city next to it. A roll of 7 produces nothing."),
                  Rule.plain("Build as much as you can afford, then end your turn."))),
          new Section(
              "Building Costs",
              false,
              List.of(
                  Rule.labelled(
                      "Road",
                      "It must connect to your roads or buildings.",
                      Chip.cost(1, "LUMBER"),
                      Chip.cost(1, "BRICK")),
                  Rule.labelled(
                      "Settlement",
                      "It must touch your road.",
                      Chip.cost(1, "LUMBER"),
                      Chip.cost(1, "BRICK"),
                      Chip.cost(1, "GRAIN"),
                      Chip.cost(1, "WOOL")),
                  Rule.labelled(
                      "City",
                      "Upgrades one of your own settlements.",
                      Chip.cost(2, "GRAIN"),
                      Chip.cost(3, "ORE")),
                  Rule.plain(
                      "A settlement or city must be at least 2 edges from every other one,"
                          + " whoever owns it."))),
          new Section(
              "Weather Bonus",
              false,
              List.of(
                  Rule.labelled("Sunny", "", Chip.doubled("LUMBER")),
                  Rule.labelled("Cloudy", "", Chip.doubled("BRICK")),
                  Rule.labelled("Rainy", "", Chip.doubled("GRAIN")),
                  Rule.labelled("Snowy", "", Chip.doubled("WOOL")),
                  Rule.labelled("Stormy", "", Chip.doubled("ORE")),
                  Rule.labelled("Fog", "No bonus."),
                  Rule.plain(
                      "The bonus doubles only that resource, and only when its tile is rolled."),
                  Rule.plain("If the weather cannot be loaded, production is normal."))),
          new Section(
              "Resource Shop",
              false,
              List.of(
                  Rule.plain(
                      "On your turn, after rolling, trade 4 of one resource for 1 of a different"
                          + " resource."),
                  Rule.plain(
                      "You can trade as many times as you can afford. Weather does not change the"
                          + " rate."),
                  Rule.plain(
                      "Only the current player can trade, and not during setup or after the game"
                          + " ends."))),
          new Section(
              "Longest Road",
              false,
              List.of(
                  Rule.plain(
                      "You need an unbroken road of at least 5 segments to get the bonus of 2"
                          + " points."),
                  Rule.plain(
                      "Each road segment counts once. An opponent's settlement or city breaks a"
                          + " road."),
                  Rule.plain(
                      "A strictly longer road takes the bonus. A tie keeps it with the current"
                          + " holder."),
                  Rule.plain(
                      "If players tie for the longest road and none of them holds it, nobody gets"
                          + " it."),
                  Rule.plain(
                      "If nobody has a road of at least 5 segments, nobody holds the bonus."))),
          new Section(
              "Winning",
              false,
              List.of(
                  Rule.plain("Settlement = 1 point, city = 2 points, Longest Road = 2 points."),
                  Rule.plain("The first player to reach 10 points wins straight away."))));

  private RulesContent() {}

  /**
   * Returns the rules as plain text: each title in capitals, then its rules as bullet points or
   * numbered steps.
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
        String marker = section.numbered() ? (i + 1) + ". " : "- ";
        lines.add(marker + ruleText(section.rules().get(i)));
      }
    }

    return String.join("\n", lines) + "\n";
  }

  /**
   * Returns one rule as text, such as "Road: 1 Lumber + 1 Brick. It must connect to your roads".
   *
   * @param rule the rule
   * @return the rule as text
   */
  static String ruleText(Rule rule) {
    if (!rule.hasLabel()) {
      return rule.text();
    }

    List<String> parts = new ArrayList<>();

    for (Chip chip : rule.chips()) {
      parts.add(chip.text());
    }

    String chips = String.join(" + ", parts);
    String text = rule.label() + ": " + chips;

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
