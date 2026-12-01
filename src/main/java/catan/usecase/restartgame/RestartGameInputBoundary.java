package catan.usecase.restartgame;

/** Leaves a finished game for the start menu: UC7 "restart a new game or exit to the main menu". */
public interface RestartGameInputBoundary {

  /** Leaves the finished game and returns to the start menu. */
  void restartGame(RestartGameInputData inputData);
}
