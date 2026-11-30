package catan.usecase.longestroad;

/**
 * Contains the Longest Road information to display.
 *
 * @param holderName the current holder's name, or null if no player holds the title
 * @param roadLength the holder's road length, or zero if there is no holder
 */
public record LongestRoadOutputData(String holderName, int roadLength) {

  /**
   * Validates the Longest Road result.
   *
   * @throws IllegalArgumentException if the road length is negative or if a nonzero road length is
   *     provided without a holder
   */
  public LongestRoadOutputData {
    if (roadLength < 0) {
      throw new IllegalArgumentException("Road length cannot be negative");
    }

    if (holderName == null && roadLength != 0) {
      throw new IllegalArgumentException("Road length must be zero without a holder");
    }
  }
}
