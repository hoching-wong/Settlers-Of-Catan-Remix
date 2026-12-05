package use_case.boardstate;

import entity.Board;
import entity.Building;
import entity.City;
import entity.Edge;
import entity.HexCoordinate;
import entity.Player;
import entity.Tile;
import entity.Vertex;
import java.util.ArrayList;
import java.util.List;
import use_case.boardstate.BoardSnapshot.EdgeData;
import use_case.boardstate.BoardSnapshot.TileData;
import use_case.boardstate.BoardSnapshot.VertexData;

/** Converts a domain board into the read-only data sent to presenters. */
public final class BoardSnapshotMapper {
  private BoardSnapshotMapper() {}

  /**
   * Copies the board. {@code players} is the game's player list, used to turn owners into indexes
   * (so the view can colour them); pass an empty list before the game exists.
   */
  public static BoardSnapshot of(Board board, List<Player> players) {
    List<TileData> tiles = new ArrayList<>();
    for (Tile t : board.getTiles()) {
      HexCoordinate c = HexCoordinate.ofStandardTile(t.getId());
      List<Integer> corners = new ArrayList<>();
      for (Vertex v : t.getVertices()) {
        corners.add(v.getId());
      }
      String resource = t.getResourceType() == null ? null : t.getResourceType().name();
      tiles.add(
          new TileData(
              t.getId(),
              c.q(),
              c.r(),
              t.getTerrain().name(),
              resource,
              t.getNumberToken(),
              corners));
    }

    List<VertexData> vertices = new ArrayList<>();
    for (Vertex v : board.getVertices()) {
      Building b = v.getBuilding();
      if (b == null) {
        vertices.add(new VertexData(v.getId(), BoardSnapshot.NONE, BoardSnapshot.NO_OWNER));
      } else {
        String kind = b instanceof City ? BoardSnapshot.CITY : BoardSnapshot.SETTLEMENT;
        vertices.add(new VertexData(v.getId(), kind, players.indexOf(b.getOwner())));
      }
    }

    List<EdgeData> edges = new ArrayList<>();
    for (Edge e : board.getEdges()) {
      int owner = e.isOccupied() ? players.indexOf(e.getRoad().getOwner()) : BoardSnapshot.NO_OWNER;
      edges.add(new EdgeData(e.getId(), e.getVertex1().getId(), e.getVertex2().getId(), owner));
    }
    return new BoardSnapshot(tiles, vertices, edges);
  }
}
