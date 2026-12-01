package catan.interfaceadapter.controller;

import catan.usecase.resourceshop.ResourceShopInputBoundary;
import catan.usecase.resourceshop.ResourceShopInputData;
import java.util.Objects;

/** Controller for the resource shop use case. */
public class ResourceShopController {

  private final ResourceShopInputBoundary interactor;

  /**
   * Creates a controller for exchanging resources.
   *
   * @param interactor the input boundary for the resource shop use case
   * @throws NullPointerException if interactor is null
   */
  public ResourceShopController(ResourceShopInputBoundary interactor) {
    this.interactor = Objects.requireNonNull(interactor);
  }

  /**
   * Requests a resource exchange for the current player.
   *
   * @param offeredResource the name of the resource the player wants to exchange
   * @param requestedResource the name of the resource the player wants to receive
   */
  public void execute(String offeredResource, String requestedResource) {
    interactor.execute(new ResourceShopInputData(offeredResource, requestedResource));
  }
}
