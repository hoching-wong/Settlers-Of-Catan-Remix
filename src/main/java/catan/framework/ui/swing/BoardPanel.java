package catan.framework.ui.swing;

import catan.interfaceadapter.viewmodel.BoardPoint;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.EdgeView;
import catan.interfaceadapter.viewmodel.TileView;
import catan.interfaceadapter.viewmodel.VertexView;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Draws the board from the {@link BoardViewModel} and turns mouse clicks into "vertex 12 was
 * clicked" or "edge 40 was clicked". Every piece shows its owner's number as well as their colour.
 * It holds no game logic: what a click means is up to the {@link BoardClickListener}s.
 */
public class BoardPanel extends JPanel {
  /** A city is 4.4 of these wide, in board units. */
  private static final double CITY_UNIT = 0.13;

  /**
   * Half the width and height of the board in board units, plus a margin just big enough for a
   * highlighted corner on the outside of the board.
   */
  private static final double HALF_WIDTH = Math.sqrt(3) * 2.5 + 0.4;

  private static final double HALF_HEIGHT = 4.0 + 0.4;

  /**
   * How close (in board units) the mouse must be to a corner, or to the middle of an edge, to pick
   * it. Edges are 1 long, so this is nearly half way to the next corner, with a small gap in
   * between so a click there does not place a piece by accident.
   */
  private static final double PICK_RADIUS = 0.45;

  private final BoardViewModel viewModel;
  private final List<BoardClickListener> listeners = new ArrayList<>();
  private int hoverVertex = -1;
  private int hoverEdge = -1;
  private int pressedVertex = -1;
  private int pressedEdge = -1;

  /**
   * Creates the panel and redraws it whenever the view model changes. It is see-through, so only
   * the tiles are drawn, on whatever is behind the board.
   */
  public BoardPanel(BoardViewModel viewModel) {
    this.viewModel = viewModel;
    setPreferredSize(new Dimension(720, 640));
    setOpaque(false);
    viewModel.addPropertyChangeListener(evt -> repaint());

    MouseAdapter mouse =
        new MouseAdapter() {
          @Override
          public void mouseMoved(MouseEvent e) {
            updateHover(e.getX(), e.getY());
          }

          @Override
          public void mouseExited(MouseEvent e) {
            hoverVertex = -1;
            hoverEdge = -1;
            repaint();
          }

          // Not mouseClicked: Java skips that if the mouse moves at all while the button is down.
          @Override
          public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
              BoardPoint p = toBoard(e.getX(), e.getY());
              pressedVertex = vertexAt(p);
              pressedEdge = edgeAt(p);
            }
          }

          @Override
          public void mouseDragged(MouseEvent e) {
            updateHover(e.getX(), e.getY());
          }

