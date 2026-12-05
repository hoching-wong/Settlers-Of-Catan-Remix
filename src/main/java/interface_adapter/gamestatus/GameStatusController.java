package interface_adapter.gamestatus;

import java.util.Objects;
import use_case.gamestatus.GameStatusInputBoundary;

/** Controller for requesting the current game status. */
public class GameStatusController {
  private final GameStatusInputBoundary interactor;

  /**
   * Creates a controller for requesting game status updates.
   *
   * @param interactor the input boundary for viewing game status
   * @throws NullPointerException if interactor is null
   */
  public GameStatusController(GameStatusInputBoundary interactor) {
    this.interactor = Objects.requireNonNull(interactor);
  }

  /** Requests the latest game status through the input boundary. */
  public void execute() {
    interactor.viewGameStatus();
  }
}
