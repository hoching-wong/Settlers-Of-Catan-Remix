package catan.interfaceadapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.City;
import catan.entity.CityLocation;
import catan.entity.Edge;
import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.Player;
import catan.entity.ResourceHand;
import catan.entity.ResourceType;
import catan.entity.Vertex;
import catan.framework.persistence.InMemoryGameRepository;
import catan.interfaceadapter.controller.EndTurnController;
import catan.interfaceadapter.controller.PlaceInitialController;
import catan.interfaceadapter.controller.RestartGameController;
import catan.interfaceadapter.controller.RollDiceController;
import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.presenter.EndTurnPresenter;
import catan.interfaceadapter.presenter.GameOverPresenter;
import catan.interfaceadapter.presenter.PlaceInitialPresenter;
import catan.interfaceadapter.presenter.RestartGamePresenter;
import catan.interfaceadapter.presenter.RollDicePresenter;
import catan.interfaceadapter.presenter.StartGamePresenter;
import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.GameOverViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import catan.interfaceadapter.viewmodel.ScoreEntry;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel.Screen;
import catan.usecase.endturn.EndTurnInteractor;
import catan.usecase.placeinitial.PlaceInitialInteractor;
import catan.usecase.restartgame.GameResult;
import catan.usecase.restartgame.RestartGameInteractor;
import catan.usecase.rolldice.RollDiceInteractor;
import catan.usecase.startgame.StartGameInteractor;
import catan.usecase.weather.WeatherDataAccessInterface;
import catan.usecase.weather.WeatherInteractor;
import catan.usecase.weather.WeatherUnavailableException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Plays a whole game through the controllers, the real use cases and the presenters, and checks
 * what the screens would show. This is the wiring AppBuilder does for the real app.
 */
class GameFlowTest {
  private final InMemoryGameRepository repository = new InMemoryGameRepository();
  private boolean weatherDown;

  private final StartMenuViewModel startMenu =
      new StartMenuViewModel(CityLocation.defaults().stream().map(CityLocation::getName).toList());
  private final GameViewModel gameView = new GameViewModel();

  /** The previous action as one line of text. */
  private String previousAction() {
    StringBuilder text = new StringBuilder();
    for (ActionPart part : gameView.getPreviousAction()) {
      text.append(part.text());
    }
    return text.toString();
  }

  private final GameOverViewModel gameOverView = new GameOverViewModel();
  private final ViewManagerModel viewManager = new ViewManagerModel();
  private final LongestRoadViewModel longestRoadViewModel = new LongestRoadViewModel();

  private final WeatherDataAccessInterface weather =
      city -> {
        if (weatherDown) {
          throw new WeatherUnavailableException("offline");
        }
        return 61; // rainy: grain x2
      };

  private final StartGameController startGame =
      new StartGameController(
          new StartGameInteractor(
              repository,
              new WeatherInteractor(weather),
              new StartGamePresenter(startMenu, gameView, viewManager, longestRoadViewModel),
              new Random(8)));
  private final PlaceInitialController placeInitial =
      new PlaceInitialController(
          new PlaceInitialInteractor(repository, new PlaceInitialPresenter(gameView)));
  private final RollDiceController roll =
      new RollDiceController(new RollDiceInteractor(repository, new RollDicePresenter(gameView)));
  private final EndTurnController endTurn =
      new EndTurnController(new EndTurnInteractor(repository, new EndTurnPresenter(gameView)));
  private final RestartGameController restart =
      new RestartGameController(
          new RestartGameInteractor(
              repository,
              new RestartGamePresenter(startMenu, gameView, gameOverView, viewManager)));
  private final GameOverPresenter gameOverPresenter =
      new GameOverPresenter(gameOverView, viewManager);

  private Game game() {
    return repository.get();
  }

  /** Replaces the current player's hand with one of each of these resources. */
  private void giveCurrentPlayerOnly(ResourceType... resources) {
    ResourceHand hand = game().getCurrentPlayer().getResources();
    for (ResourceType type : ResourceType.values()) {
      hand.removeResource(type, hand.getResourceCount(type));
    }
    for (ResourceType type : resources) {
      hand.addResource(type, 1);
    }
  }

  private void clickFirstValidSettlement() {
    Game g = game();
    Player p = g.getCurrentPlayer();
    Vertex spot =
        g.getBoard().getVertices().stream()
            .filter(v -> g.getBoard().isValidSettlementLocation(v, p, true))
            .findFirst()
            .orElseThrow();
    placeInitial.place(spot.getId());
  }

  private void clickFirstFreeRoad() {
    Edge edge =
        game().getLastPlacedSettlement().getAdjacentEdges().stream()
            .filter(e -> !e.isOccupied())
            .findFirst()
            .orElseThrow();
    placeInitial.place(edge.getId());
  }

