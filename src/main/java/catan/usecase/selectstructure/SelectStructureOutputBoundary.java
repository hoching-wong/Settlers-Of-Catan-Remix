package catan.usecase.selectstructure;

/** Implemented by the presenter that highlights the valid locations. */
public interface SelectStructureOutputBoundary {
  /** Highlights the locations where the player can build. */
  void prepareSuccessView(SelectStructureOutputData outputData);

  /** Shows why the player cannot build that structure now. */
  void prepareFailView(String errorMessage);
}
