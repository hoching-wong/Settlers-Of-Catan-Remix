package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.awt.Color;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The board uses the same colours as the rest of the game. */
class BoardColorsTest {
  private static final Map<String, String> TERRAINS =
      Map.of(
          "FOREST", "LUMBER",
          "HILLS", "BRICK",
          "FIELDS", "GRAIN",
          "PASTURE", "WOOL",
          "MOUNTAINS", "ORE");

  @Test
  void eachTerrainProducesItsResource() {
    TERRAINS.forEach((terrain, resource) -> assertEquals(resource, BoardColors.resource(terrain)));
    assertNull(BoardColors.resource("DESERT"));
    assertNull(BoardColors.resource("SEA"));
  }

  @Test
  void aTileIsTheSameColourAsItsResourceChips() {
    TERRAINS.forEach(
        (terrain, resource) ->
            assertEquals(UiStyle.resourceColor(resource), BoardColors.terrain(terrain), terrain));
  }

  @Test
  void theDesertKeepsItsSandColour() {
    assertEquals(new Color(0xE6D3A3), BoardColors.terrain("DESERT"));
    assertEquals(BoardColors.DESERT, BoardColors.terrain("SEA"), "an unknown terrain");
  }

  @Test
  void everyTileHasTheDesertsSandColourAsItsBorder() {
    assertEquals(BoardColors.DESERT, BoardColors.HEX_BORDER);
  }

  @Test
  void theWritingOnTheTilesIsBlack() {
    assertEquals(Color.BLACK, BoardColors.TILE_TEXT);
  }

  @Test
  void piecesAreTheSameColourAsThePlayerPanel() {
    for (int player = 0; player < 4; player++) {
      assertEquals(UiStyle.playerColor(player), BoardColors.player(player), "player " + player);
    }
    assertEquals(new Color(0xB45B72), BoardColors.player(0), "rose");
    assertEquals(new Color(0x5686B2), BoardColors.player(1), "blue");
    assertEquals(new Color(0xBF8342), BoardColors.player(2), "orange");
    assertEquals(new Color(0x568C65), BoardColors.player(3), "green");
  }

  @Test
  void aPieceWithNoPlayerIsGrey() {
    assertEquals(Color.GRAY, BoardColors.player(-1));
  }
}
