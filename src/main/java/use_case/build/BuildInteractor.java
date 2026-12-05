package use_case.build;

import entity.BuildCost;
import entity.Game;
import entity.Player;
import entity.ResourceType;
import entity.StructureType;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import use_case.boardstate.BoardSnapshotMapper;
import use_case.build.placement.PlacementStrategies;
import use_case.build.placement.PlacementStrategy;
import use_case.build.rules.BuildRequest;
import use_case.build.rules.BuildRule;
import use_case.build.rules.BuildRules;
import use_case.longestroad.LongestRoadInputBoundary;
import use_case.longestroad.LongestRoadInputData;
import use_case.longestroad.LongestRoadOutputData;
import use_case.port.GameRepository;
import use_case.recordwin.RecordWinInputBoundary;
import use_case.recordwin.RecordWinInputData;
import use_case.restartgame.GameResultMapper;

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
    final StructureType structure = StructureType.valueOf(inputData.structure());
    Game game = repository.get();
    if (game == null) {
      presenter.prepareFailView("No game is in progress.");
      return;
    }
    PlacementStrategy placement = placements.get(structure);
    Optional<String> error = rules.check(new BuildRequest(game, placement, inputData.locationId()));
    if (error.isPresent()) {
      presenter.prepareFailView(error.get());
      return;
    }

    Player player = game.getCurrentPlayer();
    player.getResources().spendResources(BuildCost.of(structure));
    placement.place(game.getBoard(), player, inputData.locationId());

    LongestRoadOutputData longestRoadOutputData =
        longestRoadInteractor.execute(new LongestRoadInputData());

    boolean gameOver = game.checkVictory();
    repository.save(game);
    if (gameOver) {
      recordWin.recordWin(new RecordWinInputData(game.getWinner().getName()));
    }

    presenter.prepareSuccessView(
        new BuildOutputData(
            structure.name(),
            inputData.locationId(),
            player.getName(),
            player.getVictoryPoints(),
            resourcesOf(player),
            longestRoadOutputData.holderName(),
            longestRoadOutputData.roadLength(),
            gameOver ? GameResultMapper.from(game) : null,
            BoardSnapshotMapper.of(game.getBoard(), game.getPlayers())));
  }

  private static Map<String, Integer> resourcesOf(Player player) {
    Map<String, Integer> result = new LinkedHashMap<>();
    for (ResourceType type : ResourceType.values()) {
      result.put(type.name(), player.getResources().getResourceCount(type));
    }
    return result;
  }
}
