package catan.framework.ui.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.GlyphVector;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import javax.swing.Icon;

/**
 * A player's number on a circle in their colour. The same number is on their pieces on the board,
 * so players can be told apart without seeing the colours.
 */
final class PlayerBadge implements Icon {
  /** The colour of the number: black is easy to read on all four player colours. */
  static final Color NUMBER_COLOR = Color.BLACK;

  private static final int ICON_SIZE = 18;

  private final int playerIndex;

  /**
   * Creates the badge shown beside a player's name.
   *
   * @param playerIndex the player's place in the turn order, starting at 0
   */
  PlayerBadge(int playerIndex) {
    this.playerIndex = playerIndex;
  }

  /**
   * Returns the number shown for a player.
   *
   * @param playerIndex the player's place in the turn order, starting at 0
   * @return "1" for the first player, and so on
   */
  static String number(int playerIndex) {
    return String.valueOf(playerIndex + 1);
  }

  /**
   * Draws a player's number on a circle in their colour.
   *
   * @param g where to draw
   * @param playerIndex the player's place in the turn order, starting at 0
   * @param cx the middle of the circle, across
   * @param cy the middle of the circle, down
   * @param radius the circle's radius
   */
  static void paintCircle(Graphics2D g, int playerIndex, double cx, double cy, double radius) {
    Ellipse2D circle = new Ellipse2D.Double(cx - radius, cy - radius, 2 * radius, 2 * radius);
    g.setColor(UiStyle.playerColor(playerIndex));
    g.fill(circle);
    g.setColor(BoardColors.OUTLINE);
    g.setStroke(new BasicStroke((float) Math.max(1, radius * 0.12)));
    g.draw(circle);
    paintNumber(g, playerIndex, cx, cy, radius * 1.5);
  }

  /**
   * Draws a player's number, centred on a point.
   *
   * @param g where to draw
   * @param playerIndex the player's place in the turn order, starting at 0
   * @param cx the middle of the number, across
   * @param cy the middle of the number, down
   * @param fontSize the size of the number
   */
  static void paintNumber(Graphics2D g, int playerIndex, double cx, double cy, double fontSize) {
    Font font = new Font(Font.SANS_SERIF, Font.BOLD, 1).deriveFont((float) fontSize);
    GlyphVector glyphs = font.createGlyphVector(g.getFontRenderContext(), number(playerIndex));
    // Centred by its ink, not its line height, so it sits in the middle of a small shape.
    Rectangle2D ink = glyphs.getVisualBounds();
    g.setColor(NUMBER_COLOR);
    g.fill(glyphs.getOutline((float) (cx - ink.getCenterX()), (float) (cy - ink.getCenterY())));
  }

  @Override
  public int getIconWidth() {
    return ICON_SIZE;
  }

  @Override
  public int getIconHeight() {
    return ICON_SIZE;
  }

  @Override
  public void paintIcon(Component component, Graphics graphics, int x, int y) {
    Graphics2D g = (Graphics2D) graphics.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    paintCircle(g, playerIndex, x + ICON_SIZE / 2.0, y + ICON_SIZE / 2.0, ICON_SIZE / 2.0 - 1);
    g.dispose();
  }
}
