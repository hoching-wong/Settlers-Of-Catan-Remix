package catan.framework.ui.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Shared Swing styling and icon drawing helpers for the overview panels. */
final class UiStyle {

  private UiStyle() {}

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
