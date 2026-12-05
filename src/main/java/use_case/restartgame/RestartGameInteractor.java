package use_case.restartgame;

import entity.Game;
import entity.GamePhase;
import java.util.Objects;
import use_case.port.GameRepository;

/** Clears a finished game so a new one can be started from the menu. */
public class RestartGameInteractor implements RestartGameInputBoundary {
  private final GameRepository gameRepository;
  private final RestartGameOutputBoundary outputBoundary;

  /** Creates the interactor with the game store and the presenter. */
  public RestartGameInteractor(
      GameRepository gameRepository, RestartGameOutputBoundary outputBoundary) {
    this.gameRepository = Objects.requireNonNull(gameRepository, "gameRepository");
    this.outputBoundary = Objects.requireNonNull(outputBoundary, "outputBoundary");
  }

  @Override
  public void restartGame(RestartGameInputData inputData) {
    Objects.requireNonNull(inputData, "inputData");

    Game game = gameRepository.get();
    if (game == null) {
      outputBoundary.presentError("No game is in progress.");
      return;
    }
    if (game.getPhase() != GamePhase.GAME_OVER) {
      outputBoundary.presentError("The game is not over yet.");
      return;
    }

    gameRepository.clear();
    outputBoundary.presentReturnedToMenu(new RestartGameOutputData());
  }
}
