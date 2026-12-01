package catan.usecase.resourceshop;

/** Output boundary for the resource shop use case. */
public interface ResourceShopOutputBoundary {

  /**
   * Presents the result of a successful resource exchange.
   *
   * @param outputData the result of the exchange
   */
  void prepareSuccessView(ResourceShopOutputData outputData);

  /**
   * Presents an error when the resource exchange fails.
   *
   * @param errorMessage the reason for the failed exchange
   */
  void prepareFailView(String errorMessage);
}
