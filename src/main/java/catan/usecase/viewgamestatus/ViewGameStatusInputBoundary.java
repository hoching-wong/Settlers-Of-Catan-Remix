package catan.usecase.viewgamestatus;

/** Input boundary for viewing the current game status. */
public interface ViewGameStatusInputBoundary {

  /** Retrieves the current game status and reports the result through the output boundary. */
  void viewGameStatus();
}
