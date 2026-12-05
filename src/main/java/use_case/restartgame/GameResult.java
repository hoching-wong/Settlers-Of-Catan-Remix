package use_case.restartgame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The outcome of a finished game, shown on the victory screen (UC7). Shared by any use case that
 * can end the game, for example build, and by restart.
 *
 * @param winnerName the winning player
 * @param scores every player's final points, in turn order
 */
public record GameResult(String winnerName, List<PlayerScore> scores) {

  /** Copies the scores so the result cannot change. Throws if either part is null. */
  public GameResult {
    Objects.requireNonNull(winnerName, "winnerName");
    scores =
        Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(scores, "scores")));
  }
}
