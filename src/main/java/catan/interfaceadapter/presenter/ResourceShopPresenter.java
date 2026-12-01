package catan.interfaceadapter.presenter;

import catan.interfaceadapter.viewmodel.ResourceShopViewModel;
import catan.usecase.resourceshop.ResourceShopOutputBoundary;
import catan.usecase.resourceshop.ResourceShopOutputData;
import java.util.Objects;

/** Presents the result of a resource exchange and refreshes the game status. */
public class ResourceShopPresenter implements ResourceShopOutputBoundary {

  private final ResourceShopViewModel viewModel;
  private final Runnable refreshGameStatus;

  /**
   * Creates the resource shop presenter.
   *
   * @param viewModel the resource shop view model to update
   * @param refreshGameStatus the callback that refreshes the game status
   */
  public ResourceShopPresenter(ResourceShopViewModel viewModel, Runnable refreshGameStatus) {
    this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    this.refreshGameStatus = Objects.requireNonNull(refreshGameStatus, "refreshGameStatus");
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
