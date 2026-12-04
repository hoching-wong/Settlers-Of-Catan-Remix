package catan.interfaceadapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.Board;
import catan.entity.BoardFactory;
import catan.entity.Player;
import catan.entity.ResourceType;
import catan.entity.Road;
import catan.entity.Settlement;
import catan.entity.SetupStep;
import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.usecase.boardstate.BoardSnapshot;
import catan.usecase.placeinitial.PlaceInitialOutputData;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PlaceInitialPresenterTest {
  private static final BoardSnapshot BOARD =
      BoardSnapshot.of(BoardFactory.createStandardBoard(new Random(1)), List.of());

  private final GameViewModel game = new GameViewModel();
  private final BoardViewModel board = new BoardViewModel();
  private final PlaceInitialPresenter presenter = new PlaceInitialPresenter(game, board);

  @Test
  void afterSettlementTheSamePlayerPlacesRoad() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.SETTLEMENT,
            "Ann",
            5,
            Map.of(),
            false,
            "Ann",
            SetupStep.ROAD,
            BOARD,
            List.of()));
    assertEquals("Ann", game.getCurrentPlayerName());
    assertEquals("Place your road", game.getInstruction());
    assertEquals("", game.getMessage());
  }

  @Test
  void afterRoadTheNextPlayerPlacesSettlement() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD,
            "Ann",
            8,
            Map.of(),
            false,
            "Bob",
            SetupStep.SETTLEMENT,
            BOARD,
            List.of()));
    assertEquals("Bob", game.getCurrentPlayerName());
    assertEquals("Place your settlement", game.getInstruction());
  }

  @Test
  void startingResourcesAreNotAnnounced() {
    Map<ResourceType, Integer> gained = new EnumMap<>(ResourceType.class);
    gained.put(ResourceType.GRAIN, 2);
    gained.put(ResourceType.LUMBER, 1);
    game.setMessage("old note");
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.SETTLEMENT,
            "Bob",
            20,
            gained,
            false,
            "Bob",
            SetupStep.ROAD,
            BOARD,
            List.of()));
    // The player panel already shows them, so the line under the buttons is cleared.
    assertEquals("", game.getMessage());
  }

  @Test
  void thePlacementBecomesThePreviousAction() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.SETTLEMENT,
            "Ann",
            5,
            Map.of(),
            false,
            "Ann",
            SetupStep.ROAD,
            BOARD,
            List.of()));
    assertEquals(List.of(ActionPart.words("Ann placed a settlement.")), game.getPreviousAction());

    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD,
            "Ann",
            8,
            Map.of(),
            false,
            "Bob",
            SetupStep.SETTLEMENT,
            BOARD,
            List.of()));
    assertEquals(List.of(ActionPart.words("Ann placed a road.")), game.getPreviousAction());
  }

  @Test
  void theSecondSettlementsStartingResourcesGoOnTheLineUnderThePlacement() {
    Map<ResourceType, Integer> gained = new EnumMap<>(ResourceType.class);
    gained.put(ResourceType.GRAIN, 2);
    gained.put(ResourceType.LUMBER, 1);
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.SETTLEMENT,
            "Bob",
            20,
            gained,
            false,
            "Bob",
            SetupStep.ROAD,
            BOARD,
            List.of()));
    assertEquals(
        List.of(
            ActionPart.words("Bob placed a settlement."),
            ActionPart.lineBreak(),
            ActionPart.words("Bob got "),
            ActionPart.resource("1 Lumber", "LUMBER"),
            ActionPart.words(" "),
            ActionPart.resource("2 Grain", "GRAIN"),
            ActionPart.words(".")),
        game.getPreviousAction());
  }

  @Test
  void whenSetupEndsPlayerOneRolls() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD, "Ann", 30, Map.of(), true, "Ann", null, BOARD, List.of()));
    assertEquals("Ann", game.getCurrentPlayerName());
    assertEquals("Roll Dice", game.getInstruction());
    assertEquals("Setup complete.", game.getMessage());
  }

  @Test
  void anErrorKeepsTheTurnAndShowsTheReason() {
    game.setTurn("Ann", "Place your settlement");
    presenter.presentError("That spot is already taken.");
    assertEquals("That spot is already taken.", game.getErrorMessage());
    assertEquals("Ann", game.getCurrentPlayerName());
    assertEquals("Place your settlement", game.getInstruction());
  }

  @Test
  void successfulPlacementClearsTheError() {
    presenter.presentError("That spot is already taken.");
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.SETTLEMENT,
            "Ann",
            5,
            Map.of(),
            false,
            "Ann",
            SetupStep.ROAD,
            BOARD,
            List.of()));
    assertEquals("", game.getErrorMessage());
  }

  // ---- the board ----

  @Test
  void thePlacementIsDrawnOnTheBoard() {
    Board b = BoardFactory.createStandardBoard(new Random(2));
    Player ann = new Player("Ann");
    b.placeBuilding(b.getVertex(5), new Settlement(ann, b.getVertex(5)));
    b.placeRoad(
        b.getVertex(5).getAdjacentEdges().get(0),
        new Road(ann, b.getVertex(5).getAdjacentEdges().get(0)));
    int roadId = b.getVertex(5).getAdjacentEdges().get(0).getId();
    int[] fired = {0};
    board.addPropertyChangeListener(e -> fired[0]++);

    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD,
            "Ann",
            roadId,
            Map.of(),
            false,
            "Bob",
            SetupStep.SETTLEMENT,
            BoardSnapshot.of(b, List.of(ann)),
            List.of()));

    BoardState state = board.getState();
    assertEquals(19, state.getTiles().size());
    assertEquals("SETTLEMENT", state.getVertices().get(5).building());
    assertEquals(0, state.getVertices().get(5).ownerIndex());
    assertEquals(0, state.getEdges().get(roadId).ownerIndex());
    assertEquals(1, fired[0]);
  }

  @Test
  void afterSettlementTheNextClickPlacesRoad() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.SETTLEMENT,
            "Ann",
            5,
            Map.of(),
            false,
            "Ann",
            SetupStep.ROAD,
            BOARD,
            List.of()));
    assertEquals(BoardState.EDGE, board.getState().getSetupTarget());
  }

  @Test
  void afterRoadTheNextClickPlacesSettlement() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD,
            "Ann",
            8,
            Map.of(),
            false,
            "Bob",
            SetupStep.SETTLEMENT,
            BOARD,
            List.of()));
    assertEquals(BoardState.VERTEX, board.getState().getSetupTarget());
  }

  @Test
  void thePlacesForTheNextPieceAreHighlighted() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.SETTLEMENT,
            "Ann",
            5,
            Map.of(),
            false,
            "Ann",
            SetupStep.ROAD,
            BOARD,
            List.of(3, 7)));
    assertEquals(Set.of(3, 7), board.getState().getHighlightedEdgeIds());
    assertEquals(Set.of(), board.getState().getHighlightedVertexIds());

    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD,
            "Ann",
            3,
            Map.of(),
            false,
            "Bob",
            SetupStep.SETTLEMENT,
            BOARD,
            List.of(20)));
    assertEquals(Set.of(), board.getState().getHighlightedEdgeIds());
    assertEquals(Set.of(20), board.getState().getHighlightedVertexIds());
  }

  @Test
  void whenSetupEndsClicksNoLongerPlace() {
    board.getState().expectSetupPiece(BoardState.EDGE, Set.of(30));
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD, "Ann", 30, Map.of(), true, "Ann", null, BOARD, List.of()));
    assertNull(board.getState().getSetupTarget());
    assertEquals(Set.of(), board.getState().getHighlightedEdgeIds());
  }

  @Test
  void anErrorLeavesTheBoardAsItWas() {
    board.getState().expectSetupPiece(BoardState.VERTEX, Set.of());
    presenter.presentError("That spot is already taken.");
    assertEquals(BoardState.VERTEX, board.getState().getSetupTarget());
    assertTrue(board.getState().getTiles().isEmpty());
  }

  @Test
  void worksWithoutBoardView() {
    PlaceInitialPresenter noBoard = new PlaceInitialPresenter(game);
    noBoard.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.SETTLEMENT,
            "Ann",
            5,
            Map.of(),
            false,
            "Ann",
            SetupStep.ROAD,
            BOARD,
            List.of()));
    assertEquals("Ann", game.getCurrentPlayerName());
  }

  @Test
  void rejectsNullViewModel() {
    assertThrows(NullPointerException.class, () -> new PlaceInitialPresenter(null));
    assertThrows(NullPointerException.class, () -> new PlaceInitialPresenter(null, board));
    assertThrows(NullPointerException.class, () -> new PlaceInitialPresenter(game, null));
  }

  @Test
  void theStartingPlacementsGoOnUntilTheLastRoad() {
    game.startGame("Ann", "Place a settlement");

    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD,
            "Ann",
            8,
            Map.of(),
            false,
            "Bob",
            SetupStep.SETTLEMENT,
            BOARD,
            List.of()));
    assertTrue(game.isPlacingStartingPieces());

    presenter.presentPlacement(
        new PlaceInitialOutputData(
            SetupStep.ROAD, "Ann", 30, Map.of(), true, "Ann", null, BOARD, List.of()));
    assertFalse(game.isPlacingStartingPieces());
  }
}
