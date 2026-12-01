package catan.usecase.viewgamestatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.usecase.viewgamestatus.ViewGameStatusOutputData.PlayerStatus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests the game status snapshot and its immutable collections. */
class ViewGameStatusOutputDataTest {

  @Test
  void storesGameStatusInformation() {
    PlayerStatus player = new PlayerStatus("Alice", 3, Map.of("LUMBER", 4));

    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(List.of(player), "Alice", "SUNNY", "LUMBER", 2);

    assertEquals(List.of(player), outputData.players());
    assertEquals("Alice", outputData.currentPlayerName());
    assertEquals("SUNNY", outputData.weatherCondition());
    assertEquals("LUMBER", outputData.bonusResource());
    assertEquals(2, outputData.multiplier());
  }

  @Test
  void storesPlayerStatusInformation() {
    Map<String, Integer> resources =
        Map.of(
            "LUMBER", 3,
            "BRICK", 2,
            "GRAIN", 1,
            "WOOL", 4,
            "ORE", 5);

    PlayerStatus player = new PlayerStatus("Alice", 4, resources);

    assertEquals("Alice", player.playerName());
    assertEquals(4, player.victoryPoints());
    assertEquals(resources, player.resources());
  }

  @Test
  void allowsUnavailableWeather() {
    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(List.of(), "Alice", null, null, 1);

    assertNull(outputData.weatherCondition());
    assertNull(outputData.bonusResource());
    assertEquals(1, outputData.multiplier());
  }

  @Test
  void playerListIsDefensivelyCopied() {
    PlayerStatus player = new PlayerStatus("Alice", 2, Map.of());
    List<PlayerStatus> players = new ArrayList<>(List.of(player));

    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(players, "Alice", null, null, 1);

    players.clear();

    assertEquals(List.of(player), outputData.players());
  }

  @Test
  void playerListCannotBeModified() {
    PlayerStatus player = new PlayerStatus("Alice", 2, Map.of());
    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(List.of(player), "Alice", null, null, 1);

    assertThrows(UnsupportedOperationException.class, () -> outputData.players().clear());
    assertEquals(List.of(player), outputData.players());
  }

  @Test
  void resourceMapIsDefensivelyCopied() {
    Map<String, Integer> resources = new HashMap<>();
    resources.put("LUMBER", 3);

    PlayerStatus player = new PlayerStatus("Alice", 2, resources);

    resources.put("LUMBER", 7);

    assertEquals(Map.of("LUMBER", 3), player.resources());
  }

  @Test
  void resourceMapCannotBeModified() {
    PlayerStatus player = new PlayerStatus("Alice", 2, Map.of("LUMBER", 3));

    assertThrows(UnsupportedOperationException.class, () -> player.resources().put("LUMBER", 7));

    assertEquals(Map.of("LUMBER", 3), player.resources());
  }

  @Test
  void rejectsNullPlayerList() {
    assertThrows(
        NullPointerException.class,
        () -> new ViewGameStatusOutputData(null, "Alice", null, null, 1));
  }

  @Test
  void rejectsNullResourceMap() {
    assertThrows(NullPointerException.class, () -> new PlayerStatus("Alice", 2, null));
  }
}
