package interface_adapter.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.BoardFactory;
import interface_adapter.boardstate.BoardGeometry;
import interface_adapter.boardstate.BoardPoint;
import interface_adapter.boardstate.BoardState;
import interface_adapter.boardstate.BoardStateMapper;
import interface_adapter.boardstate.BoardViewModel;
import interface_adapter.boardstate.EdgeView;
import interface_adapter.boardstate.TileView;
import interface_adapter.boardstate.VertexView;
import interface_adapter.build.BuildMenuViewModel;
import interface_adapter.build.BuildPresenter;
import interface_adapter.generateboard.GenerateBoardPresenter;
import interface_adapter.longestroad.LongestRoadPresenter;
import interface_adapter.longestroad.LongestRoadViewModel;
import interface_adapter.restartgame.GameOverPresenter;
import interface_adapter.restartgame.GameOverViewModel;
import interface_adapter.selectstructure.SelectStructurePresenter;
import interface_adapter.shared.ActionPart;
import interface_adapter.shared.GameViewModel;
import interface_adapter.shared.ViewManagerModel;
import interface_adapter.shared.ViewManagerModel.Screen;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;
import use_case.boardstate.BoardSnapshot;
import use_case.boardstate.BoardSnapshotMapper;
import use_case.build.BuildOutputData;
import use_case.generateboard.GenerateBoardOutputData;
import use_case.restartgame.GameResult;
import use_case.restartgame.PlayerScore;
import use_case.selectstructure.SelectStructureOutputData;

class BoardPresentersTest {
  private final BoardViewModel vm = new BoardViewModel();
  private final LongestRoadViewModel longestRoadViewModel = new LongestRoadViewModel();
  private final BoardSnapshot snapshot =
      BoardSnapshotMapper.of(BoardFactory.createStandardBoard(new Random(3)), List.of());
  private int fired;

  BoardPresentersTest() {
    vm.addPropertyChangeListener(e -> fired++);
  }

  @Test
  void geometryMatchesTheFactory() {
    BoardPoint centre = BoardGeometry.centre(0, 0);
    assertEquals(0, centre.x(), 1e-9);
    assertEquals(0, centre.y(), 1e-9);
    for (int i = 0; i < 6; i++) {
      BoardPoint c = BoardGeometry.corner(0, 0, i);
      assertEquals(1.0, Math.hypot(c.x(), c.y()), 1e-9);
    }
    assertEquals(1, BoardGeometry.pips(2));
    assertEquals(5, BoardGeometry.pips(8));
    assertEquals(0, BoardGeometry.pips(0));
  }

  @Test
  void sharedCornersGetOnePositionAndEdgesAreOneUnitLong() {
    BoardState state = new BoardState();
    BoardStateMapper.applySnapshot(state, snapshot);
    assertEquals(19, state.getTiles().size());
    assertEquals(54, state.getVertices().size());
    for (EdgeView e : state.getEdges()) {
      assertNotNull(e.from());
      assertEquals(1.0, Math.hypot(e.to().x() - e.from().x(), e.to().y() - e.from().y()), 1e-9);
    }
    // every tile's corner list lands on the vertex positions
    for (int t = 0; t < 19; t++) {
      TileView tile = state.getTiles().get(t);
      for (int i = 0; i < 6; i++) {
        VertexView v = state.getVertices().get(snapshot.tiles().get(t).cornerVertexIds().get(i));
        assertEquals(tile.corners().get(i).x(), v.position().x(), 1e-9);
        assertEquals(tile.corners().get(i).y(), v.position().y(), 1e-9);
      }
    }
  }

  @Test
  void newBoardClearsTheMessageInsteadOfAnnouncingIt() {
    vm.getState().setMessage("Not enough resources.", true);

    new GenerateBoardPresenter(vm).prepareSuccessView(new GenerateBoardOutputData(snapshot));

    assertEquals("", vm.getState().getMessage());
    assertFalse(vm.getState().isError());
  }

  @Test
  void generatePresenterFillsTheBoard() {
    new GenerateBoardPresenter(vm).prepareSuccessView(new GenerateBoardOutputData(snapshot));
    assertEquals(19, vm.getState().getTiles().size());
    TileView any = vm.getState().getTiles().get(0);
    assertEquals(any.numberToken() == 6 || any.numberToken() == 8, any.red());
    assertFalse(vm.getState().isError());
    assertEquals(1, fired);
  }

  @Test
  void selectPresenterHighlightsAndFailClears() {
    SelectStructurePresenter p = new SelectStructurePresenter(vm);
    p.prepareSuccessView(new SelectStructureOutputData("ROAD", "EDGE", List.of(3, 4), "Ann"));
    assertEquals("ROAD", vm.getState().getSelectedStructure());
    assertEquals(BoardState.EDGE, vm.getState().getTargetKind());
    assertEquals(2, vm.getState().getHighlightedEdgeIds().size());
    assertTrue(vm.getState().getHighlightedVertexIds().isEmpty());
    assertTrue(vm.getState().getMessage().contains("edge"));

    p.prepareFailView("Roll the dice before building.");
    assertNull(vm.getState().getSelectedStructure());
    assertTrue(vm.getState().getHighlightedEdgeIds().isEmpty());
    assertTrue(vm.getState().isError());
  }

  @Test
  void chosenStructureIsPlacedFromTheBuildMenu() {
    BuildMenuViewModel menu = new BuildMenuViewModel();

    new SelectStructurePresenter(vm, menu)
        .prepareSuccessView(new SelectStructureOutputData("CITY", "VERTEX", List.of(7), "Ann"));

    assertEquals("CITY", menu.getBuilding());
    assertEquals("Place the city on the valid highlighted locations.", menu.getMessage());
    assertEquals("CITY", vm.getState().getSelectedStructure());
    assertEquals(java.util.Set.of(7), vm.getState().getHighlightedVertexIds());
    assertEquals("", vm.getState().getMessage(), "the menu says where to place it");
  }

