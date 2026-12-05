package interface_adapter.restartgame;

import java.util.Objects;
import use_case.restartgame.RestartGameInputBoundary;
import use_case.restartgame.RestartGameInputData;

/** Passes a return-to-menu click to the restart game use case. */
public class RestartGameController {
  private final RestartGameInputBoundary restartGame;

  /** Creates the controller for the given use case. */
  public RestartGameController(RestartGameInputBoundary restartGame) {
    this.restartGame = Objects.requireNonNull(restartGame, "restartGame");
  }

  /** Called when the Back to Main Menu button on the victory screen is pressed. */
  public void returnToMenu() {
    restartGame.restartGame(new RestartGameInputData());
  }
}
