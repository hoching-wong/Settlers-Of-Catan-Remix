package catan.interfaceadapter.presenter;

import catan.entity.ResourceType;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.usecase.viewgamestatus.ViewGameStatusOutputBoundary;
import catan.usecase.viewgamestatus.ViewGameStatusOutputData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Converts game status output data into displayable information. */
public class ViewGameStatusPresenter implements ViewGameStatusOutputBoundary {
  private final GameStatusViewModel viewModel;

  /**
   * Creates a presenter for the game status view.
   *
   * @param viewModel the view model to update
   * @throws NullPointerException if viewModel is null
   */
  public ViewGameStatusPresenter(GameStatusViewModel viewModel) {
    this.viewModel = Objects.requireNonNull(viewModel);
  }

  /**
   * Converts the game status snapshot into display data and updates the view model.
   *
   * @param outputData the current game status snapshot
   */
  @Override
  public void prepareSuccessView(ViewGameStatusOutputData outputData) {
    final List<GameStatusViewModel.PlayerStatus> players = new ArrayList<>();

    for (ViewGameStatusOutputData.PlayerStatus player : outputData.players()) {
      Map<String, Integer> resources = new HashMap<>();

      for (Map.Entry<ResourceType, Integer> entry : player.resources().entrySet()) {
        resources.put(entry.getKey().name(), entry.getValue());
      }

      players.add(
          new GameStatusViewModel.PlayerStatus(
              player.playerName(), player.victoryPoints(), resources));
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
