package catan.framework.ui.swing;

/**
 * Told when the player clicks a corner or an edge of the board. The build view listens for
 * this; the initial placement view can listen too, so the same board panel works for setup.
 */
public interface BoardClickListener {
  /** Called when the player clicks the vertex with this id. */
  void vertexClicked(int vertexId);

  /** Called when the player clicks the edge with this id. */
  void edgeClicked(int edgeId);
}
