package catan.framework.ui.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Shared Swing styling and icon drawing helpers for the overview panels. */
final class UiStyle {

  private static final Map<String, Color> RESOURCE_COLORS =
      Map.of(
          "LUMBER", new Color(0xE8F1DD),
          "BRICK", new Color(0xF1D3C8),
          "GRAIN", new Color(0xF8EAB6),
          "WOOL", new Color(0xF0F1F2),
          "ORE", new Color(0xE6DDF1));

  private UiStyle() {}

  /** Returns the background colour for a resource, or null if it is unknown. */
  static Color resourceColor(String resource) {
    return RESOURCE_COLORS.get(resource);
  }

  /** Applies a font style, size, and foreground colour. */
  static void styleLabel(JLabel label, Color colour, int style, float size) {
    label.setForeground(colour);
    label.setFont(label.getFont().deriveFont(style, size));
  }

  /** Creates a translated, antialiased graphics context for an icon. */
  static Graphics2D iconGraphics(Graphics graphics, int x, int y, float stroke) {
    Graphics2D drawing = (Graphics2D) graphics.create();

    drawing.translate(x, y);

    drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    drawing.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

    return drawing;
  }

  /** Creates a horizontal separator, optionally fixing its height. */
  static JPanel createSeparator(Color colour, boolean fixedHeight) {
    JPanel separator = new JPanel();

    separator.setOpaque(true);
    separator.setBackground(colour);
    separator.setPreferredSize(new Dimension(1, 1));

    if (fixedHeight) {
      separator.setMinimumSize(new Dimension(0, 1));
      separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
    }

    return separator;
  }
}
