package catan.usecase.longestroad;

/** Input boundary for recalculating the Longest Road. */
public interface LongestRoadInputBoundary {

  /**
   * Recalculates the Longest Road holder and updates the associated victory points.
   *
   * @param inputData the input containing the current game
   * @return the updated Longest Road information, or an empty result if no holder exists
   * @throws NullPointerException if inputData is null
   */
  LongestRoadOutputData execute(LongestRoadInputData inputData);
}
