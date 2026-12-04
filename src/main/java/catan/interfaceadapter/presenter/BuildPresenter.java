package catan.interfaceadapter.presenter;

import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.BuildMenuViewModel;
import catan.interfaceadapter.viewmodel.GameOverViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.usecase.build.BuildOutputBoundary;
import catan.usecase.build.BuildOutputData;
import catan.usecase.longestroad.LongestRoadOutputBoundary;
import catan.usecase.longestroad.LongestRoadOutputData;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Redraws the board after a build, or shows why the build was rejected. When the build wins the
 * game, it also hands the result to the {@link GameOverPresenter} to show the victory screen.
 */
public class BuildPresenter implements BuildOutputBoundary {
  private final BoardViewModel viewModel;
  private final LongestRoadOutputBoundary longestRoadPresenter;
  private final GameOverPresenter gameOverPresenter;
  private final Runnable refreshGameStatus;
  private final GameViewModel game;
  private final BuildMenuViewModel buildMenu;

  /** Creates a presenter that only updates the board. */
  public BuildPresenter(BoardViewModel viewModel) {
    this(viewModel, outputData -> {}, () -> {});
  }

  /** Creates a presenter that also refreshes the game status after each build. */
  public BuildPresenter(BoardViewModel viewModel,
              Runnable refreshGameStatus) {
    this(viewModel, outputData -> {}, refreshGameStatus);
  }

  /** Creates a presenter that also passes Longest Road results to this presenter. */
  public BuildPresenter(BoardViewModel viewModel,
              LongestRoadOutputBoundary longestRoadPresenter) {
    this(viewModel, longestRoadPresenter, () -> {});
  }

  /** Creates a presenter that passes on Longest Road results and refreshes the game status. */
  public BuildPresenter(BoardViewModel viewModel,
              LongestRoadOutputBoundary longestRoadPresenter,
              Runnable refreshGameStatus) {
    this(viewModel, longestRoadPresenter, refreshGameStatus, null, null);
  }

  /**
   * Creates a presenter that also shows each build at the top of the game screen as the previous
   * action.
   *
   * @param viewModel the board
   * @param longestRoadPresenter receives the Longest Road results
   * @param refreshGameStatus refreshes the game status after each build
   * @param game the game screen, or null for none
   */
  public BuildPresenter(BoardViewModel viewModel,
              LongestRoadOutputBoundary longestRoadPresenter,
              Runnable refreshGameStatus,
              GameViewModel game) {
    this(viewModel, longestRoadPresenter, refreshGameStatus, game, null);
  }

  /**
   * Creates a presenter that also tells the Build menu when the structure has been placed, so the
   * menu goes back to normal.
   *
   * @param viewModel the board
   * @param longestRoadPresenter receives the Longest Road results
   * @param refreshGameStatus refreshes the game status after each build
   * @param buildMenu the Build menu, or null for none
   */
  public BuildPresenter(BoardViewModel viewModel,
              LongestRoadOutputBoundary longestRoadPresenter,
              Runnable refreshGameStatus,
              BuildMenuViewModel buildMenu) {
    this(viewModel, longestRoadPresenter, refreshGameStatus, null, buildMenu);
  }

  /**
   * Creates a presenter that shows each build as the previous action at the top of the game screen
   * and also tells the Build menu when the structure has been placed, so the menu goes back to
   * normal.
   *
   * @param viewModel the board
   * @param longestRoadPresenter receives the Longest Road results
   * @param refreshGameStatus refreshes the game status after each build
   * @param game the game screen, or null for none
   * @param buildMenu the Build menu, or null for none
   */
  public BuildPresenter(BoardViewModel viewModel,
              LongestRoadOutputBoundary longestRoadPresenter,
              Runnable refreshGameStatus,
              GameViewModel game,
              BuildMenuViewModel buildMenu) {
    this(
        viewModel,
        longestRoadPresenter,
        refreshGameStatus,
        game,
        buildMenu,
        new GameOverPresenter(new GameOverViewModel(), new ViewManagerModel()));
  }

  /** Creates the presenter used by the app: it also shows the victory screen when a build wins. */
  public BuildPresenter(BoardViewModel viewModel,
              LongestRoadOutputBoundary longestRoadPresenter,
              Runnable refreshGameStatus,
              GameViewModel game,
              BuildMenuViewModel buildMenu,
              GameOverPresenter gameOverPresenter) {
    this.game = game;
    this.buildMenu = buildMenu;
    this.viewModel = viewModel;
    this.gameOverPresenter =
        Objects.requireNonNull(gameOverPresenter, "gameOverPresenter");
    this.longestRoadPresenter =
        Objects.requireNonNull(longestRoadPresenter, "longestRoadPresenter");
    this.refreshGameStatus =
        Objects.requireNonNull(refreshGameStatus, "refreshGameStatus");
  }

  @Override
  public void prepareSuccessView(BuildOutputData outputData) {
    BoardState state = viewModel.getState();
    BoardStateMapper.applySnapshot(state, outputData.board());
    state.clearSelection();
    StringBuilder message = new StringBuilder()
        .append(outputData.playerName()).append(" built a ")
        .append(outputData.structure().toLowerCase(Locale.ROOT))
        .append(" and has ").append(outputData.victoryPoints()).append(" points.");
    if (outputData.playerName().equals(outputData.longestRoadHolder())) {
      message.append(" They hold the Longest Road.");
    }
    if (outputData.gameOver()) {
      message.append(" ").append(outputData.winnerName()).append(" wins the game!");
    }
    state.setMessage(message.toString(), false);

    longestRoadPresenter.present(new LongestRoadOutputData(
        outputData.longestRoadHolder(),
        outputData.longestRoadLength()));

    viewModel.firePropertyChanged();
    if (game != null) {
      game.setPreviousAction(
          List.of(
              ActionPart.words(
                  outputData.playerName()
                      + " built a "
                      + outputData.structure().toLowerCase(Locale.ROOT)
                      + ".")));
    }
    if (buildMenu != null) {
      buildMenu.stopBuilding();
    }
    refreshGameStatus.run();

    if (outputData.gameOver()) {
      gameOverPresenter.presentGameOver(outputData.result());
    }
  }

  /** The selection and highlights stay, so the player can simply click somewhere else. */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.getState().setMessage(errorMessage, true);
    viewModel.firePropertyChanged();
  }
}
