package catan.usecase.build;

import catan.usecase.boardstate.BoardSnapshot;
import catan.usecase.restartgame.GameResult;
import java.util.Map;

/**
 * The result of a successful build.
 *
 * @param structure          "ROAD", "SETTLEMENT" or "CITY"
 * @param locationId         the location of the structure
 * @param playerName         who built it
 * @param victoryPoints      the builder's points after the build
 * @param resources          the builder's resources after paying, by resource name
 * @param longestRoadHolder  who holds Longest Road now, or null
 * @param longestRoadLength  the holder's longest road length, or 0
 * @param result             the winner and final scores if this build ended the game, otherwise
 *                           null
 * @param board              the board after the build, for redrawing
 */
public record BuildOutputData(String structure, int locationId, String playerName,
    int victoryPoints, Map<String, Integer> resources, String longestRoadHolder,
    int longestRoadLength, GameResult result, BoardSnapshot board) {
  /** Copies the resources so the output data cannot be changed later. */
  public BuildOutputData {
    resources = Map.copyOf(resources);
  }

  /** Returns whether this build ended the game. */
  public boolean gameOver() {
    return result != null;
  }

  /** Returns the winner if the game is over, otherwise null. */
  public String winnerName() {
    return result == null ? null : result.winnerName();
  }
}
