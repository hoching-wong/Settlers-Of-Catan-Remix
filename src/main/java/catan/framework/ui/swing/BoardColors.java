package catan.framework.ui.swing;

import java.awt.Color;
import java.util.Map;

/**
 * The colours used to draw the board. Only the Swing layer knows about colours. Tiles use the same
 * colours as the resource chips elsewhere in the game, with the desert's sand colour as the border
 * between them, and pieces use the same colours as the player panel.
 */
public final class BoardColors {
  public static final Color TOKEN_FILL = new Color(0xFBF4E2);
  public static final Color TOKEN_BORDER = new Color(0x6B5B3E);
  public static final Color TOKEN_TEXT = new Color(0x2B2B2B);
  public static final Color TOKEN_RED = new Color(0xC62828);
  public static final Color OUTLINE = new Color(0x1E1E1E);
  public static final Color HIGHLIGHT = new Color(255, 214, 64, 235);
  public static final Color HIGHLIGHT_HOVER = new Color(255, 255, 255, 250);

  /** The colour of the writing on the tiles. */
  public static final Color TILE_TEXT = Color.BLACK;

  /** The desert produces nothing, so it has its own sand colour. */
  public static final Color DESERT = new Color(0xE6D3A3);

  /** The border around every tile: the desert's sand colour. */
  public static final Color HEX_BORDER = DESERT;

  /** What each terrain produces, by terrain name. */
  private static final Map<String, String> RESOURCES =
      Map.of(
          "FOREST", "LUMBER",
          "HILLS", "BRICK",
          "FIELDS", "GRAIN",
          "PASTURE", "WOOL",
          "MOUNTAINS", "ORE");

  private BoardColors() {
  }

  /**
   * Returns the resource a terrain produces.
   *
   * @param terrain the terrain name, such as "FOREST"
   * @return the resource, such as "LUMBER", or null for the desert or an unknown terrain
   */
  public static String resource(String terrain) {
    return RESOURCES.get(terrain);
  }

  /**
   * Returns the colour a tile is filled with: the same light colour as its resource's chips.
   *
   * @param terrain the terrain name, such as "FOREST"
   * @return the colour; sand for the desert or an unknown terrain
   */
  public static Color terrain(String terrain) {
    String resource = resource(terrain);
    return resource == null ? DESERT : UiStyle.resourceColor(resource);
  }

  /**
   * Returns the colour of a player's roads, settlements and cities, the same as in the player
   * panel.
   *
   * @param index the player's place in the turn order, starting at 0, or -1 for no player
   * @return the colour, or grey for no player
   */
  public static Color player(int index) {
    return index < 0 ? Color.GRAY : UiStyle.playerColor(index);
  }
}
