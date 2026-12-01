package catan.usecase.startgame;

/** Starts a new game: UC3 (players and board) and UC4 (city and weather). */
public interface StartGameInputBoundary {

  /** Starts a new game from what was entered on the start menu. */
  void startGame(StartGameInputData inputData);
}
