package catan.interfaceadapter.presenter;

import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.usecase.startgame.StartGameOutputBoundary;
import catan.usecase.startgame.StartGameOutputData;
import java.util.Objects;

/** Shows the weather and the first turn, then switches to the game screen. */
public class StartGamePresenter implements StartGameOutputBoundary {
  private final StartMenuViewModel startMenu;
  private final GameViewModel game;
  private final ViewManagerModel viewManager;
  private final BoardViewModel board;
  private final LongestRoadViewModel longestRoadViewModel;
  private final Runnable refreshGameStatus;

  /** For a screen without a board view. */
  public StartGamePresenter(
      StartMenuViewModel startMenu, GameViewModel game, ViewManagerModel viewManager) {
    this(startMenu, game, viewManager, new BoardViewModel());
  }

  /**
   * Creates the presenter and also resets the board view model at game start.
   *
   * @param board told that the first click on the board places Player 1's first settlement
   */
  public StartGamePresenter(
      StartMenuViewModel startMenu,
      GameViewModel game,
      ViewManagerModel viewManager,
      BoardViewModel board) {
    this(startMenu, game, viewManager, board, new LongestRoadViewModel(), () -> {});
  }

  /** Creates the presenter and also resets the Longest Road display at game start. */
  public StartGamePresenter(
      StartMenuViewModel startMenu,
      GameViewModel game,
      ViewManagerModel viewManager,
      LongestRoadViewModel longestRoadViewModel) {
    this(startMenu, game, viewManager, new BoardViewModel(), longestRoadViewModel, () -> {});
  }

  /** Creates the presenter with a board view and a Longest Road display. */
  public StartGamePresenter(
      StartMenuViewModel startMenu,
      GameViewModel game,
      ViewManagerModel viewManager,
      BoardViewModel board,
      LongestRoadViewModel longestRoadViewModel) {
    this(startMenu, game, viewManager, board, longestRoadViewModel, () -> {});
  }

  /** Creates the presenter and also refreshes the game status panel at game start. */
  public StartGamePresenter(
      StartMenuViewModel startMenu,
      GameViewModel game,
      ViewManagerModel viewManager,
      BoardViewModel board,
      Runnable refreshGameStatus) {
    this(startMenu, game, viewManager, board, new LongestRoadViewModel(), refreshGameStatus);
  }

  /** Creates the presenter with every view model it updates. */
  public StartGamePresenter(
      StartMenuViewModel startMenu,
      GameViewModel game,
      ViewManagerModel viewManager,
      BoardViewModel board,
      LongestRoadViewModel longestRoadViewModel,
      Runnable refreshGameStatus) {
    this.startMenu = Objects.requireNonNull(startMenu, "startMenu");
    this.game = Objects.requireNonNull(game, "game");
    this.viewManager = Objects.requireNonNull(viewManager, "viewManager");
    this.board = Objects.requireNonNull(board, "board");
    this.longestRoadViewModel =
        Objects.requireNonNull(longestRoadViewModel, "longestRoadViewModel");
    this.refreshGameStatus = Objects.requireNonNull(refreshGameStatus, "refreshGameStatus");
  }

  @Override
  public void presentGameStarted(StartGameOutputData out) {
    String weatherText = weatherText(out);
    String bonusText = bonusText(out);
    startMenu.setGameStarted(out.playerNames(), out.cityName(), weatherText, bonusText);
    game.startGame(out.playerNames(), out.playerNames().get(0), Text.PLACE_SETTLEMENT);
    game.setWeather(weatherText, bonusText);
    board.getState().clearSelection();
    board.getState().setSetupTarget(BoardState.VERTEX);
    board.firePropertyChanged();

    longestRoadViewModel.updateState(null, 0);
    refreshGameStatus.run();

    viewManager.setActiveScreen(ViewManagerModel.Screen.GAME);
  }

  @Override
  public void presentError(String message) {
    startMenu.setError(message);
  }

  private static String weatherText(StartGameOutputData out) {
    if (!out.weatherAvailable()) {
      return "Weather unavailable: normal resource production";
    }
    if (out.condition() == null) {
      return "Weather in " + out.cityName() + ": no category, normal resource production";
    }
    return "Weather in " + out.cityName() + ": " + Text.title(out.condition());
  }

  private static String bonusText(StartGameOutputData out) {
    if (!out.hasBonus()) {
      return "Bonus: none";
    }
    return "Bonus: " + Text.title(out.bonusResource()) + " x" + out.multiplier();
  }
}
