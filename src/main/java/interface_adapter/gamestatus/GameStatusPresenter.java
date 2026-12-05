package interface_adapter.gamestatus;

import interface_adapter.shared.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import use_case.gamestatus.GameStatusOutputBoundary;
import use_case.gamestatus.GameStatusOutputData;

/** Converts game status output data into displayable information. */
public class GameStatusPresenter implements GameStatusOutputBoundary {
  private final GameStatusViewModel viewModel;

  /**
   * Creates a presenter for the game status view.
   *
   * @param viewModel the view model to update
   * @throws NullPointerException if viewModel is null
   */
  public GameStatusPresenter(GameStatusViewModel viewModel) {
    this.viewModel = Objects.requireNonNull(viewModel);
  }

  /**
   * Converts the game status snapshot into display data and updates the view model.
   *
   * @param outputData the current game status snapshot
   */
  @Override
  public void prepareSuccessView(GameStatusOutputData outputData) {
    final List<GameStatusViewModel.PlayerStatus> players = new ArrayList<>();

    for (GameStatusOutputData.PlayerStatus player : outputData.players()) {
      players.add(
          new GameStatusViewModel.PlayerStatus(
              player.playerName(), player.victoryPoints(), player.resources()));
    }

    final String weatherText;
    if (outputData.weatherCondition() == null) {
      weatherText = "Weather: None";
    } else {
      weatherText = "Weather: " + Text.title(outputData.weatherCondition());
    }

    final String bonusText;
    if (outputData.bonusResource() == null) {
      bonusText = "Bonus: None";
    } else {
      bonusText =
          "Bonus: " + Text.title(outputData.bonusResource()) + " x" + outputData.multiplier();
    }

    viewModel.setStatus(players, outputData.currentPlayerName(), weatherText, bonusText);
  }

  /**
   * Reports a failure to retrieve the game status without replacing the previous status.
   *
   * @param errorMessage the error message to display
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setError(errorMessage);
  }
}
