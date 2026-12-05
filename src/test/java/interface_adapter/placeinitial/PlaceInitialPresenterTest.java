package interface_adapter.placeinitial;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Board;
import entity.BoardFactory;
import entity.Player;
import entity.Road;
import entity.Settlement;
import interface_adapter.boardstate.BoardState;
import interface_adapter.boardstate.BoardViewModel;
import interface_adapter.shared.ActionPart;
import interface_adapter.shared.GameViewModel;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import use_case.boardstate.BoardSnapshot;
import use_case.boardstate.BoardSnapshotMapper;
import use_case.placeinitial.PlaceInitialOutputData;

class PlaceInitialPresenterTest {
  private static final BoardSnapshot BOARD =
      BoardSnapshotMapper.of(BoardFactory.createStandardBoard(new Random(1)), List.of());

  private final GameViewModel game = new GameViewModel();
  private final BoardViewModel board = new BoardViewModel();
  private final PlaceInitialPresenter presenter = new PlaceInitialPresenter(game, board);

  @Test
  void afterSettlementTheSamePlayerPlacesRoad() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "SETTLEMENT", "Ann", 5, Map.of(), false, "Ann", "ROAD", BOARD, List.of()));
    assertEquals("Ann", game.getCurrentPlayerName());
    assertEquals("Place your road", game.getInstruction());
    assertEquals("", game.getMessage());
  }

  @Test
  void afterRoadTheNextPlayerPlacesSettlement() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "ROAD", "Ann", 8, Map.of(), false, "Bob", "SETTLEMENT", BOARD, List.of()));
    assertEquals("Bob", game.getCurrentPlayerName());
    assertEquals("Place your settlement", game.getInstruction());
  }

  @Test
  void startingResourcesAreNotAnnounced() {
    Map<String, Integer> gained = new LinkedHashMap<>();
    gained.put("LUMBER", 1);
    gained.put("GRAIN", 2);
    game.setMessage("old note");
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "SETTLEMENT", "Bob", 20, gained, false, "Bob", "ROAD", BOARD, List.of()));
    // The player panel already shows them, so the line under the buttons is cleared.
    assertEquals("", game.getMessage());
  }

  @Test
  void thePlacementBecomesThePreviousAction() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "SETTLEMENT", "Ann", 5, Map.of(), false, "Ann", "ROAD", BOARD, List.of()));
    assertEquals(List.of(ActionPart.words("Ann placed a settlement.")), game.getPreviousAction());

    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "ROAD", "Ann", 8, Map.of(), false, "Bob", "SETTLEMENT", BOARD, List.of()));
    assertEquals(List.of(ActionPart.words("Ann placed a road.")), game.getPreviousAction());
  }

  @Test
  void theSecondSettlementsStartingResourcesGoOnTheLineUnderThePlacement() {
    Map<String, Integer> gained = new LinkedHashMap<>();
    gained.put("LUMBER", 1);
    gained.put("GRAIN", 2);
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "SETTLEMENT", "Bob", 20, gained, false, "Bob", "ROAD", BOARD, List.of()));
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
            "ROAD", "Ann", 30, Map.of(), true, "Ann", null, BOARD, List.of()));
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
            "SETTLEMENT", "Ann", 5, Map.of(), false, "Ann", "ROAD", BOARD, List.of()));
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
            "ROAD",
            "Ann",
            roadId,
            Map.of(),
            false,
            "Bob",
            "SETTLEMENT",
            BoardSnapshotMapper.of(b, List.of(ann)),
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
            "SETTLEMENT", "Ann", 5, Map.of(), false, "Ann", "ROAD", BOARD, List.of()));
    assertEquals(BoardState.EDGE, board.getState().getSetupTarget());
  }

  @Test
  void afterRoadTheNextClickPlacesSettlement() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "ROAD", "Ann", 8, Map.of(), false, "Bob", "SETTLEMENT", BOARD, List.of()));
    assertEquals(BoardState.VERTEX, board.getState().getSetupTarget());
  }

  @Test
  void thePlacesForTheNextPieceAreHighlighted() {
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "SETTLEMENT", "Ann", 5, Map.of(), false, "Ann", "ROAD", BOARD, List.of(3, 7)));
    assertEquals(Set.of(3, 7), board.getState().getHighlightedEdgeIds());
    assertEquals(Set.of(), board.getState().getHighlightedVertexIds());

    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "ROAD", "Ann", 3, Map.of(), false, "Bob", "SETTLEMENT", BOARD, List.of(20)));
    assertEquals(Set.of(), board.getState().getHighlightedEdgeIds());
    assertEquals(Set.of(20), board.getState().getHighlightedVertexIds());
  }

  @Test
  void whenSetupEndsClicksNoLongerPlace() {
    board.getState().expectSetupPiece(BoardState.EDGE, Set.of(30));
    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "ROAD", "Ann", 30, Map.of(), true, "Ann", null, BOARD, List.of()));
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
            "SETTLEMENT", "Ann", 5, Map.of(), false, "Ann", "ROAD", BOARD, List.of()));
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
            "ROAD", "Ann", 8, Map.of(), false, "Bob", "SETTLEMENT", BOARD, List.of()));
    assertTrue(game.isPlacingStartingPieces());

    presenter.presentPlacement(
        new PlaceInitialOutputData(
            "ROAD", "Ann", 30, Map.of(), true, "Ann", null, BOARD, List.of()));
    assertFalse(game.isPlacingStartingPieces());
  }
}
