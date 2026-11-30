package catan.framework.ui.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.Objects;
import javax.swing.Icon;

/** Draws the shared trophy shape at the requested size, colour, and stroke width. */
final class TrophyIcon implements Icon {
  private final int size;
  private final Color colour;
  private final float stroke;

  TrophyIcon(int size, Color colour, float stroke) {
    this.size = size;
    this.colour = Objects.requireNonNull(colour);
    this.stroke = stroke;
  }

  @Override
  public int getIconWidth() {
    return size;
  }

  @Override
  public int getIconHeight() {
    return size;
  }

  @Override
  public void paintIcon(Component component, Graphics graphics, int x, int y) {
    Graphics2D drawing = UiStyle.iconGraphics(graphics, x, y, stroke);

    drawing.scale(size / 18.0, size / 18.0);
    drawing.setColor(colour);

    Path2D cup = new Path2D.Double();

    cup.moveTo(5, 2);
    cup.lineTo(13, 2);
    cup.lineTo(13, 6);
    cup.curveTo(13, 11, 5, 11, 5, 6);
    cup.closePath();

    drawing.draw(cup);

    Path2D handles = new Path2D.Double();

    handles.moveTo(5, 4);
    handles.lineTo(2, 4);
    handles.curveTo(2, 8, 4, 9, 6, 8);

    handles.moveTo(13, 4);
    handles.lineTo(16, 4);
    handles.curveTo(16, 8, 14, 9, 12, 8);

    drawing.draw(handles);

    drawing.drawLine(9, 10, 9, 15);
    drawing.drawLine(5, 15, 13, 15);

    drawing.dispose();
  }
}
