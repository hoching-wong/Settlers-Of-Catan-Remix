package catan.usecase.build;

/** Implemented by the presenter that shows the result of a build. */
public interface BuildOutputBoundary {
  /** Shows the board and the player's state after a successful build. */
  void prepareSuccessView(BuildOutputData outputData);

  /** Shows why the build was not allowed. */
  void prepareFailView(String errorMessage);
}
