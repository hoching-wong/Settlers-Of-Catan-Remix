package catan.interfaceadapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.entity.ResourceType;
import catan.entity.WeatherType;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.usecase.viewgamestatus.ViewGameStatusOutputBoundary;
import catan.usecase.viewgamestatus.ViewGameStatusOutputData;
import catan.usecase.viewgamestatus.ViewGameStatusOutputData.PlayerStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests the conversion of game status output data into view model information. */
class ViewGameStatusPresenterTest {
  private final GameStatusViewModel viewModel = new GameStatusViewModel();
  private final ViewGameStatusOutputBoundary presenter = new ViewGameStatusPresenter(viewModel);

  @Test
  void rejectsNullViewModel() {
    assertThrows(NullPointerException.class, () -> new ViewGameStatusPresenter(null));
  }

  @Test
  void presentsPlayerStatusAndWeatherBonus() {
    final PlayerStatus alice =
        new PlayerStatus(
            "Alice",
            3,
            Map.of(
                ResourceType.LUMBER, 4,
                ResourceType.BRICK, 2,
                ResourceType.GRAIN, 1,
                ResourceType.WOOL, 5,
                ResourceType.ORE, 0));

    final PlayerStatus bob = new PlayerStatus("Bob", 2, Map.of(ResourceType.ORE, 3));

    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(
            List.of(alice, bob), "Bob", WeatherType.SUNNY, ResourceType.LUMBER, 2);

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

    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(List.of(player), "Alice", null, null, 1);

    presenter.prepareSuccessView(outputData);

    assertEquals("Weather: None", viewModel.getWeatherText());
    assertEquals("Bonus: None", viewModel.getBonusText());
    assertEquals(Map.of(), viewModel.getPlayers().getFirst().resources());
  }

  @Test
  void presentsFogWithoutResourceBonus() {
    PlayerStatus player = new PlayerStatus("Alice", 0, Map.of());

    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(List.of(player), "Alice", WeatherType.FOG, null, 1);

    presenter.prepareSuccessView(outputData);

    assertEquals("Weather: Fog", viewModel.getWeatherText());
    assertEquals("Bonus: None", viewModel.getBonusText());
  }

  @Test
  void failurePreservesPreviousStatus() {
    final PlayerStatus player = new PlayerStatus("Alice", 2, Map.of(ResourceType.BRICK, 3));

    presenter.prepareSuccessView(
        new ViewGameStatusOutputData(
            List.of(player), "Alice", WeatherType.CLOUDY, ResourceType.BRICK, 2));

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

    PlayerStatus player = new PlayerStatus("Bob", 4, Map.of(ResourceType.ORE, 2));

    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(
            List.of(player), "Bob", WeatherType.STORMY, ResourceType.ORE, 2);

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

    ViewGameStatusOutputData outputData =
        new ViewGameStatusOutputData(List.of(player), "Alice", null, null, 1);

    presenter.prepareSuccessView(outputData);
    presenter.prepareFailView("No game is in progress.");

    assertEquals(List.of(GameStatusViewModel.STATUS, GameStatusViewModel.ERROR), properties);
  }
}
