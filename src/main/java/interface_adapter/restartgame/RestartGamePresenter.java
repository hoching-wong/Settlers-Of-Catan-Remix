package interface_adapter.restartgame;

import interface_adapter.shared.GameViewModel;
import interface_adapter.shared.ViewManagerModel;
import interface_adapter.startgame.StartMenuViewModel;
import java.util.Objects;
import use_case.restartgame.RestartGameOutputBoundary;
import use_case.restartgame.RestartGameOutputData;

/** Clears every screen and goes back to the start menu after a finished game. */
public class RestartGamePresenter implements RestartGameOutputBoundary {
  private final StartMenuViewModel startMenu;
  private final GameViewModel game;
  private final GameOverViewModel gameOver;
  private final ViewManagerModel viewManager;

  /** Creates the presenter for the screens it clears. */
  public RestartGamePresenter(
      StartMenuViewModel startMenu,
      GameViewModel game,
      GameOverViewModel gameOver,
      ViewManagerModel viewManager) {
    this.startMenu = Objects.requireNonNull(startMenu, "startMenu");
    this.game = Objects.requireNonNull(game, "game");
    this.gameOver = Objects.requireNonNull(gameOver, "gameOver");
    this.viewManager = Objects.requireNonNull(viewManager, "viewManager");
  }

  @Override
  public void presentReturnedToMenu(RestartGameOutputData outputData) {
    game.reset();
    gameOver.reset();
    startMenu.reset();
    viewManager.setActiveScreen(ViewManagerModel.Screen.START_MENU);
  }

  @Override
  public void presentError(String message) {
    gameOver.setError(message);
  }
}
