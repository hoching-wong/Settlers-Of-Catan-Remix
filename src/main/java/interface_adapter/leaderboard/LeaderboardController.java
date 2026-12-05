package interface_adapter.leaderboard;

import java.util.Objects;
import use_case.leaderboard.LeaderboardInputBoundary;
import use_case.leaderboard.LeaderboardInputData;

/** Asks for the leaderboard to be loaded. */
public class LeaderboardController {

  private final LeaderboardInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the use case that loads the leaderboard
   */
  public LeaderboardController(LeaderboardInputBoundary interactor) {
    this.interactor = Objects.requireNonNull(interactor);
  }

  /** Asks for the leaderboard to be loaded into its view model. */
  public void show() {
    interactor.showLeaderboard(new LeaderboardInputData());
  }
}
