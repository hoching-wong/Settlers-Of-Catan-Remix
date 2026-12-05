package use_case.placeinitial;

import entity.Board;
import entity.Edge;
import entity.Game;
import entity.GamePhase;
import entity.Player;
import entity.SetupStep;
import entity.Vertex;
import java.util.List;

/** Finds where the next starting piece can go, so the board can highlight those places. */
public final class InitialPlacements {
  private InitialPlacements() {}

  /**
   * Lists every place the current player may put their next starting piece.
   *
   * @param game the game being set up
   * @return vertex ids while a settlement is expected, edge ids while a road is expected, or an
   *     empty list outside the setup phase
   */
  public static List<Integer> validLocations(Game game) {
    if (game.getPhase() != GamePhase.SETUP) {
      return List.of();
    }
    Board board = game.getBoard();
    Player player = game.getCurrentPlayer();
    if (game.getSetupStep() == SetupStep.SETTLEMENT) {
      return board.getVertices().stream()
          .filter(vertex -> board.isValidSettlementLocation(vertex, player, true))
          .map(Vertex::getId)
          .toList();
    }
    return board.getEdges().stream()
        .filter(edge -> board.isValidRoadLocation(edge, player, game.getLastPlacedSettlement()))
        .map(Edge::getId)
        .toList();
  }
}
