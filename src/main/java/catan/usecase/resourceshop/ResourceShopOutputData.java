package catan.usecase.resourceshop;

/**
 * Contains the result of a successful resource exchange.
 *
 * @param playerName the player who made the exchange
 * @param offeredResource the name of the resource given by the player
 * @param requestedResource the name of the resource received by the player
 * @param offeredAmount the amount of resources given
 * @param requestedAmount the amount of resources received
 */
public record ResourceShopOutputData(
    String playerName,
    String offeredResource,
    String requestedResource,
    int offeredAmount,
    int requestedAmount) {}
