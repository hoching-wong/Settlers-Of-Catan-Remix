package use_case.restartgame;

import entity.Game;
import entity.GamePhase;
import entity.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Converts a finished domain game into its final score data. */
public final class GameResultMapper {
  private GameResultMapper() {}

  /** Reads the result from a finished game. Throws if the game is not over. */
  public static GameResult from(Game game) {
    Objects.requireNonNull(game, "game");
    if (game.getPhase() != GamePhase.GAME_OVER || game.getWinner() == null) {
      throw new IllegalStateException("The game is not over");
    }
    List<PlayerScore> scores = new ArrayList<>();
    for (Player p : game.getPlayers()) {
      scores.add(new PlayerScore(p.getName(), p.getVictoryPoints()));
    }
    return new GameResult(game.getWinner().getName(), scores);
  }
}
