package catan.usecase.build;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.Board;
import catan.entity.Building;
import catan.entity.City;
import catan.entity.Edge;
import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.LongestRoadCalculator;
import catan.entity.Player;
import catan.entity.ResourceType;
import catan.entity.Road;
import catan.entity.Settlement;
import catan.entity.StructureType;
import catan.entity.Vertex;
import catan.usecase.FakeGameRepository;
import catan.usecase.TestGames;
import catan.usecase.boardstate.BoardSnapshot;
import catan.usecase.build.placement.PlacementStrategies;
import catan.usecase.longestroad.LongestRoadInteractor;
import catan.usecase.recordwin.RecordWinInputBoundary;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BuildInteractorTest {
  private final FakeGameRepository repo = new FakeGameRepository();
  private final Recorder presenter = new Recorder();
  private final List<String> recordedWinners = new ArrayList<>();
  private final RecordWinInputBoundary recordWin = data -> recordedWinners.add(data.winnerName());
  private final BuildInteractor interactor =
      new BuildInteractor(repo, presenter, new LongestRoadInteractor(), recordWin);
  private final PlacementStrategies placements = PlacementStrategies.standard();

  private static class Recorder implements BuildOutputBoundary {
    BuildOutputData success;
    String error;

    @Override
    public void prepareSuccessView(BuildOutputData outputData) {
      success = outputData;
      error = null;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
      success = null;
    }
  }

  /** A game in regular play where Ann has rolled and holds 5 of every resource. */
  private Game readyGame() {
    Game game = TestGames.playingGame(4, "Ann", "Bob");
    game.markRolled();
    TestGames.give(game.getCurrentPlayer(), 5);
    repo.game = game;
    return game;
  }

  private int firstValid(Game game, StructureType type) {
    return placements.get(type).validLocations(game.getBoard(), game.getCurrentPlayer()).get(0);
  }

  /**
   * What a failed build must not change: the whole hand, the roads, the buildings and the points.
   */
  private record PlayerState(
      Map<ResourceType, Integer> hand, int roads, int buildings, int victoryPoints) {
    static PlayerState of(Player p) {
      Map<ResourceType, Integer> hand = new EnumMap<>(ResourceType.class);
      for (ResourceType type : ResourceType.values()) {
        hand.put(type, p.getResources().getResourceCount(type));
      }
      return new PlayerState(
          hand, p.getRoads().size(), p.getBuildings().size(), p.getVictoryPoints());
    }
  }

  private static void assertUnchanged(PlayerState before, Player p) {
    assertEquals(before, PlayerState.of(p), "a failed build changed " + p.getName() + "'s state");
  }

  @Test
  void noGameFails() {
    interactor.execute(new BuildInputData(StructureType.ROAD, 0));
    assertEquals("No game is in progress.", presenter.error);
  }

  @Test
  void mustRollFirst() {
    Game game = TestGames.playingGame(4, "Ann", "Bob");
    TestGames.give(game.getCurrentPlayer(), 5);
    repo.game = game;
    PlayerState before = PlayerState.of(game.getCurrentPlayer());
    interactor.execute(
        new BuildInputData(StructureType.ROAD, firstValid(game, StructureType.ROAD)));
    assertEquals("Roll the dice before building.", presenter.error);
    assertUnchanged(before, game.getCurrentPlayer());
  }

  @Test
  void buildsRoadAndPays() {
    Game game = readyGame();
    final Player ann = game.getCurrentPlayer();
    int edge = firstValid(game, StructureType.ROAD);
    interactor.execute(new BuildInputData(StructureType.ROAD, edge));

    assertNull(presenter.error);
    assertTrue(game.getBoard().getEdge(edge).isOccupied());
    assertSame(ann, game.getBoard().getEdge(edge).getRoad().getOwner());
    assertEquals(3, ann.getRoads().size());
    assertEquals(4, ann.getResources().getResourceCount(ResourceType.LUMBER));
    assertEquals(4, ann.getResources().getResourceCount(ResourceType.BRICK));
    assertEquals(5, ann.getResources().getResourceCount(ResourceType.ORE));
    assertEquals("ROAD", presenter.success.structure());
    assertEquals("Ann", presenter.success.playerName());
    assertEquals(4, presenter.success.resources().get("LUMBER"));
    assertEquals(0, presenter.success.board().edges().get(edge).ownerIndex());
    assertEquals(1, repo.gameSaves);
  }

  @Test
  void invalidLocationIsRejectedAndNothingIsSpent() {
    Game game = readyGame();
    Player ann = game.getCurrentPlayer();
    // an edge far from Ann's network: one that is not valid
    List<Integer> valid = placements.get(StructureType.ROAD).validLocations(game.getBoard(), ann);
    int invalid = 0;
    while (valid.contains(invalid) || game.getBoard().getEdge(invalid).isOccupied()) {
      invalid++;
    }
    PlayerState before = PlayerState.of(ann);
    interactor.execute(new BuildInputData(StructureType.ROAD, invalid));
    assertTrue(presenter.error.startsWith("A road must go on an empty edge"));
    assertUnchanged(before, ann);
    assertFalse(game.getBoard().getEdge(invalid).isOccupied());
  }

  @Test
  void outOfRangeIdIsJustInvalid() {
    Player ann = readyGame().getCurrentPlayer();
    final PlayerState before = PlayerState.of(ann);
    interactor.execute(new BuildInputData(StructureType.SETTLEMENT, 999));
    assertTrue(presenter.error.startsWith("A settlement must go"));
    interactor.execute(new BuildInputData(StructureType.ROAD, -5));
    assertTrue(presenter.error.startsWith("A road must go"));
    assertUnchanged(before, ann);
  }

  @Test
  void cannotAfford() {
    Game game = TestGames.playingGame(4, "Ann", "Bob");
    game.markRolled();
    repo.game = game;
    PlayerState before = PlayerState.of(game.getCurrentPlayer());
    interactor.execute(new BuildInputData(StructureType.SETTLEMENT, 0));
    assertEquals(
        "Not enough resources. A settlement costs 1 lumber, 1 brick, 1 grain, 1 wool.",
        presenter.error);
    assertUnchanged(before, game.getCurrentPlayer());
  }

  @Test
  void settlementAfterExtendingTheRoad() {
    Game game = readyGame();
    Player ann = game.getCurrentPlayer();
    // build roads until a settlement spot opens up
    while (placements
        .get(StructureType.SETTLEMENT)
        .validLocations(game.getBoard(), ann)
        .isEmpty()) {
      interactor.execute(
          new BuildInputData(StructureType.ROAD, firstValid(game, StructureType.ROAD)));
      assertNull(presenter.error);
    }
    int vertex = firstValid(game, StructureType.SETTLEMENT);
    final int pointsBefore = ann.getVictoryPoints();
    interactor.execute(new BuildInputData(StructureType.SETTLEMENT, vertex));
    assertNull(presenter.error);
    assertTrue(game.getBoard().getVertex(vertex).getBuilding() instanceof Settlement);
    assertEquals(pointsBefore + 1, presenter.success.victoryPoints());
    assertEquals(
        BoardSnapshot.SETTLEMENT, presenter.success.board().vertices().get(vertex).building());
  }

  @Test
  void cityUpgradesOwnSettlement() {
    Game game = readyGame();
    Player ann = game.getCurrentPlayer();
    Vertex own = ann.getBuildings().get(0).getLocation();
    interactor.execute(new BuildInputData(StructureType.CITY, own.getId()));
    assertNull(presenter.error);
    assertTrue(own.getBuilding() instanceof City);
    assertEquals(3, ann.getVictoryPoints());
    assertEquals(3, ann.getResources().getResourceCount(ResourceType.GRAIN));
    assertEquals(2, ann.getResources().getResourceCount(ResourceType.ORE));
    assertEquals(
        BoardSnapshot.CITY, presenter.success.board().vertices().get(own.getId()).building());
  }

  @Test
  void cityOnOpponentOrEmptyVertexIsRejected() {
    Game game = readyGame();
    Player ann = game.getCurrentPlayer();
    Player bob = game.getPlayers().get(1);
    final PlayerState annBefore = PlayerState.of(ann);
    final PlayerState bobBefore = PlayerState.of(bob);
    int bobs = bob.getBuildings().get(0).getLocation().getId();
    interactor.execute(new BuildInputData(StructureType.CITY, bobs));
    assertEquals(
        "A city can only be built by upgrading one of your own settlements.", presenter.error);
    int empty = 0;
    while (game.getBoard().getVertex(empty).isOccupied()) {
      empty++;
    }
    interactor.execute(new BuildInputData(StructureType.CITY, empty));
    assertNotNull(presenter.error);
    assertUnchanged(annBefore, ann);
    assertUnchanged(bobBefore, bob);
  }

  /** Ann has rolled and holds 9 points; upgrading her first settlement wins the game. */
  private Game gameOneUpgradeFromWinning() {
    Game game = readyGame();
    Player ann = game.getCurrentPlayer();
    Board board = game.getBoard();
    // give Ann extra settlements far from everything until she has 9 points
    for (Vertex v : board.getVertices()) {
      if (ann.getVictoryPoints() >= 9) {
        break;
      }
      if (board.isValidSettlementLocation(v, ann, true)) {
        board.placeBuilding(v, new Settlement(ann, v));
      }
    }
    assertEquals(9, ann.getVictoryPoints());
    return game;
  }

  private static BuildInputData winningUpgrade(Game game) {
    Building settlement = game.getCurrentPlayer().getBuildings().get(0);
    return new BuildInputData(StructureType.CITY, settlement.getLocation().getId());
  }

  @Test
  void reachingTenPointsEndsTheGame() {
    Game game = gameOneUpgradeFromWinning();
    interactor.execute(winningUpgrade(game));
    assertTrue(presenter.success.gameOver());
    assertEquals("Ann", presenter.success.winnerName());
    assertEquals(GamePhase.GAME_OVER, game.getPhase());

    interactor.execute(new BuildInputData(StructureType.ROAD, 0));
    assertEquals("The game is over.", presenter.error);
    assertEquals(
        List.of("Ann"), recordedWinners, "a build after the game is over must not record again");
  }

  @Test
  void winningBuildReportsTheFinalScoresOfEveryPlayer() {
    Game game = gameOneUpgradeFromWinning();

    interactor.execute(winningUpgrade(game));

    var result = presenter.success.result();
    assertEquals("Ann", result.winnerName());
    assertEquals(game.getPlayers().size(), result.scores().size());
    assertEquals(10, result.scores().get(0).points());
  }

  @Test
  void buildThatDoesNotWinHasNoResult() {
    Game game = readyGame();

    interactor.execute(
        new BuildInputData(StructureType.ROAD, firstValid(game, StructureType.ROAD)));

    assertNull(presenter.success.result());
  }

  // ---- recording the win (UC9) ----

  @Test
  void winIsRecordedOnceWithTheWinnersName() {
    Game game = gameOneUpgradeFromWinning();

    interactor.execute(winningUpgrade(game));

    assertEquals(List.of("Ann"), recordedWinners);
  }

  @Test
  void buildThatDoesNotWinRecordsNothing() {
    Game game = readyGame();

    interactor.execute(
        new BuildInputData(StructureType.ROAD, firstValid(game, StructureType.ROAD)));

    assertNull(presenter.error);
    assertFalse(presenter.success.gameOver());
    assertTrue(recordedWinners.isEmpty());
  }

  @Test
  void failedBuildRecordsNothing() {
    readyGame();

    interactor.execute(new BuildInputData(StructureType.ROAD, -1));

    assertNotNull(presenter.error);
    assertTrue(recordedWinners.isEmpty());
  }

  @Test
  void noGameInProgressRecordsNothing() {
    repo.game = null;

    interactor.execute(new BuildInputData(StructureType.ROAD, 0));

    assertEquals("No game is in progress.", presenter.error);
    assertTrue(recordedWinners.isEmpty());
  }

  @Test
  void theWinIsRecordedAfterTheGameIsSavedAndBeforeTheResultIsPresented() {
    Game game = gameOneUpgradeFromWinning();
    List<String> seen = new ArrayList<>();
    BuildInteractor checking =
        new BuildInteractor(
            repo,
            presenter,
            new LongestRoadInteractor(),
            data -> {
              seen.add("saves=" + repo.gameSaves + ",presented=" + (presenter.success != null));
            });

    checking.execute(winningUpgrade(game));

    assertEquals(List.of("saves=1,presented=false"), seen);
    assertNotNull(presenter.success);
  }

  // ---- Longest Road (UC6) and the win (UC9) together ----

  /**
   * Ann has rolled and holds the given points from settlements. She has a connected road of 4
   * segments, so one more road makes 5 and gives her Longest Road (+2 points). Returns the edge
   * that builds the fifth segment.
   */
  private int gameOneRoadFromLongestRoad(int points) {
    Game game = readyGame();
    Player ann = game.getCurrentPlayer();
    Board board = game.getBoard();
    Vertex end = firstRoadEdgeOf(ann, board).getVertex2();
    for (int i = 0; i < 3; i++) {
      Edge next = roadEdgeNextTo(game, end);
      board.placeRoad(next, new Road(ann, next));
      end = next.getOtherVertex(end);
    }
    for (Vertex v : board.getVertices()) {
      if (ann.getVictoryPoints() >= points) {
        break;
      }
      if (board.isValidSettlementLocation(v, ann, true)) {
        board.placeBuilding(v, new Settlement(ann, v));
      }
    }
    assertEquals(points, ann.getVictoryPoints());
    assertEquals(4, LongestRoadCalculator.longestRoadOf(ann, board));
    assertFalse(ann.hasLongestRoad());
    return roadEdgeNextTo(game, end).getId();
  }

  private static Edge firstRoadEdgeOf(Player player, Board board) {
    return board.getEdges().stream()
        .filter(e -> e.isOccupied() && e.getRoad().getOwner() == player)
        .findFirst()
        .orElseThrow();
  }

  /** A road Ann may build that starts at the given vertex. */
  private Edge roadEdgeNextTo(Game game, Vertex vertex) {
    Board board = game.getBoard();
    return placements
        .get(StructureType.ROAD)
        .validLocations(board, game.getCurrentPlayer())
        .stream()
        .map(board::getEdge)
        .filter(e -> e.getVertex1() == vertex || e.getVertex2() == vertex)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void longestRoadBonusThatReachesTenPointsWinsAndIsRecordedOnce() {
    int lastRoad = gameOneRoadFromLongestRoad(8);
    Game game = repo.game;
    Player ann = game.getCurrentPlayer();

    interactor.execute(new BuildInputData(StructureType.ROAD, lastRoad));

    assertNull(presenter.error);
    assertTrue(ann.hasLongestRoad());
    assertEquals(10, ann.getVictoryPoints());
    assertEquals("Ann", presenter.success.longestRoadHolder());
    assertEquals(10, presenter.success.victoryPoints());
    assertTrue(presenter.success.gameOver());
    assertEquals("Ann", presenter.success.winnerName());
    assertEquals(GamePhase.GAME_OVER, game.getPhase());
    assertEquals(List.of("Ann"), recordedWinners);

    interactor.execute(new BuildInputData(StructureType.ROAD, 0));
    assertEquals("The game is over.", presenter.error);
    assertEquals(List.of("Ann"), recordedWinners, "a build after the win must not record again");
  }

  @Test
  void longestRoadBonusThatStaysBelowTenPointsRecordsNothing() {
    int lastRoad = gameOneRoadFromLongestRoad(7);
    Game game = repo.game;
    Player ann = game.getCurrentPlayer();

    interactor.execute(new BuildInputData(StructureType.ROAD, lastRoad));

    assertNull(presenter.error);
    assertTrue(ann.hasLongestRoad());
    assertEquals(9, ann.getVictoryPoints());
    assertFalse(presenter.success.gameOver());
    assertEquals(GamePhase.PLAYING, game.getPhase());
    assertTrue(recordedWinners.isEmpty());
  }

  @Test
  void onlySuccessfulBuildCallsLongestRoadAfterPlacement() {
    Game game = readyGame();
    int edge = firstValid(game, StructureType.ROAD);
    List<Game> receivedGames = new ArrayList<>();
    LongestRoadInteractor longestRoadInteractor = new LongestRoadInteractor();

    BuildInteractor buildInteractor =
        new BuildInteractor(
            repo,
            presenter,
            inputData -> {
              receivedGames.add(inputData.game());
              assertTrue(game.getBoard().getEdge(edge).isOccupied());
              assertEquals(0, repo.gameSaves);
              return longestRoadInteractor.execute(inputData);
            },
            recordWin);

    buildInteractor.execute(new BuildInputData(StructureType.ROAD, -1));

    assertNotNull(presenter.error);
    assertTrue(receivedGames.isEmpty());

    buildInteractor.execute(new BuildInputData(StructureType.ROAD, edge));

    assertNull(presenter.error);
    assertEquals(1, receivedGames.size());
    assertSame(game, receivedGames.get(0));
    assertEquals(1, repo.gameSaves);
  }
}
