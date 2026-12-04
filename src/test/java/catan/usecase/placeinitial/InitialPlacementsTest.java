package catan.usecase.placeinitial;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.BoardFactory;
import catan.entity.Dice;
import catan.entity.Edge;
import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.Player;
import catan.entity.SetupStep;
import catan.entity.Vertex;
import catan.entity.WeatherData;
import catan.usecase.FakeGameRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InitialPlacementsTest {
  private final Game game =
      new Game(
          BoardFactory.createStandardBoard(new Random(3)),
          List.of(new Player("Ann"), new Player("Bob")),
          WeatherData.none(),
          new Dice(new Random(1)));
  private PlaceInitialOutputData last;
  private PlaceInitialInteractor interactor;

  @BeforeEach
  void startGame() {
    game.startGame();
    FakeGameRepository repository = new FakeGameRepository();
    repository.save(game);
    interactor =
        new PlaceInitialInteractor(
            repository,
            new PlaceInitialOutputBoundary() {
              @Override
              public void presentPlacement(PlaceInitialOutputData outputData) {
                last = outputData;
              }

              @Override
              public void presentError(String message) {
                throw new AssertionError(message);
              }
            });
  }

  private void place(int id) {
    interactor.placeInitial(new PlaceInitialInputData(id));
  }

  @Test
  void everyCornerIsOpenOnAnEmptyBoard() {
    assertEquals(
        game.getBoard().getVertices().size(), InitialPlacements.validLocations(game).size());
  }

  @Test
  void theRoadCanOnlyGoNextToTheNewSettlement() {
    Vertex spot = game.getBoard().getVertices().get(10);
    place(spot.getId());

    assertEquals(SetupStep.ROAD, last.nextStep());
    assertEquals(
        Set.copyOf(spot.getAdjacentEdges().stream().map(Edge::getId).toList()),
        Set.copyOf(last.validLocations()));
  }

  @Test
  void theNextSettlementSkipsTheTakenCornerAndItsNeighbours() {
    Vertex spot = game.getBoard().getVertices().get(10);
    place(spot.getId());
    place(last.validLocations().get(0));

    Set<Integer> blocked = new HashSet<>(Set.of(spot.getId()));
    for (Edge edge : spot.getAdjacentEdges()) {
      blocked.add(edge.getVertex1().getId());
      blocked.add(edge.getVertex2().getId());
    }
    assertEquals(SetupStep.SETTLEMENT, last.nextStep());
    assertEquals(
        game.getBoard().getVertices().size() - blocked.size(), last.validLocations().size());
    assertTrue(last.validLocations().stream().noneMatch(blocked::contains));
  }

  @Test
  void everyListedPlaceIsAcceptedUntilSetupEndsAndThenNothingIsListed() {
    while (game.getPhase() == GamePhase.SETUP) {
      List<Integer> valid = InitialPlacements.validLocations(game);
      assertFalse(valid.isEmpty());
      place(valid.get(valid.size() / 2));
    }

    assertTrue(last.setupComplete());
    assertEquals(List.of(), last.validLocations());
  }
}
