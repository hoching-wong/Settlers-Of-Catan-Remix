package interface_adapter.shared;



/** The wording the player sees, kept in one place so the presenters agree. */
public final class Text {
  // What the player can do next, in the order the buttons appear under the board.
  /** Instruction for placing a starting settlement. */
  public static final String PLACE_SETTLEMENT = "Place your settlement";
  /** Instruction for placing a starting road. */
  public static final String PLACE_ROAD = "Place your road";
  /** Instruction for rolling the dice. */
  public static final String ROLL_DICE = "Roll Dice";
  /** Instruction for actions after rolling. */
  public static final String BUILD_TRADE_OR_END_TURN = "Build, Trade, End Turn";

  /** Confirmation prompt when the player can still build. */
  public static final String END_TURN_QUESTION = "You can still build. End your turn anyway?";

  private Text() {}

  /**
   * A dice total with "a" or "an" in front, as it is said: "a 6", "an 8", "an 11".
   *
   * @param total the dice total, from 2 to 12
   * @return the total with its article
   */
  public static String withArticle(int total) {
    return (total == 8 || total == 11 ? "an " : "a ") + total;
  }

  /**
   * An amount of a resource, such as "2 Grain", with the resource's name for its icon.
   *
   * @param count how many
   * @param resource the resource, such as "GRAIN"
   * @return the part
   */
  public static ActionPart amount(int count, String resource) {
    return ActionPart.resource(count + " " + title(resource), resource);
  }

  /** LUMBER becomes Lumber. */
  public static String title(Enum<?> value) {
    String name = value.name();
    return title(name);
  }

  /** LUMBER becomes Lumber. */
  public static String title(String name) {
    return name.charAt(0) + name.substring(1).toLowerCase();
  }
}
