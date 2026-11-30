package catan.usecase.viewgamestatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.entity.Board;
import catan.entity.BoardFactory;
import catan.entity.Dice;
import catan.entity.Edge;
import catan.entity.Game;
import catan.entity.Player;
import catan.entity.ResourceType;
import catan.entity.Road;
import catan.entity.Settlement;
import catan.entity.Vertex;
import catan.entity.WeatherData;
import catan.entity.WeatherType;
import catan.framework.persistence.InMemoryGameRepository;
import catan.usecase.port.GameRepository;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Tests the current game status and the output boundary notifications. */
class ViewGameStatusInteractorTest {
  private final GameRepository repository = new InMemoryGameRepository();
  private final OutputRecorder recorder = new OutputRecorder();
  private final ViewGameStatusInputBoundary interactor =
      new ViewGameStatusInteractor(repository, recorder);

  /** Records the output boundary calls for assertions after execution. */
  private static class OutputRecorder implements ViewGameStatusOutputBoundary {
    private ViewGameStatusOutputData outputData;
    private String errorMessage;
    private int successCalls;
    private int failureCalls;

    @Override
    public void prepareSuccessView(ViewGameStatusOutputData outputData) {
      this.outputData = outputData;
      successCalls++;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      this.errorMessage = errorMessage;
      failureCalls++;
    }
  }

  @Test
  void rejectsNullRepository() {
    assertThrows(NullPointerException.class, () -> new ViewGameStatusInteractor(null, recorder));
  }

  @Test
  void rejectsNullPresenter() {
    assertThrows(NullPointerException.class, () -> new ViewGameStatusInteractor(repository, null));
  }

  @Test
  void noGameInProgress() {
    interactor.viewGameStatus();

    assertEquals("No game is in progress.", recorder.errorMessage);
    assertNull(recorder.outputData);
    assertEquals(0, recorder.successCalls);
    assertEquals(1, recorder.failureCalls);
  }

  @Test
  void retrievesCurrentGameStatus() {
    final Player alice = new Player("Alice");
    final Player bob = new Player("Bob");
    alice.getResources().addResource(ResourceType.LUMBER, 3);
    alice.getResources().addResource(ResourceType.BRICK, 2);

    saveGame(createBoard(), List.of(alice, bob), WeatherData.fromWmoCode(0));

    interactor.viewGameStatus();

    ViewGameStatusOutputData result = assertSuccessfulOutput(1);
    assertEquals(2, result.players().size());
    assertEquals("Alice", result.currentPlayerName());
    assertEquals("Alice", result.players().get(0).playerName());
    assertEquals(0, result.players().get(0).victoryPoints());
    assertEquals(resources(3, 2, 0, 0, 0), result.players().get(0).resources());
    assertEquals("Bob", result.players().get(1).playerName());
    assertEquals(0, result.players().get(1).victoryPoints());
    assertEquals(resources(0, 0, 0, 0, 0), result.players().get(1).resources());
    assertEquals(WeatherType.SUNNY, result.weatherCondition());
    assertEquals(ResourceType.LUMBER, result.bonusResource());
    assertEquals(2, result.multiplier());
  }

  @Test
  void retrievesDifferentPlayerStatusWithoutWeatherBonus() {
    final Player alice = new Player("Alice");
    final Player bob = new Player("Bob");
    alice.getResources().addResource(ResourceType.LUMBER, 4);
    bob.getResources().addResource(ResourceType.ORE, 3);
    bob.getResources().addResource(ResourceType.WOOL, 2);

    final Board board = createBoard();
    Vertex vertex = board.getVertices().get(0);
    board.placeBuilding(vertex, new Settlement(alice, vertex));
    saveGame(board, List.of(alice, bob), WeatherData.none());

    interactor.viewGameStatus();

    ViewGameStatusOutputData result = assertSuccessfulOutput(1);
    assertEquals(2, result.players().size());
    assertEquals("Alice", result.currentPlayerName());
    assertEquals("Alice", result.players().get(0).playerName());
    assertEquals(1, result.players().get(0).victoryPoints());
    assertEquals(resources(4, 0, 0, 0, 0), result.players().get(0).resources());
    assertEquals("Bob", result.players().get(1).playerName());
    assertEquals(0, result.players().get(1).victoryPoints());
    assertEquals(resources(0, 0, 0, 2, 3), result.players().get(1).resources());
    assertNull(result.weatherCondition());
    assertNull(result.bonusResource());
    assertEquals(1, result.multiplier());
  }

