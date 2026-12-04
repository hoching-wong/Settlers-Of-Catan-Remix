package interfaceadapter.presenter;

import interfaceadapter.viewmodel.GameOverViewModel;
import interfaceadapter.viewmodel.ScoreEntry;
import interfaceadapter.viewmodel.ViewManagerModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import usecase.restartgame.GameResult;
import usecase.restartgame.PlayerScore;

/**
 * Shows the victory screen. Any presenter whose use case can end the game, such as build, calls
 * {@link #presentGameOver(GameResult)} with the result.
 */
public class GameOverPresenter {
  private final GameOverViewModel gameOver;
  private final ViewManagerModel viewManager;

  /** Creates the presenter for the victory screen. */
  public GameOverPresenter(GameOverViewModel gameOver, ViewManagerModel viewManager) {
    this.gameOver = Objects.requireNonNull(gameOver, "gameOver");
    this.viewManager = Objects.requireNonNull(viewManager, "viewManager");
  }

  /** Shows the winner and final scores, then switches to the victory screen. */
  public void presentGameOver(GameResult result) {
    Objects.requireNonNull(result, "result");
    List<ScoreEntry> entries = new ArrayList<>();
    for (PlayerScore score : result.scores()) {
      entries.add(
          new ScoreEntry(
              score.playerName(), score.points(), score.playerName().equals(result.winnerName())));
    }
    gameOver.setResult(result.winnerName(), entries);
    viewManager.setActiveScreen(ViewManagerModel.Screen.GAME_OVER);
  }
}
