package catan.interfaceadapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.ResourceType;
import catan.entity.WeatherType;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel.Screen;
import catan.usecase.startgame.StartGameOutputData;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StartGamePresenterTest {
  private final StartMenuViewModel startMenu = new StartMenuViewModel(List.of("Toronto"));
  private final GameViewModel game = new GameViewModel();
  private final ViewManagerModel viewManager = new ViewManagerModel();
  private final LongestRoadViewModel longestRoadViewModel = new LongestRoadViewModel();

  private final StartGamePresenter presenter =
      new StartGamePresenter(startMenu, game, viewManager, longestRoadViewModel);

  @Test
  void theFirstClickOnTheBoardPlacesSettlement() {
    BoardViewModel board = new BoardViewModel();
    board.getState().select("ROAD", BoardState.EDGE, java.util.Set.of(3));
    int[] fired = {0};
    board.addPropertyChangeListener(e -> fired[0]++);
    new StartGamePresenter(startMenu, game, viewManager, board)
        .presentGameStarted(
            new StartGameOutputData(
                List.of("Ann", "Bob"),
                "Toronto",
                true,
                WeatherType.SUNNY,
                ResourceType.LUMBER,
                2,
                List.of(4, 9)));

    assertEquals(BoardState.VERTEX, board.getState().getSetupTarget());
    assertEquals(Set.of(4, 9), board.getState().getHighlightedVertexIds());
    assertNull(board.getState().getSelectedStructure(), "no build left over from an earlier game");
    assertEquals(1, fired[0]);
  }

  @Test
  void anErrorLeavesTheBoardAlone() {
    BoardViewModel board = new BoardViewModel();
    new StartGamePresenter(startMenu, game, viewManager, board)
        .presentError("Please select a city.");
    assertNull(board.getState().getSetupTarget());
  }

  @Test
  void rejectsNullBoardViewModel() {
    assertThrows(
        NullPointerException.class,
        () -> new StartGamePresenter(startMenu, game, viewManager, (BoardViewModel) null));
  }

  @Test
  void sunnyStartShowsTheBonusAndMovesToTheGameScreen() {
    presenter.presentGameStarted(
        new StartGameOutputData(
            List.of("Ann", "Bob"),
            "Toronto",
            true,
            WeatherType.SUNNY,
            ResourceType.LUMBER,
            2,
            List.of()));

    assertEquals(List.of("Ann", "Bob"), startMenu.getPlayerNames());
    assertEquals("Toronto", startMenu.getCityName());
    assertEquals("Weather in Toronto: Sunny", startMenu.getWeatherText());
    assertEquals("Bonus: Lumber x2", startMenu.getBonusText());
    assertEquals("", startMenu.getErrorMessage());

    assertEquals("Ann", game.getCurrentPlayerName());
    assertEquals("Place your settlement", game.getInstruction());
    assertEquals(Screen.GAME, viewManager.getActiveScreen());
  }

  @Test
  void everyBonusIsNamedAfterItsResource() {
    presenter.presentGameStarted(
        new StartGameOutputData(
            List.of("Ann", "Bob"),
            "London",
            true,
            WeatherType.STORMY,
            ResourceType.ORE,
            2,
            List.of()));
    assertEquals("Weather in London: Stormy", startMenu.getWeatherText());
    assertEquals("Bonus: Ore x2", startMenu.getBonusText());
  }

  @Test
  void fogHasNoBonus() {
    presenter.presentGameStarted(
        new StartGameOutputData(
            List.of("Ann", "Bob"), "Toronto", true, WeatherType.FOG, null, 1, List.of()));
    assertEquals("Weather in Toronto: Fog", startMenu.getWeatherText());
    assertEquals("Bonus: none", startMenu.getBonusText());
  }

  @Test
  void codeWithNoCategoryIsExplained() {
    presenter.presentGameStarted(
        new StartGameOutputData(List.of("Ann", "Bob"), "Toronto", true, null, null, 1, List.of()));
    assertTrue(startMenu.getWeatherText().contains("normal resource production"));
    assertEquals("Bonus: none", startMenu.getBonusText());
  }

  @Test
  void unavailableWeatherIsExplained() {
    presenter.presentGameStarted(
        new StartGameOutputData(List.of("Ann", "Bob"), "Toronto", false, null, null, 1, List.of()));
    assertEquals("Weather unavailable: normal resource production", startMenu.getWeatherText());
    assertEquals("Bonus: none", startMenu.getBonusText());
    assertEquals(Screen.GAME, viewManager.getActiveScreen(), "the game still starts");
  }

  @Test
  void anErrorStaysOnTheMenu() {
    presenter.presentError("Please select a city.");
    assertEquals("Please select a city.", startMenu.getErrorMessage());
    assertEquals(Screen.START_MENU, viewManager.getActiveScreen());
    assertEquals("", game.getCurrentPlayerName());
  }

  @Test
  void successfulStartClearsTheOldError() {
    presenter.presentError("Please select a city.");
    presenter.presentGameStarted(
        new StartGameOutputData(
            List.of("Ann", "Bob"),
            "Toronto",
            true,
            WeatherType.CLOUDY,
            ResourceType.BRICK,
            2,
            List.of()));
    assertEquals("", startMenu.getErrorMessage());
  }

  @Test
  void rejectsNullViewModels() {
    assertThrows(
        NullPointerException.class,
        () -> new StartGamePresenter(null, game, viewManager, longestRoadViewModel));
    assertThrows(
        NullPointerException.class,
        () -> new StartGamePresenter(startMenu, null, viewManager, longestRoadViewModel));
    assertThrows(
        NullPointerException.class,
        () -> new StartGamePresenter(startMenu, game, null, longestRoadViewModel));
  }
}
