package catan.usecase.generateboard;

/** Use case 8: randomly generate the board for a new game. */
public interface GenerateBoardInputBoundary {
  /** Generates a new random board for the next game. */
  void execute(GenerateBoardInputData inputData);
}