  @Test
  void retrievesUpdatedGameStatus() {
    final Player alice = new Player("Alice");
    final Player bob = new Player("Bob");
    final Board board = createBoard();
    final Game game = saveGame(board, List.of(alice, bob), WeatherData.none());

    interactor.viewGameStatus();

    final ViewGameStatusOutputData initialResult = assertSuccessfulOutput(1);
    assertEquals("Alice", initialResult.currentPlayerName());
    assertEquals(0, initialResult.players().get(0).victoryPoints());
    assertEquals(resources(0, 0, 0, 0, 0), initialResult.players().get(0).resources());

    final Vertex vertex = board.getVertices().get(0);
    board.placeBuilding(vertex, new Settlement(alice, vertex));
    game.setLastPlacedSettlement(vertex);
    game.advanceSetup();

    Edge edge = vertex.getAdjacentEdges().get(0);
    board.placeRoad(edge, new Road(alice, edge));
    game.advanceSetup();
    alice.getResources().addResource(ResourceType.GRAIN, 3);

    interactor.viewGameStatus();

    ViewGameStatusOutputData updatedResult = assertSuccessfulOutput(2);
    assertEquals("Bob", updatedResult.currentPlayerName());
    assertEquals(1, updatedResult.players().get(0).victoryPoints());
    assertEquals(resources(0, 0, 3, 0, 0), updatedResult.players().get(0).resources());

    assertEquals("Alice", initialResult.currentPlayerName());
    assertEquals(0, initialResult.players().get(0).victoryPoints());
    assertEquals(resources(0, 0, 0, 0, 0), initialResult.players().get(0).resources());
  }

  @Test
  void preservesFogConditionWithoutBonusForFourPlayers() {
    final Player alice = new Player("Alice");
    final Player bob = new Player("Bob");
    final Player carol = new Player("Carol");
    final Player david = new Player("David");
    david.getResources().addResource(ResourceType.GRAIN, 5);
    saveGame(createBoard(), List.of(alice, bob, carol, david), WeatherData.fromWmoCode(45));

    interactor.viewGameStatus();

    ViewGameStatusOutputData result = assertSuccessfulOutput(1);
    assertEquals(
        List.of("Alice", "Bob", "Carol", "David"),
        result.players().stream().map(ViewGameStatusOutputData.PlayerStatus::playerName).toList());
    assertEquals("Alice", result.currentPlayerName());
    assertEquals(resources(0, 0, 5, 0, 0), result.players().get(3).resources());
    assertEquals(WeatherType.FOG, result.weatherCondition());
    assertNull(result.bonusResource());
    assertEquals(1, result.multiplier());
  }

  /** Creates a reproducible standard board. */
  private static Board createBoard() {
    return BoardFactory.createStandardBoard(new Random(1));
  }

  /** Starts and stores a game with the supplied players and weather. */
  private Game saveGame(Board board, List<Player> players, WeatherData weather) {
    Game game = new Game(board, players, weather, new Dice(new Random(1)));
    game.startGame();
    repository.save(game);
    return game;
  }

  /** Checks that the expected success callbacks and no failure callbacks were received. */
  private ViewGameStatusOutputData assertSuccessfulOutput(int expectedCalls) {
    assertEquals(expectedCalls, recorder.successCalls);
    assertEquals(0, recorder.failureCalls);
    assertNull(recorder.errorMessage);
    assertNotNull(recorder.outputData);
    return recorder.outputData;
  }

  /** Creates the expected counts for all five resource types. */
  private static Map<ResourceType, Integer> resources(
      int lumber, int brick, int grain, int wool, int ore) {
    return Map.of(
        ResourceType.LUMBER, lumber,
        ResourceType.BRICK, brick,
        ResourceType.GRAIN, grain,
        ResourceType.WOOL, wool,
        ResourceType.ORE, ore);
  }
}
