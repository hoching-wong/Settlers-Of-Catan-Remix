package catan.interfaceadapter.presenter;

import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.ResourceShopViewModel;
import catan.usecase.resourceshop.ResourceShopOutputBoundary;
import catan.usecase.resourceshop.ResourceShopOutputData;
import java.util.List;
import java.util.Objects;

/** Presents the result of a resource exchange and refreshes the game status. */
public class ResourceShopPresenter implements ResourceShopOutputBoundary {

  private final ResourceShopViewModel viewModel;
  private final Runnable refreshGameStatus;
  private final GameViewModel game;

  /**
   * Creates the resource shop presenter.
   *
   * @param viewModel the resource shop view model to update
   * @param refreshGameStatus the callback that refreshes the game status
   */
  public ResourceShopPresenter(ResourceShopViewModel viewModel, Runnable refreshGameStatus) {
    this(viewModel, refreshGameStatus, null);
  }

  /**
   * Creates a presenter that also shows each trade at the top of the game screen as the previous
   * action.
   *
   * @param viewModel the resource shop view model
   * @param refreshGameStatus refreshes the game status after an exchange
   * @param game the game screen, or null for none
   */
  public ResourceShopPresenter(
      ResourceShopViewModel viewModel, Runnable refreshGameStatus, GameViewModel game) {
    this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    this.refreshGameStatus = Objects.requireNonNull(refreshGameStatus, "refreshGameStatus");
    this.game = game;
  }

  /**
   * Presents a successful exchange and refreshes the game status.
   *
   * @param outputData the result of the exchange
   */
  @Override
  public void prepareSuccessView(ResourceShopOutputData outputData) {
    String message =
        "Successfully exchanged "
            + outputData.offeredAmount()
            + " "
            + Text.title(outputData.offeredResource())
            + " for "
            + outputData.requestedAmount()
            + " "
            + Text.title(outputData.requestedResource())
            + ".";

    viewModel.setSuccess(message);
    if (game != null) {
      // The amounts come from the shop's rate, so this follows it if the rate ever changes.
      game.setPreviousAction(
          List.of(
              ActionPart.words(outputData.playerName() + " traded "),
              Text.amount(outputData.offeredAmount(), outputData.offeredResource()),
              ActionPart.words(" for "),
              Text.amount(outputData.requestedAmount(), outputData.requestedResource()),
              ActionPart.words(".")));
    }
    refreshGameStatus.run();
  }

  /**
   * Presents an error when the exchange fails.
   *
   * @param errorMessage the reason for the failed exchange
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setError(errorMessage);
  }
}