          @Override
          public void mouseReleased(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
              handleRelease(toBoard(e.getX(), e.getY()));
            }
          }
        };
    addMouseListener(mouse);
    addMouseMotionListener(mouse);
  }

  /** Adds a listener that is told about vertex and edge clicks. */
  public void addClickListener(BoardClickListener listener) {
    listeners.add(listener);
  }

  // ---- coordinates ----

  private double scale() {
    return Math.min(getWidth() / (2 * HALF_WIDTH), getHeight() / (2 * HALF_HEIGHT));
  }

  private Point2D.Double toScreen(BoardPoint p) {
    double s = scale();
    return new Point2D.Double(getWidth() / 2.0 + p.x() * s, getHeight() / 2.0 + p.y() * s);
  }

  private BoardPoint toBoard(int x, int y) {
    double s = scale();
    return new BoardPoint((x - getWidth() / 2.0) / s, (y - getHeight() / 2.0) / s);
  }

  // ---- picking ----

  /** The corner the mouse is close enough to, or -1 if a corner is not what goes down next. */
  private int vertexAt(BoardPoint p) {
    if (!BoardState.VERTEX.equals(expectedKind())) {
      return -1;
    }
    int best = -1;
    double bestDist = PICK_RADIUS;
    for (VertexView v : viewModel.getState().getVertices()) {
      double d = distance(v.position(), p);
      if (d < bestDist) {
        bestDist = d;
        best = v.id();
      }
    }
    return best;
  }

  /** The edge whose middle the mouse is close enough to, or -1 if a road does not go down next. */
  private int edgeAt(BoardPoint p) {
    if (!BoardState.EDGE.equals(expectedKind())) {
      return -1;
    }
    int best = -1;
    double bestDist = PICK_RADIUS;
    for (EdgeView e : viewModel.getState().getEdges()) {
      double d = distance(e.midpoint(), p);
      if (d < bestDist) {
        bestDist = d;
        best = e.id();
      }
    }
    return best;
  }

  /** What a click places now, while building or during initial placement, or null for nothing. */
  private String expectedKind() {
    BoardState state = viewModel.getState();
    return state.getTargetKind() != null ? state.getTargetKind() : state.getSetupTarget();
  }

  private static double distance(BoardPoint a, BoardPoint b) {
    return Math.hypot(a.x() - b.x(), a.y() - b.y());
  }

  private void updateHover(int x, int y) {
    BoardPoint p = toBoard(x, y);
    int v = vertexAt(p);
    int e = v >= 0 ? -1 : edgeAt(p);
    if (v != hoverVertex || e != hoverEdge) {
      hoverVertex = v;
      hoverEdge = e;
      repaint();
    }
  }

  /** Counts as a click if the button comes up on the same place it went down on. */
  private void handleRelease(BoardPoint p) {
    int vertex = pressedVertex;
    int edge = pressedEdge;
    pressedVertex = -1;
    pressedEdge = -1;
    if (vertex >= 0 && vertex == vertexAt(p)) {
      for (BoardClickListener l : listeners) {
        l.vertexClicked(vertex);
      }
    } else if (edge >= 0 && edge == edgeAt(p)) {
      for (BoardClickListener l : listeners) {
        l.edgeClicked(edge);
      }
    }
  }

  // ---- drawing ----

  @Override
  protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);
    Graphics2D g = (Graphics2D) graphics.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    BoardState state = viewModel.getState();
    double s = scale();

    for (TileView tile : state.getTiles()) {
      drawTile(g, tile, s);
    }
    for (EdgeView edge : state.getEdges()) {
      boolean highlighted = state.getHighlightedEdgeIds().contains(edge.id());
      if (edge.hasRoad()) {
        drawRoad(g, edge, s);
      } else if (highlighted) {
        drawEdgeHighlight(g, edge, s, edge.id() == hoverEdge);
      }
    }
    for (VertexView vertex : state.getVertices()) {
      boolean highlighted = state.getHighlightedVertexIds().contains(vertex.id());
      if (!vertex.isEmpty()) {
        drawBuilding(g, vertex, s, highlighted, vertex.id() == hoverVertex);
      } else if (highlighted) {
        drawVertexHighlight(g, vertex, s, vertex.id() == hoverVertex);
      }
    }
    g.dispose();
  }

  private void drawTile(Graphics2D g, TileView tile, double s) {
    Path2D hex = new Path2D.Double();
    for (int i = 0; i < tile.corners().size(); i++) {
      Point2D.Double p = toScreen(tile.corners().get(i));
      if (i == 0) {
        hex.moveTo(p.x, p.y);
      } else {
        hex.lineTo(p.x, p.y);
      }
    }
    hex.closePath();
    g.setColor(BoardColors.terrain(tile.terrain()));
    g.fill(hex);
    g.setColor(BoardColors.HEX_BORDER);
    g.setStroke(new BasicStroke((float) (s * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.draw(hex);

    Point2D.Double c = toScreen(tile.centre());
    drawLabel(g, tile, c.x, c.y - s * 0.55, s);

    if (tile.hasNumberToken()) {
      drawToken(g, tile, c, s);
    }
  }

  /**
   * Writes what the tile produces in black, with its resource's icon in front, centred above the
   * token. The desert has no icon.
   */
  private static void drawLabel(Graphics2D g, TileView tile, double cx, double cy, double s) {
    int fontSize = Math.max(9, (int) (s * 0.2));
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
    String resource = BoardColors.resource(tile.terrain());
    if (resource == null) {
      drawCentredText(g, tile.label(), cx, cy, BoardColors.TILE_TEXT, 0);
      return;
    }

    // The icon is drawn at 16 pixels, so it is scaled to sit a little taller than the letters.
    ResourceIcon icon = new ResourceIcon(resource);
    double scale = fontSize * 1.15 / icon.getIconHeight();
    double iconWidth = icon.getIconWidth() * scale;
    double gap = fontSize * 0.3;
    FontMetrics metrics = g.getFontMetrics();
    double textWidth = metrics.stringWidth(tile.label());
    double left = cx - (iconWidth + gap + textWidth) / 2;

    Graphics2D iconDrawing = (Graphics2D) g.create();
    iconDrawing.translate(left, cy - icon.getIconHeight() * scale / 2);
    iconDrawing.scale(scale, scale);
    icon.paintIcon(null, iconDrawing, 0, 0);
    iconDrawing.dispose();

    drawCentredText(
        g, tile.label(), left + iconWidth + gap + textWidth / 2, cy, BoardColors.TILE_TEXT, 0);
  }

  private void drawToken(Graphics2D g, TileView tile, Point2D.Double c, double s) {
    double r = s * 0.34;
    Ellipse2D token = new Ellipse2D.Double(c.x - r, c.y - r, 2 * r, 2 * r);
    g.setColor(new Color(0, 0, 0, 60));
    g.fill(new Ellipse2D.Double(c.x - r + 2, c.y - r + 3, 2 * r, 2 * r));
    g.setColor(BoardColors.TOKEN_FILL);
    g.fill(token);
    g.setColor(BoardColors.TOKEN_BORDER);
    g.setStroke(new BasicStroke((float) Math.max(1, s * 0.025)));
    g.draw(token);

    Color ink = tile.red() ? BoardColors.TOKEN_RED : BoardColors.TOKEN_TEXT;
    g.setFont(new Font(Font.SERIF, Font.BOLD, Math.max(10, (int) (s * (tile.red() ? 0.34 : 0.3)))));
    drawCentredText(g, String.valueOf(tile.numberToken()), c.x, c.y - s * 0.04, ink, 0);

    double dot = Math.max(2, s * 0.045);
    double gap = dot * 1.7;
    double startX = c.x - (tile.pips() - 1) * gap / 2;
    g.setColor(ink);
    for (int i = 0; i < tile.pips(); i++) {
      g.fill(new Ellipse2D.Double(startX + i * gap - dot / 2, c.y + s * 0.17, dot, dot));
    }
  }

  private void drawRoad(Graphics2D g, EdgeView edge, double s) {
    Point2D.Double a = toScreen(shrink(edge.from(), edge.to()));
    Point2D.Double b = toScreen(shrink(edge.to(), edge.from()));
    g.setStroke(new BasicStroke((float) (s * 0.2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(BoardColors.OUTLINE);
    g.draw(new Line2D.Double(a, b));
    g.setStroke(new BasicStroke((float) (s * 0.13), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(BoardColors.player(edge.ownerIndex()));
    g.draw(new Line2D.Double(a, b));
    PlayerBadge.paintCircle(g, edge.ownerIndex(), (a.x + b.x) / 2, (a.y + b.y) / 2, s * 0.14);
  }

  /** Pulls an edge's end in a little so roads don't cover the corner pieces. */
  private static BoardPoint shrink(BoardPoint from, BoardPoint to) {
    double t = 0.18;
    return new BoardPoint(from.x() + (to.x() - from.x()) * t, from.y() + (to.y() - from.y()) * t);
  }

  private void drawEdgeHighlight(Graphics2D g, EdgeView edge, double s, boolean hover) {
    Point2D.Double a = toScreen(shrink(edge.from(), edge.to()));
    Point2D.Double b = toScreen(shrink(edge.to(), edge.from()));
    float width = (float) (s * (hover ? 0.17 : 0.11));
    g.setColor(BoardColors.OUTLINE);
    g.setStroke(
        new BasicStroke(width + (float) (s * 0.05), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.draw(new Line2D.Double(a, b));
    g.setColor(hover ? BoardColors.HIGHLIGHT_HOVER : BoardColors.HIGHLIGHT);
    g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.draw(new Line2D.Double(a, b));
  }

  private void drawVertexHighlight(Graphics2D g, VertexView vertex, double s, boolean hover) {
    Point2D.Double p = toScreen(vertex.position());
    double r = s * (hover ? 0.19 : 0.14);
    Ellipse2D ring = new Ellipse2D.Double(p.x - r, p.y - r, 2 * r, 2 * r);
    g.setColor(hover ? BoardColors.HIGHLIGHT_HOVER : BoardColors.HIGHLIGHT);
    g.fill(ring);
    g.setColor(BoardColors.OUTLINE);
    g.setStroke(new BasicStroke((float) Math.max(1, s * 0.025)));
    g.draw(ring);
  }

  private void drawBuilding(
      Graphics2D g, VertexView vertex, double s, boolean highlighted, boolean hover) {
    Point2D.Double p = toScreen(vertex.position());
    boolean city = "CITY".equals(vertex.building());
    if (highlighted) {
      // a settlement that can be upgraded to a city
      double r = s * (hover ? 0.36 : 0.31);
      g.setColor(hover ? BoardColors.HIGHLIGHT_HOVER : BoardColors.HIGHLIGHT);
      g.fill(new Ellipse2D.Double(p.x - r, p.y - r, 2 * r, 2 * r));
    }
    Path2D shape = city ? cityShape(p, s) : settlementShape(p, s);
    g.setColor(BoardColors.player(vertex.ownerIndex()));
    g.fill(shape);
    g.setColor(BoardColors.OUTLINE);
    g.setStroke(
        new BasicStroke(
            (float) Math.max(1.2, s * 0.035), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.draw(shape);
    // A city has the most room in its tower, which is on the left.
    double numberX = city ? p.x - 1.1 * CITY_UNIT * s : p.x;
    PlayerBadge.paintNumber(g, vertex.ownerIndex(), numberX, p.y + s * 0.02, s * 0.24);
  }

  /** A little house. */
  private static Path2D settlementShape(Point2D.Double p, double s) {
    double w = s * 0.2;
    double h = s * 0.155;
    Path2D house = new Path2D.Double();
    house.moveTo(p.x - w, p.y + h);
    house.lineTo(p.x - w, p.y - h * 0.3);
    house.lineTo(p.x, p.y - h * 1.5);
    house.lineTo(p.x + w, p.y - h * 0.3);
    house.lineTo(p.x + w, p.y + h);
    house.closePath();
    return house;
  }

  /** A house with a tall tower on the left. */
  private static Path2D cityShape(Point2D.Double p, double s) {
    double u = s * CITY_UNIT;
    Path2D city = new Path2D.Double();
    city.moveTo(p.x - 2.2 * u, p.y + 1.4 * u);
    city.lineTo(p.x - 2.2 * u, p.y - 1.4 * u);
    city.lineTo(p.x - 1.1 * u, p.y - 2.5 * u);
    city.lineTo(p.x, p.y - 1.4 * u);
    city.lineTo(p.x, p.y - 0.4 * u);
    city.lineTo(p.x + 2.2 * u, p.y - 0.4 * u);
    city.lineTo(p.x + 2.2 * u, p.y + 1.4 * u);
    city.closePath();
    return city;
  }

  private static void drawCentredText(
      Graphics2D g, String text, double cx, double cy, Color color, int offset) {
    FontMetrics fm = g.getFontMetrics();
    int x = (int) Math.round(cx - fm.stringWidth(text) / 2.0) + offset;
    int y = (int) Math.round(cy + (fm.getAscent() - fm.getDescent()) / 2.0) + offset;
    g.setColor(color);
    g.drawString(text, x, y);
  }
}
