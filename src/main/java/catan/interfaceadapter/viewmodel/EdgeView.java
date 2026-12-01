package catan.interfaceadapter.viewmodel;

/**
 * One edge as the board view draws it.
 *
 * @param ownerIndex index of the player whose road is here, or -1 when empty
 */
public record EdgeView(int id, BoardPoint from, BoardPoint to, int ownerIndex) {
  /** Returns the middle of the edge. */
  public BoardPoint midpoint() {
    return from.midpoint(to);
  }

  /** Returns whether a road is built on this edge. */
  public boolean hasRoad() {
    return ownerIndex >= 0;
  }
}
