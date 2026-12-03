package catan.framework.ui.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.Map;
import javax.swing.Icon;

/** A shared icon representing a resource. */
final class ResourceIcon implements Icon {

  private static final int ICON_SIZE = 16;

  private static final Map<String, Color> RESOURCE_ICON_COLORS =
      Map.of(
          "LUMBER", new Color(0x5A7440),
          "BRICK", new Color(0x985B45),
          "GRAIN", new Color(0xA88525),
          "WOOL", new Color(0x858B92),
          "ORE", new Color(0x7A6798));

  private static final Color UNKNOWN_COLOR = new Color(0x333333);

  private final String resource;

  /**
   * Creates an icon for the given resource.
   *
   * @param resource the resource name
   */
  ResourceIcon(String resource) {
    this.resource = resource;
  }

  /**
   * Returns the colour a resource's icon is drawn in, darker than its chip's background.
   *
   * @param resource the resource, such as "LUMBER"
   * @return the colour, or dark grey for an unknown resource
   */
  static Color color(String resource) {
    return RESOURCE_ICON_COLORS.getOrDefault(resource, UNKNOWN_COLOR);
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
    final Graphics2D drawing = UiStyle.iconGraphics(graphics, x, y, 1.3f);

    drawing.setColor(color(resource));

    switch (resource) {
      case "LUMBER" -> drawLumber(drawing);
      case "BRICK" -> drawBrick(drawing);
      case "GRAIN" -> drawGrain(drawing);
      case "WOOL" -> drawWool(drawing);
      case "ORE" -> drawOre(drawing);

      default -> {
        // No icon is drawn for an unknown resource.
      }
    }

    drawing.dispose();
  }

  /** Draws two trees representing lumber. */
  private static void drawLumber(Graphics2D drawing) {
    drawing.drawPolygon(new int[] {5, 1, 9}, new int[] {2, 11, 11}, 3);

    drawing.drawLine(5, 11, 5, 14);

    drawing.drawPolygon(new int[] {11, 8, 14}, new int[] {5, 12, 12}, 3);

    drawing.drawLine(11, 12, 11, 14);
  }

  /** Draws a brick wall. */
  private static void drawBrick(Graphics2D drawing) {
    drawing.drawRect(1, 3, 13, 10);

    drawing.drawLine(1, 8, 14, 8);

    drawing.drawLine(5, 3, 5, 8);
    drawing.drawLine(10, 3, 10, 8);

    drawing.drawLine(8, 8, 8, 13);
  }

  /** Draws a wheat stalk representing grain. */
  private static void drawGrain(Graphics2D drawing) {
    drawing.drawLine(8, 2, 8, 14);

    drawing.drawLine(8, 5, 4, 2);
    drawing.drawLine(8, 5, 12, 2);

    drawing.drawLine(8, 8, 3, 5);
    drawing.drawLine(8, 8, 13, 5);

    drawing.drawLine(8, 11, 3, 8);
    drawing.drawLine(8, 11, 13, 8);
  }

  /** Draws the wool outline. */
  private static void drawWool(Graphics2D drawing) {
    final Path2D wool = new Path2D.Double();

    wool.moveTo(4, 13);

    wool.curveTo(0, 13, 0, 7, 4, 7);
    wool.curveTo(3, 2, 9, 1, 10, 5);
    wool.curveTo(15, 3, 17, 10, 13, 12);
    wool.curveTo(12, 13, 10, 13, 4, 13);

    wool.closePath();

    drawing.draw(wool);
  }

  /** Draws a gemstone representing ore. */
  private static void drawOre(Graphics2D drawing) {
    drawing.drawPolygon(new int[] {1, 4, 11, 14, 8}, new int[] {6, 2, 2, 6, 14}, 5);

    drawing.drawLine(1, 6, 14, 6);

    drawing.drawLine(4, 2, 8, 14);
    drawing.drawLine(11, 2, 8, 14);
  }
}
