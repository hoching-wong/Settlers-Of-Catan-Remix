package catan.usecase.resourceshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.BoardFactory;
import catan.entity.City;
import catan.entity.Dice;
import catan.entity.Edge;
import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.Player;
import catan.entity.ResourceHand;
import catan.entity.ResourceType;
import catan.entity.Road;
import catan.entity.Settlement;
import catan.entity.Vertex;
import catan.entity.WeatherData;
import catan.usecase.port.GameRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ResourceShopInteractorTest {

  private static class FakeGameRepository implements GameRepository {

    private Game game;
    private int saveCount;

    @Override
    public void save(Game game) {
      this.game = game;
      saveCount++;
    }

    @Override
    public Game get() {
      return game;
    }

    @Override
    public void clear() {
      game = null;
    }
  }

  private static class RecordingPresenter implements ResourceShopOutputBoundary {

    private final List<ResourceShopOutputData> successes = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    @Override
    public void prepareSuccessView(ResourceShopOutputData outputData) {
      successes.add(outputData);
    }

    @Override
    public void prepareFailView(String errorMessage) {
      errors.add(errorMessage);
    }
  }

  private final FakeGameRepository repository = new FakeGameRepository();
  private final RecordingPresenter presenter = new RecordingPresenter();

  private final ResourceShopInteractor interactor =
      new ResourceShopInteractor(repository, presenter);

  private Game setupGame() {
    Game game =
        new Game(
            BoardFactory.createStandardBoard(new Random(4)),
            List.of(new Player("Alice"), new Player("Bob")),
            WeatherData.none(),
            new Dice(new Random(1)));

    game.startGame();
    repository.save(game);

    return game;
  }

  private Game playingGame() {
    Game game = setupGame();

    while (game.getPhase() == GamePhase.SETUP) {
      Player player = game.getCurrentPlayer();

      Vertex vertex =
          game.getBoard().getVertices().stream()
              .filter(v -> game.getBoard().isValidSettlementLocation(v, player, true))
              .findFirst()
              .orElseThrow();

      game.getBoard().placeBuilding(vertex, new Settlement(player, vertex));
      game.setLastPlacedSettlement(vertex);
      game.advanceSetup();

      Edge edge = vertex.getAdjacentEdges().get(0);

      game.getBoard().placeRoad(edge, new Road(player, edge));
      game.advanceSetup();
    }

    return game;
  }

  private Game rolledGame() {
    Game game = playingGame();
    game.markRolled();

    return game;
  }

  private void exchange(String offeredResource, String requestedResource) {
    interactor.execute(new ResourceShopInputData(offeredResource, requestedResource));
  }

  private static List<Integer> resourceSnapshot(Game game) {
    List<Integer> counts = new ArrayList<>();

    for (Player player : game.getPlayers()) {
      for (ResourceType resource : ResourceType.values()) {
        counts.add(player.getResources().getResourceCount(resource));
      }
    }

    return counts;
  }

  private void assertRejected(
      Game game, String offeredResource, String requestedResource, String expectedError) {

    final List<Integer> before = resourceSnapshot(game);
    final int saveCount = repository.saveCount;

    exchange(offeredResource, requestedResource);

    assertEquals(List.of(expectedError), presenter.errors);
    assertTrue(presenter.successes.isEmpty());
    assertEquals(before, resourceSnapshot(game));
    assertEquals(saveCount, repository.saveCount);
  }

  @Test
  void successfullyExchangesFourResourcesForOne() {
    Game game = rolledGame();
    ResourceHand resources = game.getCurrentPlayer().getResources();

    resources.addResource(ResourceType.BRICK, 6);

    final int saveCount = repository.saveCount;

    exchange("BRICK", "LUMBER");

    assertEquals(2, resources.getResourceCount(ResourceType.BRICK));
    assertEquals(1, resources.getResourceCount(ResourceType.LUMBER));

    assertTrue(presenter.errors.isEmpty());
    assertEquals(1, presenter.successes.size());

    ResourceShopOutputData outputData = presenter.successes.getFirst();

    assertEquals(game.getCurrentPlayer().getName(), outputData.playerName());
    assertEquals("BRICK", outputData.offeredResource());
    assertEquals("LUMBER", outputData.requestedResource());
    assertEquals(ResourceShopInteractor.OFFERED_AMOUNT, outputData.offeredAmount());
    assertEquals(ResourceShopInteractor.REQUESTED_AMOUNT, outputData.requestedAmount());

    assertSame(game, repository.get());
    assertEquals(saveCount + 1, repository.saveCount);
  }

  @Test
  void allowsExchangeWithExactlyFourResources() {
    Game game = rolledGame();
    ResourceHand resources = game.getCurrentPlayer().getResources();

    resources.addResource(ResourceType.WOOL, 4);

    exchange("WOOL", "ORE");

    assertEquals(0, resources.getResourceCount(ResourceType.WOOL));
    assertEquals(1, resources.getResourceCount(ResourceType.ORE));

    assertTrue(presenter.errors.isEmpty());
    assertEquals(1, presenter.successes.size());
  }

  @Test
  void allowsMultipleExchangesDuringTheSameTurn() {
    Game game = rolledGame();
    ResourceHand resources = game.getCurrentPlayer().getResources();

    resources.addResource(ResourceType.GRAIN, 8);

    exchange("GRAIN", "LUMBER");
    exchange("GRAIN", "ORE");

    assertEquals(0, resources.getResourceCount(ResourceType.GRAIN));
    assertEquals(1, resources.getResourceCount(ResourceType.LUMBER));
    assertEquals(1, resources.getResourceCount(ResourceType.ORE));

    assertTrue(presenter.errors.isEmpty());
    assertEquals(2, presenter.successes.size());
  }

  @Test
  void onlyChangesTheCurrentPlayersResources() {
    Game game = rolledGame();

    Player alice = game.getPlayers().get(0);
    Player bob = game.getPlayers().get(1);

    alice.getResources().addResource(ResourceType.BRICK, 8);
    bob.getResources().addResource(ResourceType.BRICK, 8);

    exchange("BRICK", "LUMBER");

    assertEquals(4, alice.getResources().getResourceCount(ResourceType.BRICK));
    assertEquals(1, alice.getResources().getResourceCount(ResourceType.LUMBER));

    assertEquals(8, bob.getResources().getResourceCount(ResourceType.BRICK));
    assertEquals(0, bob.getResources().getResourceCount(ResourceType.LUMBER));

    assertEquals(1, presenter.successes.size());
    assertTrue(presenter.errors.isEmpty());
  }

  @Test
  void exchangesResourcesForTheNextPlayerAfterEndingTheTurn() {
    Game game = rolledGame();

    Player alice = game.getPlayers().get(0);
    Player bob = game.getPlayers().get(1);

    alice.getResources().addResource(ResourceType.BRICK, 8);
    bob.getResources().addResource(ResourceType.BRICK, 8);

    game.endTurn();
    game.markRolled();

    exchange("BRICK", "LUMBER");

    assertSame(bob, game.getCurrentPlayer());

    assertEquals(8, alice.getResources().getResourceCount(ResourceType.BRICK));
    assertEquals(0, alice.getResources().getResourceCount(ResourceType.LUMBER));

    assertEquals(4, bob.getResources().getResourceCount(ResourceType.BRICK));
    assertEquals(1, bob.getResources().getResourceCount(ResourceType.LUMBER));

    assertEquals(1, presenter.successes.size());
    assertTrue(presenter.errors.isEmpty());
  }

  @Test
  void rejectsExchangeWhenNoGameIsInProgress() {
    exchange("BRICK", "LUMBER");

    assertEquals(List.of("No game is in progress."), presenter.errors);
    assertTrue(presenter.successes.isEmpty());
    assertEquals(0, repository.saveCount);
  }

  @Test
  void rejectsExchangeDuringInitialPlacement() {
    Game game = setupGame();

    game.getCurrentPlayer().getResources().addResource(ResourceType.BRICK, 8);

    assertRejected(
        game, "BRICK", "LUMBER", "Finish placing the starting settlements and roads first.");
  }

  @Test
  void rejectsExchangeBeforeRollingDice() {
    Game game = playingGame();

    game.getCurrentPlayer().getResources().addResource(ResourceType.BRICK, 8);

    assertRejected(game, "BRICK", "LUMBER", "Roll the dice before exchanging resources.");
  }

  @Test
  void rejectsExchangeAfterGameOver() {
    Game game = rolledGame();
    Player player = game.getCurrentPlayer();

    player.getResources().addResource(ResourceType.BRICK, 8);

    for (int i = 0; i < 5; i++) {
      player.addBuilding(new City(player, new Vertex(1000 + i)));
    }

    assertTrue(game.checkVictory());
    assertEquals(GamePhase.GAME_OVER, game.getPhase());

    assertRejected(game, "BRICK", "LUMBER", "The game is over.");
  }

  @Test
  void rejectsExchangeWithMissingOfferedResource() {
    Game game = rolledGame();

    assertRejected(game, null, "LUMBER", "Please select both resources.");
  }

  @Test
  void rejectsExchangeWithMissingRequestedResource() {
    Game game = rolledGame();

    assertRejected(game, "BRICK", null, "Please select both resources.");
  }

  @Test
  void rejectsUnknownOfferedResource() {
    Game game = rolledGame();

    assertRejected(game, "GOLD", "LUMBER", "Please select valid resources.");
  }

  @Test
  void rejectsUnknownRequestedResource() {
    Game game = rolledGame();

    assertRejected(game, "BRICK", "GOLD", "Please select valid resources.");
  }

  @Test
  void rejectsExchangeBetweenIdenticalResources() {
    Game game = rolledGame();

    game.getCurrentPlayer().getResources().addResource(ResourceType.BRICK, 8);

    assertRejected(game, "BRICK", "BRICK", "Please select two different resources.");
  }

  @Test
  void rejectsExchangeWithInsufficientResources() {
    Game game = rolledGame();

    game.getCurrentPlayer().getResources().addResource(ResourceType.BRICK, 3);

    assertRejected(game, "BRICK", "LUMBER", "You do not have enough resources for this exchange.");
  }

  @Test
  void cannotUseAnotherPlayersResourcesForAnExchange() {
    Game game = rolledGame();

    Player bob = game.getPlayers().get(1);
    bob.getResources().addResource(ResourceType.BRICK, 8);

    assertRejected(game, "BRICK", "LUMBER", "You do not have enough resources for this exchange.");
  }

  @Test
  void rejectsNullDependencies() {
    assertThrows(NullPointerException.class, () -> new ResourceShopInteractor(null, presenter));

    assertThrows(NullPointerException.class, () -> new ResourceShopInteractor(repository, null));
  }

  @Test
  void rejectsNullInputData() {
    assertThrows(NullPointerException.class, () -> interactor.execute(null));
  }
}
