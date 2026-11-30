package catan.interfaceadapter.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.viewmodel.GameStatusViewModel.PlayerStatus;
import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests the stored game status and notifications sent to the view. */
class GameStatusViewModelTest {
  private final GameStatusViewModel viewModel = new GameStatusViewModel();
  private final PlayerStatus alice = new PlayerStatus("Alice", 2, Map.of("Lumber", 3));

  @Test
  void initialStateIsEmpty() {
    assertTrue(viewModel.getPlayers().isEmpty());
    assertEquals("", viewModel.getCurrentPlayerName());
    assertEquals("", viewModel.getWeatherText());
    assertEquals("", viewModel.getBonusText());
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void updatesStatusAndNotifiesListeners() {
    List<PropertyChangeEvent> events = new ArrayList<>();
    viewModel.addPropertyChangeListener(events::add);

    viewModel.setStatus(List.of(alice), "Alice", "Sunny", "Lumber x2");

    assertEquals(List.of(alice), viewModel.getPlayers());
    assertEquals("Alice", viewModel.getCurrentPlayerName());
    assertEquals("Sunny", viewModel.getWeatherText());
    assertEquals("Lumber x2", viewModel.getBonusText());
    assertEquals(1, events.size());
    assertEquals(GameStatusViewModel.STATUS, events.getFirst().getPropertyName());
    assertSame(viewModel, events.getFirst().getSource());
    assertEquals(List.of(alice), events.getFirst().getNewValue());
  }

  @Test
  void errorNotifiesListenersAndPreservesStatus() {
    viewModel.setStatus(List.of(alice), "Alice", "Sunny", "Lumber x2");
    final List<PropertyChangeEvent> events = new ArrayList<>();
    viewModel.addPropertyChangeListener(events::add);

    viewModel.setError("No game is in progress.");

    assertEquals("No game is in progress.", viewModel.getErrorMessage());
    assertEquals(List.of(alice), viewModel.getPlayers());
    assertEquals("Alice", viewModel.getCurrentPlayerName());
    assertEquals("Sunny", viewModel.getWeatherText());
    assertEquals("Lumber x2", viewModel.getBonusText());
    assertEquals(1, events.size());
    assertEquals(GameStatusViewModel.ERROR, events.getFirst().getPropertyName());
    assertSame(viewModel, events.getFirst().getSource());
    assertEquals("No game is in progress.", events.getFirst().getNewValue());
  }

  @Test
  void successfulUpdateClearsPreviousError() {
    viewModel.setError("No game is in progress.");
    PlayerStatus bob = new PlayerStatus("Bob", 4, Map.of("Ore", 2));

    viewModel.setStatus(List.of(alice, bob), "Bob", "Cloudy", "Brick x2");

    assertEquals("", viewModel.getErrorMessage());
    assertEquals(List.of(alice, bob), viewModel.getPlayers());
    assertEquals("Bob", viewModel.getCurrentPlayerName());
    assertEquals("Cloudy", viewModel.getWeatherText());
    assertEquals("Brick x2", viewModel.getBonusText());
  }

  @Test
  void unchangedStatusStillNotifiesListeners() {
    final List<PropertyChangeEvent> events = new ArrayList<>();
    viewModel.addPropertyChangeListener(events::add);

    viewModel.setStatus(List.of(alice), "Alice", "Sunny", "Lumber x2");
    viewModel.setStatus(List.of(alice), "Alice", "Sunny", "Lumber x2");

    assertEquals(2, events.size());
    assertTrue(events.stream().allMatch(event -> "status".equals(event.getPropertyName())));
  }

  @Test
  void playerListIsDefensivelyCopied() {
    List<PlayerStatus> players = new ArrayList<>(List.of(alice));
    viewModel.setStatus(players, "Alice", "Sunny", "Lumber x2");

    players.clear();

    assertEquals(List.of(alice), viewModel.getPlayers());
    assertThrows(UnsupportedOperationException.class, () -> viewModel.getPlayers().clear());
  }

  @Test
  void playerResourcesAreDefensivelyCopied() {
    Map<String, Integer> resources = new HashMap<>();
    resources.put("Lumber", 3);
    PlayerStatus player = new PlayerStatus("Alice", 2, resources);

    resources.put("Lumber", 7);

    assertEquals("Alice", player.playerName());
    assertEquals(2, player.victoryPoints());
    assertEquals(Map.of("Lumber", 3), player.resources());
    assertThrows(UnsupportedOperationException.class, () -> player.resources().put("Lumber", 8));
  }

  @Test
  void rejectsNullPlayerList() {
    assertThrows(
        NullPointerException.class, () -> viewModel.setStatus(null, "Alice", "Sunny", "Lumber x2"));
  }

  @Test
  void rejectsNullResourceMap() {
    assertThrows(NullPointerException.class, () -> new PlayerStatus("Alice", 2, null));
  }
}
