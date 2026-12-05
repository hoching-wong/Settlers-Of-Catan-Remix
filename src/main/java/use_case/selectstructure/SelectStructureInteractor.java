package use_case.selectstructure;

import entity.Game;
import entity.StructureType;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import use_case.build.placement.PlacementStrategies;
import use_case.build.placement.PlacementStrategy;
import use_case.build.rules.BuildRequest;
import use_case.build.rules.BuildRule;
import use_case.build.rules.BuildRules;
import use_case.port.GameRepository;

/**
 * Checks that the player may build the chosen structure at all (same rule chain as the build, minus
 * the location), then lists every place it could go. Nothing on the board changes.
 */
public class SelectStructureInteractor implements SelectStructureInputBoundary {
  private final GameRepository repository;
  private final SelectStructureOutputBoundary presenter;
  private final PlacementStrategies placements;
  private final BuildRule rules;

  /** Uses the normal road, settlement and city rules. */
  public SelectStructureInteractor(
      GameRepository repository, SelectStructureOutputBoundary presenter) {
    this(
        repository, presenter, PlacementStrategies.standard(), BuildRules.beforeChoosingLocation());
  }

  /** Uses the given placement and build rules, for example in tests. */
  public SelectStructureInteractor(
      GameRepository repository,
      SelectStructureOutputBoundary presenter,
      PlacementStrategies placements,
      BuildRule rules) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.presenter = Objects.requireNonNull(presenter, "presenter");
    this.placements = Objects.requireNonNull(placements, "placements");
    this.rules = Objects.requireNonNull(rules, "rules");
  }

  @Override
  public void execute(SelectStructureInputData inputData) {
    final StructureType structure = StructureType.valueOf(inputData.structure());
    Game game = repository.get();
    if (game == null) {
      presenter.prepareFailView("No game is in progress.");
      return;
    }
    PlacementStrategy placement = placements.get(structure);
    Optional<String> error =
        rules.check(new BuildRequest(game, placement, BuildRequest.NO_LOCATION));
    if (error.isPresent()) {
      presenter.prepareFailView(error.get());
      return;
    }
    List<Integer> valid = placement.validLocations(game.getBoard(), game.getCurrentPlayer());
    if (valid.isEmpty()) {
      presenter.prepareFailView(
          "There is nowhere you can build a "
              + structure.name().toLowerCase(java.util.Locale.ROOT)
              + " right now.");
      return;
    }
    presenter.prepareSuccessView(
        new SelectStructureOutputData(
            structure.name(),
            placement.locationKind().name(),
            valid,
            game.getCurrentPlayer().getName()));
  }
}
