package catan.usecase.resourceshop;

/**
 * Contains the resources selected by the player for an exchange.
 *
 * @param offeredResource the name of the resource the player wants to exchange
 * @param requestedResource the name of the resource the player wants to receive
 */
public record ResourceShopInputData(String offeredResource, String requestedResource) {}
