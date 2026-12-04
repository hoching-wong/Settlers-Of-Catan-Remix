package catan.usecase.resourceshop;

import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.ResourceHand;
import catan.entity.ResourceType;
import catan.usecase.port.GameRepository;
import java.util.Objects;

/** Use case 10. Allows the current player to exchange resources at a fixed 4:1 rate. */
public class ResourceShopInteractor implements ResourceShopInputBoundary {

  /** The number of resources required for an exchange. */
  public static final int OFFERED_AMOUNT = 4;

  /** The number of resources received in an exchange. */
  public static final int REQUESTED_AMOUNT = 1;

  private final GameRepository gameRepository;
  private final ResourceShopOutputBoundary outputBoundary;

  /**
   * Creates the resource shop interactor.
   *
   * @param gameRepository where the current game is stored
   * @param outputBoundary receives the exchange result or an error message
   */
  public ResourceShopInteractor(
      GameRepository gameRepository, ResourceShopOutputBoundary outputBoundary) {
    this.gameRepository = Objects.requireNonNull(gameRepository, "gameRepository");
    this.outputBoundary = Objects.requireNonNull(outputBoundary, "outputBoundary");
  }

  @Override
  public void execute(ResourceShopInputData inputData) {
    Objects.requireNonNull(inputData, "inputData");

    Game game = gameRepository.get();

    if (game == null) {
      outputBoundary.prepareFailView("No game is in progress.");
      return;
    }

    if (game.getPhase() == GamePhase.GAME_OVER) {
      outputBoundary.prepareFailView("The game is over.");
      return;
    }

    if (game.getPhase() == GamePhase.SETUP) {
      outputBoundary.prepareFailView("Finish placing the starting settlements and roads first.");
      return;
    }

    if (!game.hasRolled()) {
      outputBoundary.prepareFailView("Roll the dice before exchanging resources.");
      return;
    }

    if (inputData.offeredResource() == null || inputData.requestedResource() == null) {
      outputBoundary.prepareFailView("Please select both resources.");
      return;
    }

    final ResourceType offeredResource;
    final ResourceType requestedResource;
    try {
      offeredResource = ResourceType.valueOf(inputData.offeredResource());
      requestedResource = ResourceType.valueOf(inputData.requestedResource());
    } catch (IllegalArgumentException exception) {
      outputBoundary.prepareFailView("Please select valid resources.");
      return;
    }

    if (offeredResource == requestedResource) {
      outputBoundary.prepareFailView("Please select two different resources.");
      return;
    }

    ResourceHand resources = game.getCurrentPlayer().getResources();

    if (resources.getResourceCount(offeredResource) < OFFERED_AMOUNT) {
      outputBoundary.prepareFailView("You do not have enough resources for this exchange.");
      return;
    }

    resources.removeResource(offeredResource, OFFERED_AMOUNT);
    resources.addResource(requestedResource, REQUESTED_AMOUNT);

    gameRepository.save(game);

    outputBoundary.prepareSuccessView(
        new ResourceShopOutputData(
            game.getCurrentPlayer().getName(),
            offeredResource.name(),
            requestedResource.name(),
            OFFERED_AMOUNT,
            REQUESTED_AMOUNT));
  }
}
