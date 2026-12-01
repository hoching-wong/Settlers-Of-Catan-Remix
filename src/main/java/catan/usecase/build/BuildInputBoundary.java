package catan.usecase.build;

/** Use case 1: build a road, settlement or city during regular play. */
public interface BuildInputBoundary {
  /** Builds the chosen structure at the chosen location, if the rules allow it. */
  void execute(BuildInputData inputData);
}
