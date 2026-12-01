package catan.usecase.resourceshop;

/** Input boundary for the resource shop use case. */
public interface ResourceShopInputBoundary {

  /**
   * Executes a resource exchange for the current player.
   *
   * @param inputData the resources selected for the exchange
   */
  void execute(ResourceShopInputData inputData);
}