  @Test
  void theWholeGameFromStartMenuToVictoryAndBack() {
    final List<Object> endTurnQuestions = new ArrayList<>();
    gameView.addPropertyChangeListener(
        event -> {
          if (GameViewModel.END_TURN_QUESTION.equals(event.getPropertyName())) {
            endTurnQuestions.add(event.getNewValue());
          }
        });

    // --- start menu ---
    assertEquals(Screen.START_MENU, viewManager.getActiveScreen());
    assertTrue(startMenu.getCityNames().contains("Toronto"));

    startGame.startGame(List.of("Ann", "Bob"), null);
    assertEquals("Please select a city.", startMenu.getErrorMessage());
    assertEquals(Screen.START_MENU, viewManager.getActiveScreen());

    startGame.startGame(List.of("Ann", "Bob"), "Toronto");
    assertEquals(Screen.GAME, viewManager.getActiveScreen());
    assertEquals("", startMenu.getErrorMessage());
    assertEquals("Weather in Toronto: Rainy", startMenu.getWeatherText());
    assertEquals("Bonus: Grain x2", startMenu.getBonusText());
    assertEquals("Ann", gameView.getCurrentPlayerName());
    assertEquals("Place your settlement", gameView.getInstruction());

    // --- setup: a bad click first, then the real placements ---
    placeInitial.place(999);
    assertEquals("That is not a place on the board.", gameView.getErrorMessage());
    assertEquals("Ann", gameView.getCurrentPlayerName());

    clickFirstValidSettlement();
    assertEquals("", gameView.getErrorMessage());
    assertEquals("Ann", gameView.getCurrentPlayerName());
    assertEquals("Place your road", gameView.getInstruction());
    clickFirstFreeRoad();
    assertEquals("Bob", gameView.getCurrentPlayerName());
    assertEquals("Place your settlement", gameView.getInstruction());

    // Ann's first turn is placed above; the snake order leaves Bob, Bob, then Ann
    while (game().getPhase() == GamePhase.SETUP) {
      clickFirstValidSettlement();
      clickFirstFreeRoad();
    }
    assertEquals("Ann", gameView.getCurrentPlayerName());
    assertEquals("Roll Dice", gameView.getInstruction());
    assertEquals("Setup complete.", gameView.getMessage());
    for (Player p : game().getPlayers()) {
      assertEquals(2, p.getBuildings().size());
      assertEquals(2, p.getRoads().size());
    }

    // --- turns ---
    endTurn.endTurn();
    assertEquals("Roll the dice before ending your turn.", gameView.getErrorMessage());
    assertEquals("Ann", gameView.getCurrentPlayerName());

    roll.rollDice();
    assertTrue(previousAction().startsWith("Ann rolled a"), previousAction());
    assertEquals("Build, Trade, End Turn", gameView.getInstruction());
    assertEquals("", gameView.getErrorMessage());
    assertTrue(game().hasRolled());

    // Ann can still build a road, so she is asked first and it stays her turn until she says yes
    giveCurrentPlayerOnly(ResourceType.LUMBER, ResourceType.BRICK);
    endTurn.endTurn();
    assertEquals(List.of("You can still build. End your turn anyway?"), endTurnQuestions);
    assertEquals("Ann", gameView.getCurrentPlayerName());
    assertEquals("Build, Trade, End Turn", gameView.getInstruction());
    assertTrue(game().hasRolled());

    endTurn.confirmEndTurn();
    assertEquals(1, endTurnQuestions.size(), "not asked again");
    assertEquals("", gameView.getErrorMessage());
    assertEquals("Bob", gameView.getCurrentPlayerName());
    assertEquals("Roll Dice", gameView.getInstruction());
    assertEquals("Ann ended their turn.", previousAction());

    roll.rollDice();
    assertTrue(previousAction().startsWith("Bob rolled a"), previousAction());

    // Bob cannot build anything, so his turn ends straight away
    giveCurrentPlayerOnly();
    endTurn.endTurn();
    assertEquals(1, endTurnQuestions.size());
    assertEquals("Ann", gameView.getCurrentPlayerName());
    assertEquals("Bob ended their turn.", previousAction());

    roll.rollDice();
    giveCurrentPlayerOnly();
    endTurn.endTurn();
    assertEquals("Bob", gameView.getCurrentPlayerName());

    // --- victory ---
    Player bob = game().getCurrentPlayer();
    for (int i = 0; i < 4; i++) {
      bob.addBuilding(new City(bob, new Vertex(2000 + i)));
    }
    assertTrue(game().checkVictory());
    gameOverPresenter.presentGameOver(GameResult.from(game()));
    assertEquals(Screen.GAME_OVER, viewManager.getActiveScreen());
    assertEquals("Bob", gameOverView.getWinnerName());
    assertEquals(
        List.of(new ScoreEntry("Ann", 2, false), new ScoreEntry("Bob", 10, true)),
        gameOverView.getScores());

    // nothing more can be played
    endTurn.endTurn();
    assertEquals("The game is over.", gameView.getErrorMessage());
    roll.rollDice();
    assertEquals("The game is over.", gameView.getErrorMessage());

    // --- back to the menu, and a second game works ---
    restart.returnToMenu();
    assertEquals(Screen.START_MENU, viewManager.getActiveScreen());
    assertNull(repository.get());
    assertEquals("", gameView.getCurrentPlayerName());
    assertEquals("", gameOverView.getWinnerName());
    assertTrue(startMenu.getPlayerNames().isEmpty());

    startGame.startGame(List.of("Cat", "Dan", "Eve"), "London");
    assertEquals(Screen.GAME, viewManager.getActiveScreen());
    assertEquals("Cat", gameView.getCurrentPlayerName());
    assertEquals(3, game().getPlayers().size());
  }

  @Test
  void weatherFailureStillStartsTheGameAndSaysSo() {
    weatherDown = true;
    startGame.startGame(List.of("Ann", "Bob"), "Tokyo");
    assertEquals(Screen.GAME, viewManager.getActiveScreen());
    assertEquals("Weather unavailable: normal resource production", startMenu.getWeatherText());
    assertEquals("Bonus: none", startMenu.getBonusText());
  }

  @Test
  void returningToTheMenuDoesNothingWhileGameIsStillOn() {
    startGame.startGame(List.of("Ann", "Bob"), "Toronto");
    Game before = game();
    restart.returnToMenu();
    assertEquals("The game is not over yet.", gameOverView.getErrorMessage());
    assertSame(before, game());
    assertEquals(Screen.GAME, viewManager.getActiveScreen());
  }
}
