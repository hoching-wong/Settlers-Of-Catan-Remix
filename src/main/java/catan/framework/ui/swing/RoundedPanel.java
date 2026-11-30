package catan.framework.ui.swing;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/** A rounded background with optional child clipping and outline. */
final class RoundedPanel extends JPanel {
  private final int arc;
  private final Color outline;
  private final boolean clipChildren;

  RoundedPanel(int arc, Color outline) {
    this(arc, outline, true);
  }

  RoundedPanel(int arc, Color outline, boolean clipChildren) {
    this.clipChildren = clipChildren;
    this.arc = arc;
    this.outline = outline;

    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);

    Graphics2D drawing = (Graphics2D) graphics.create();

    drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    drawing.setColor(getBackground());
    drawing.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));

    drawing.dispose();
  }

  @Override
  protected void paintChildren(Graphics graphics) {
    if (!clipChildren && outline == null) {
      super.paintChildren(graphics);
      return;
    }

    Graphics2D drawing = (Graphics2D) graphics.create();

    if (clipChildren) {
      drawing.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));
    }

    super.paintChildren(drawing);

    drawing.dispose();

    if (outline != null) {
      Graphics2D border = (Graphics2D) graphics.create();

      border.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

      border.setColor(outline);

      border.draw(
          new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, arc, arc));

      border.dispose();
    }
  }
}
