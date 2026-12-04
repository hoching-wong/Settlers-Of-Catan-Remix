package usecase.build;

import entity.BuildCost;
import entity.Game;
import entity.Player;
import entity.ResourceType;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import usecase.boardstate.BoardSnapshot;
import usecase.build.placement.PlacementStrategies;
import usecase.build.placement.PlacementStrategy;
import usecase.build.rules.BuildRequest;
import usecase.build.rules.BuildRule;
import usecase.build.rules.BuildRules;
import usecase.longestroad.LongestRoadInputBoundary;
import usecase.longestroad.LongestRoadInputData;
import usecase.longestroad.LongestRoadOutputData;
import usecase.port.GameRepository;
import usecase.recordwin.RecordWinInputBoundary;
import usecase.recordwin.RecordWinInputData;
import usecase.restartgame.GameResult;

/**
 * Use case 1. Checks the build with a chain of rules (turn, dice, cost, location), then pays,
 * places the structure, updates Longest Road (use case 6), checks for a winner (use case 7) and
 * records the winner's win (use case 9).
 */
public class BuildInteractor implements BuildInputBoundary {
  private final GameRepository repository;
  private final BuildOutputBoundary presenter;
  private final PlacementStrategies placements;
  private final BuildRule rules;
  private final LongestRoadInputBoundary longestRoadInteractor;
  private final RecordWinInputBoundary recordWin;

  /** The normal road, settlement and city rules. */
  public BuildInteractor(
      GameRepository repository,
      BuildOutputBoundary presenter,
      LongestRoadInputBoundary longestRoadInteractor,
      RecordWinInputBoundary recordWin) {
    this(
        repository,
        presenter,
        PlacementStrategies.standard(),
        BuildRules.forPlacing(),
        longestRoadInteractor,
        recordWin);
  }

  /** Uses the given placement and build rules, for example in tests. */
  public BuildInteractor(
      GameRepository repository,
      BuildOutputBoundary presenter,
      PlacementStrategies placements,
      BuildRule rules,
      LongestRoadInputBoundary longestRoadInteractor,
      RecordWinInputBoundary recordWin) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.presenter = Objects.requireNonNull(presenter, "presenter");
    this.placements = Objects.requireNonNull(placements, "placements");
    this.rules = Objects.requireNonNull(rules, "rules");
    this.longestRoadInteractor =
        Objects.requireNonNull(longestRoadInteractor, "longestRoadInteractor");
    this.recordWin = Objects.requireNonNull(recordWin, "recordWin");
  }

  @Override
  public void execute(BuildInputData inputData) {
    Game game = repository.get();
    if (game == null) {
      presenter.prepareFailView("No game is in progress.");
      return;
    }
    PlacementStrategy placement = placements.get(inputData.structure());
    Optional<String> error = rules.check(new BuildRequest(game, placement, inputData.locationId()));
    if (error.isPresent()) {
      presenter.prepareFailView(error.get());
      return;
    }

    Player player = game.getCurrentPlayer();
    player.getResources().spendResources(BuildCost.of(inputData.structure()));
    placement.place(game.getBoard(), player, inputData.locationId());

    LongestRoadOutputData longestRoadOutputData =
        longestRoadInteractor.execute(new LongestRoadInputData(game));

    boolean gameOver = game.checkVictory();
    repository.save(game);
    if (gameOver) {
      recordWin.recordWin(new RecordWinInputData(game.getWinner().getName()));
    }

    presenter.prepareSuccessView(
        new BuildOutputData(
            inputData.structure().name(),
            inputData.locationId(),
            player.getName(),
            player.getVictoryPoints(),
            resourcesOf(player),
            longestRoadOutputData.holderName(),
            longestRoadOutputData.roadLength(),
            gameOver ? GameResult.from(game) : null,
            BoardSnapshot.of(game.getBoard(), game.getPlayers())));
  }

  private static Map<String, Integer> resourcesOf(Player player) {
    Map<String, Integer> result = new LinkedHashMap<>();
    for (ResourceType type : ResourceType.values()) {
      result.put(type.name(), player.getResources().getResourceCount(type));
    }
    return result;
  }
}
