package use_case.longestroad;

import entity.Game;
import entity.LongestRoadCalculator;
import entity.Player;
import java.util.Objects;
import use_case.port.GameRepository;

/** Handles the Longest Road calculation for the current game. */
public class LongestRoadInteractor implements LongestRoadInputBoundary {
  private final GameRepository repository;

  /** Uses the same current-game repository as the calling build use case. */
  public LongestRoadInteractor(GameRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Recalculates the Longest Road holder and returns the result. The caller saves the updated
   * game after completing its other changes.
   *
   * @param inputData the input data
   * @return the updated Longest Road information
   */
  @Override
  public LongestRoadOutputData execute(LongestRoadInputData inputData) {
    Objects.requireNonNull(inputData, "inputData");

    Game game = repository.get();

    if (game == null) {
      return new LongestRoadOutputData(null, 0);
    }

    Player holder = game.updateLongestRoadHolder();

    if (holder == null) {
      return new LongestRoadOutputData(null, 0);
    }

    int roadLength = LongestRoadCalculator.longestRoadOf(holder, game.getBoard());

    return new LongestRoadOutputData(holder.getName(), roadLength);
  }
}
