package use_case.gamestatus;

/** Input boundary for viewing the current game status. */
public interface GameStatusInputBoundary {

  /** Retrieves the current game status and reports the result through the output boundary. */
  void viewGameStatus();
}
