package catan.usecase.generateboard;

/** Implemented by the presenter that shows the new board. */
public interface GenerateBoardOutputBoundary {
  /** Shows the newly generated board. */
  void prepareSuccessView(GenerateBoardOutputData outputData);

  /** Shows why a new board could not be generated. */
  void prepareFailView(String errorMessage);
}
