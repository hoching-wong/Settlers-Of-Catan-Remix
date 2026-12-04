package catan.usecase.endturn;

import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.StructureType;
import catan.usecase.build.placement.PlacementStrategies;
import catan.usecase.build.placement.PlacementStrategy;
import catan.usecase.build.rules.BuildRequest;
import catan.usecase.build.rules.BuildRule;
import catan.usecase.build.rules.BuildRules;
import catan.usecase.port.GameRepository;
import java.util.Objects;

/**
 * Ends the current turn once the player has rolled and passes play to the next player. If they can
 * still build something, it asks for confirmation first, in case End Turn was pressed by accident.
 */
public class EndTurnInteractor implements EndTurnInputBoundary {
  private final GameRepository gameRepository;
  private final EndTurnOutputBoundary outputBoundary;
  private final PlacementStrategies placements = PlacementStrategies.standard();
  private final BuildRule buildRules = BuildRules.beforeChoosingLocation();

  /** Creates the interactor with the game store and the presenter. */
  public EndTurnInteractor(GameRepository gameRepository, EndTurnOutputBoundary outputBoundary) {
    this.gameRepository = Objects.requireNonNull(gameRepository, "gameRepository");
    this.outputBoundary = Objects.requireNonNull(outputBoundary, "outputBoundary");
  }

  @Override
  public void endTurn(EndTurnInputData inputData) {
    Objects.requireNonNull(inputData, "inputData");

    Game game = gameRepository.get();
    if (game == null) {
      outputBoundary.presentError("No game is in progress.");
      return;
    }
    if (game.getPhase() == GamePhase.GAME_OVER) {
      outputBoundary.presentError("The game is over.");
      return;
    }
    if (game.getPhase() == GamePhase.SETUP) {
      outputBoundary.presentError("Finish placing the starting settlements and roads first.");
      return;
    }
    if (!game.hasRolled()) {
      outputBoundary.presentError("Roll the dice before ending your turn.");
      return;
    }

    if (!inputData.confirmed() && canStillBuild(game)) {
      outputBoundary.presentCanStillBuild();
      return;
    }

    String previous = game.getCurrentPlayer().getName();
    game.endTurn();
    gameRepository.save(game);
    outputBoundary.presentTurnEnded(
        new EndTurnOutputData(previous, game.getCurrentPlayer().getName()));
  }

  /** Whether the current player can afford any structure and has somewhere to put it. */
  private boolean canStillBuild(Game game) {
    for (StructureType type : StructureType.values()) {
      PlacementStrategy placement = placements.get(type);
      BuildRequest request = new BuildRequest(game, placement, BuildRequest.NO_LOCATION);
      if (buildRules.check(request).isEmpty()
          && !placement.validLocations(game.getBoard(), game.getCurrentPlayer()).isEmpty()) {
        return true;
      }
    }
    return false;
  }
}
