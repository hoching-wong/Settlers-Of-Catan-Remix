package use_case.boardstate;

import java.util.List;

/**
 * A read-only copy of everything on the board, in plain data, for output data objects. Presenters
 * get this instead of the board entity, so nothing outside the use case layer can change
 * the board by accident.
 *
 * <p>Any use case that changes the board (build, initial placement, ...) can put a fresh snapshot
 * in its output data so the board view is redrawn.
 *
 * @param tiles the 19 tiles in id order
 * @param vertices every vertex in id order
 * @param edges every edge in id order
 */
public record BoardSnapshot(List<TileData> tiles, List<VertexData> vertices, List<EdgeData> edges) {

  /** Owner index used when a vertex or edge is empty. */
  public static final int NO_OWNER = -1;

  /** Building names used in {@link VertexData#building()}. */
  public static final String NONE = "NONE";

  public static final String SETTLEMENT = "SETTLEMENT";
  public static final String CITY = "CITY";

  /**
   * One tile of the board.
   *
   * @param q axial column of the tile
   * @param r axial row of the tile
   * @param terrain terrain name, for example "FOREST"
   * @param resource resource name, or null for the desert
   * @param numberToken 2-12, or 0 for the desert
   * @param cornerVertexIds the 6 corner vertex ids in the tile's corner order
   */
  public record TileData(
      int id,
      int q,
      int r,
      String terrain,
      String resource,
      int numberToken,
      List<Integer> cornerVertexIds) {}

  /**
   * One vertex of the board and the building on it.
   *
   * @param ownerIndex index of the owner in the game's player list, or {@link #NO_OWNER}
   */
  public record VertexData(int id, String building, int ownerIndex) {}

  /**
   * One edge of the board and the road on it.
   *
   * @param ownerIndex index of the road's owner in the player list, or {@link #NO_OWNER}
   */
  public record EdgeData(int id, int vertex1Id, int vertex2Id, int ownerIndex) {}

  /** Copies the lists so the snapshot cannot be changed later. */
  public BoardSnapshot {
    tiles = List.copyOf(tiles);
    vertices = List.copyOf(vertices);
    edges = List.copyOf(edges);
  }
}
