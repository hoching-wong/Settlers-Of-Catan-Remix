package interfaceadapter.controller;

import java.util.Objects;
import usecase.leaderboard.LeaderboardInputBoundary;
import usecase.leaderboard.LeaderboardInputData;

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
