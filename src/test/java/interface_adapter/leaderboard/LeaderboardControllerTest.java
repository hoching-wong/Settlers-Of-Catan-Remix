package interface_adapter.leaderboard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.leaderboard.LeaderboardInputBoundary;
import use_case.leaderboard.LeaderboardInputData;

class LeaderboardControllerTest {

  @Test
  void showAsksTheUseCaseForTheLeaderboardOnce() {
    List<LeaderboardInputData> calls = new ArrayList<>();
    LeaderboardInputBoundary fake = calls::add;

    new LeaderboardController(fake).show();

    assertEquals(1, calls.size());
  }
}