  @Test
  void buildErrorShowsInTheMenuNotOnTheBoard() {
    BuildMenuViewModel menu = new BuildMenuViewModel();
    vm.getState().select("ROAD", BoardState.EDGE, java.util.Set.of(3));
    vm.getState().setMessage("Ann: click a highlighted edge to build a road.", false);

    new SelectStructurePresenter(vm, menu).prepareFailView("You do not have enough resources.");

    assertEquals("You do not have enough resources.", menu.getMessage());
    assertTrue(menu.isError());
    assertFalse(menu.isBuilding());
    assertEquals("", vm.getState().getMessage());
    assertFalse(vm.getState().isError());
    assertNull(vm.getState().getSelectedStructure());
  }

  @Test
  void placingTheStructureTakesTheBuildMenuBackToNormal() {
    BuildMenuViewModel menu = new BuildMenuViewModel();
    menu.setBuilding("SETTLEMENT");
    vm.getState().select("SETTLEMENT", BoardState.VERTEX, java.util.Set.of(1));
    BuildPresenter p =
        new BuildPresenter(vm, new LongestRoadPresenter(longestRoadViewModel), () -> {}, menu);

    p.prepareFailView("nope");
    assertTrue(menu.isBuilding(), "still placing after a rejected spot");

    p.prepareSuccessView(
        new BuildOutputData("SETTLEMENT", 1, "Ann", 3, Map.of("ORE", 0), "", 0, null, snapshot));
    assertFalse(menu.isBuilding());
    assertEquals("", menu.getMessage());
  }

  @Test
  void buildPresenterKeepsSelectionOnFailAndClearsOnSuccess() {
    vm.getState().select("SETTLEMENT", BoardState.VERTEX, java.util.Set.of(1));
    BuildPresenter p = new BuildPresenter(vm, new LongestRoadPresenter(longestRoadViewModel));

    p.prepareFailView("nope");
    assertEquals("SETTLEMENT", vm.getState().getSelectedStructure());
    assertTrue(vm.getState().isError());

    p.prepareSuccessView(
        new BuildOutputData(
            "SETTLEMENT",
            1,
            "Ann",
            10,
            Map.of("ORE", 0),
            "Ann",
            5,
            new GameResult("Ann", List.of(new PlayerScore("Ann", 10), new PlayerScore("Bob", 2))),
            snapshot));

    assertNull(vm.getState().getSelectedStructure());
    assertFalse(vm.getState().isError());
    assertTrue(vm.getState().getMessage().contains("Longest Road"));
    assertTrue(vm.getState().getMessage().contains("wins"));

    assertEquals("Ann", longestRoadViewModel.getHolderName());
    assertEquals(5, longestRoadViewModel.getRoadLength());
  }

  @Test
  void winningBuildShowsTheVictoryScreen() {
    GameOverViewModel gameOver = new GameOverViewModel();
    ViewManagerModel viewManager = new ViewManagerModel();
    viewManager.setActiveScreen(Screen.GAME);
    BuildPresenter p =
        new BuildPresenter(
            vm,
            new LongestRoadPresenter(longestRoadViewModel),
            () -> {},
            null,
            null,
            new GameOverPresenter(gameOver, viewManager));

    p.prepareSuccessView(
        new BuildOutputData(
            "CITY",
            1,
            "Ann",
            10,
            Map.of("ORE", 0),
            null,
            0,
            new GameResult("Ann", List.of(new PlayerScore("Ann", 10), new PlayerScore("Bob", 2))),
            snapshot));

    assertEquals(Screen.GAME_OVER, viewManager.getActiveScreen());
    assertEquals("Ann", gameOver.getWinnerName());
    assertEquals(2, gameOver.getScores().size());
    assertTrue(vm.getState().getMessage().contains("Ann wins the game!"));
  }

  @Test
  void nonWinningBuildStaysOnTheGameScreen() {
    GameOverViewModel gameOver = new GameOverViewModel();
    ViewManagerModel viewManager = new ViewManagerModel();
    viewManager.setActiveScreen(Screen.GAME);
    BuildPresenter p =
        new BuildPresenter(
            vm,
            new LongestRoadPresenter(longestRoadViewModel),
            () -> {},
            null,
            null,
            new GameOverPresenter(gameOver, viewManager));

    p.prepareSuccessView(
        new BuildOutputData("ROAD", 1, "Ann", 2, Map.of("BRICK", 0), null, 0, null, snapshot));

    assertEquals(Screen.GAME, viewManager.getActiveScreen());
    assertEquals("", gameOver.getWinnerName());
  }

  @Test
  void buildBecomesThePreviousAction() {
    GameViewModel game = new GameViewModel();
    BuildPresenter p =
        new BuildPresenter(vm, new LongestRoadPresenter(longestRoadViewModel), () -> {}, game);

    p.prepareSuccessView(
        new BuildOutputData("CITY", 1, "Ann", 10, Map.of("ORE", 0), "Ann", 5, null, snapshot));

    assertEquals(List.of(ActionPart.words("Ann built a city.")), game.getPreviousAction());
  }

  @Test
  void refusedBuildLeavesThePreviousActionAlone() {
    GameViewModel game = new GameViewModel();
    game.setPreviousAction(List.of(ActionPart.words("Ann rolled a 6.")));
    BuildPresenter p =
        new BuildPresenter(vm, new LongestRoadPresenter(longestRoadViewModel), () -> {}, game);

    p.prepareFailView("You do not have enough resources.");

    assertEquals(List.of(ActionPart.words("Ann rolled a 6.")), game.getPreviousAction());
  }
}
