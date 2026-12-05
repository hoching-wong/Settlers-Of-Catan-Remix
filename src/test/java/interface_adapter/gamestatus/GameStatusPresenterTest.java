package interface_adapter.gamestatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import use_case.gamestatus.GameStatusOutputBoundary;
import use_case.gamestatus.GameStatusOutputData;
import use_case.gamestatus.GameStatusOutputData.PlayerStatus;

/** Tests the conversion of game status output data into view model information. */
class GameStatusPresenterTest {
  private final GameStatusViewModel viewModel = new GameStatusViewModel();
  private final GameStatusOutputBoundary presenter = new GameStatusPresenter(viewModel);

  @Test
  void rejectsNullViewModel() {
    assertThrows(NullPointerException.class, () -> new GameStatusPresenter(null));
  }

  @Test
  void presentsPlayerStatusAndWeatherBonus() {
    final PlayerStatus alice =
        new PlayerStatus(
            "Alice",
            3,
            Map.of(
                "LUMBER", 4,
                "BRICK", 2,
                "GRAIN", 1,
                "WOOL", 5,
                "ORE", 0));

    final PlayerStatus bob = new PlayerStatus("Bob", 2, Map.of("ORE", 3));

    GameStatusOutputData outputData =
        new GameStatusOutputData(List.of(alice, bob), "Bob", "SUNNY", "LUMBER", 2);

    presenter.prepareSuccessView(outputData);

    assertEquals(2, viewModel.getPlayers().size());
    assertEquals("Bob", viewModel.getCurrentPlayerName());

    GameStatusViewModel.PlayerStatus aliceStatus = viewModel.getPlayers().get(0);
    assertEquals("Alice", aliceStatus.playerName());
    assertEquals(3, aliceStatus.victoryPoints());
    assertEquals(
        Map.of("LUMBER", 4, "BRICK", 2, "GRAIN", 1, "WOOL", 5, "ORE", 0), aliceStatus.resources());

    GameStatusViewModel.PlayerStatus bobStatus = viewModel.getPlayers().get(1);
    assertEquals("Bob", bobStatus.playerName());
    assertEquals(2, bobStatus.victoryPoints());
    assertEquals(Map.of("ORE", 3), bobStatus.resources());

    assertEquals("Weather: Sunny", viewModel.getWeatherText());
    assertEquals("Bonus: Lumber x2", viewModel.getBonusText());
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void presentsUnavailableWeather() {
    PlayerStatus player = new PlayerStatus("Alice", 0, Map.of());

    GameStatusOutputData outputData =
        new GameStatusOutputData(List.of(player), "Alice", null, null, 1);

    presenter.prepareSuccessView(outputData);

    assertEquals("Weather: None", viewModel.getWeatherText());
    assertEquals("Bonus: None", viewModel.getBonusText());
    assertEquals(Map.of(), viewModel.getPlayers().getFirst().resources());
  }

  @Test
  void presentsFogWithoutResourceBonus() {
    PlayerStatus player = new PlayerStatus("Alice", 0, Map.of());

    GameStatusOutputData outputData =
        new GameStatusOutputData(List.of(player), "Alice", "FOG", null, 1);

    presenter.prepareSuccessView(outputData);

    assertEquals("Weather: Fog", viewModel.getWeatherText());
    assertEquals("Bonus: None", viewModel.getBonusText());
  }

  @Test
  void failurePreservesPreviousStatus() {
    final PlayerStatus player = new PlayerStatus("Alice", 2, Map.of("BRICK", 3));

    presenter.prepareSuccessView(
        new GameStatusOutputData(List.of(player), "Alice", "CLOUDY", "BRICK", 2));

    final List<GameStatusViewModel.PlayerStatus> previousPlayers = viewModel.getPlayers();

    presenter.prepareFailView("No game is in progress.");

    assertEquals("No game is in progress.", viewModel.getErrorMessage());
    assertEquals(previousPlayers, viewModel.getPlayers());
    assertEquals("Alice", viewModel.getCurrentPlayerName());
    assertEquals("Weather: Cloudy", viewModel.getWeatherText());
    assertEquals("Bonus: Brick x2", viewModel.getBonusText());
  }

  @Test
  void successfulUpdateClearsPreviousError() {
    presenter.prepareFailView("No game is in progress.");

    PlayerStatus player = new PlayerStatus("Bob", 4, Map.of("ORE", 2));

    GameStatusOutputData outputData =
        new GameStatusOutputData(List.of(player), "Bob", "STORMY", "ORE", 2);

    presenter.prepareSuccessView(outputData);

    assertEquals("", viewModel.getErrorMessage());
    assertEquals("Bob", viewModel.getCurrentPlayerName());
    assertEquals("Weather: Stormy", viewModel.getWeatherText());
    assertEquals("Bonus: Ore x2", viewModel.getBonusText());
    assertEquals(4, viewModel.getPlayers().getFirst().victoryPoints());
  }

  @Test
  void successAndFailureNotifyViewModelListeners() {
    final List<String> properties = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> properties.add(event.getPropertyName()));

    PlayerStatus player = new PlayerStatus("Alice", 0, Map.of());

    GameStatusOutputData outputData =
        new GameStatusOutputData(List.of(player), "Alice", null, null, 1);

    presenter.prepareSuccessView(outputData);
    presenter.prepareFailView("No game is in progress.");

    assertEquals(List.of(GameStatusViewModel.STATUS, GameStatusViewModel.ERROR), properties);
  }
}
