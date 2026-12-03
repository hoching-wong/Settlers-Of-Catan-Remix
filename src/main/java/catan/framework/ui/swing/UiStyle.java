package catan.framework.ui.swing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Shared Swing styling and icon drawing helpers for the overview panels. */
final class UiStyle {

  private static final Map<String, Color> RESOURCE_COLORS =
      Map.of(
          "LUMBER", new Color(0xE8F1DD),
          "BRICK", new Color(0xF1D3C8),
          "GRAIN", new Color(0xF8EAB6),
          "WOOL", new Color(0xF0F1F2),
          "ORE", new Color(0xE6DDF1));

  private static final Color CHIP_TEXT_COLOR = new Color(0x333333);

  private UiStyle() {}

  /**
   * Creates a rounded chip in a resource's colour with its icon and some text, such as "1 Lumber"
   * in a building cost. The rules and the Build menu use the same chips.
   *
   * @param resource the resource, such as "LUMBER"
   * @param text what the chip says
   * @return the chip, named "chip-" and the resource
   */
  static JPanel createResourceChip(String resource, String text) {
    final RoundedPanel block = new RoundedPanel(9, null);
    block.setName("chip-" + resource);
    block.setLayout(new BorderLayout());
    block.setBackground(resourceColor(resource));
    block.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 8));

    JLabel label = new JLabel(text, new ResourceIcon(resource), SwingConstants.LEFT);
    styleLabel(label, CHIP_TEXT_COLOR, Font.PLAIN, 13f);
    label.setIconTextGap(4);
    block.add(label, BorderLayout.CENTER);

    return block;
  }

  /** Returns the background colour for a resource, or null if it is unknown. */
  static Color resourceColor(String resource) {
    return RESOURCE_COLORS.get(resource);
  }

  /** Applies a font style, size, and foreground colour. */
  static void styleLabel(JLabel label, Color colour, int style, float size) {
    label.setForeground(colour);
    label.setFont(label.getFont().deriveFont(style, size));
  }

  /**
   * Shows centred text in a label. Text wider than the given width wraps onto more lines, so a long
   * message is never cut off and never widens its window. Text that fits is shown as it is.
   *
   * @param label the label
   * @param text the text to show
   * @param width the widest the text may be, in pixels
   */
  static void setWrappedText(JLabel label, String text, int width) {
    if (label.getFontMetrics(label.getFont()).stringWidth(text) <= width) {
      label.setText(text);
      return;
    }

    // Swing's HTML draws one "pt" as one pixel; a "px" would come out about a third wider.
    label.setText(
        "<html><div style='text-align: center; width: "
            + width
            + "pt'>"
            + escapeHtml(text)
            + "</div></html>");
  }

  /** Stops characters in the text, such as a player's name, from being read as HTML. */
  private static String escapeHtml(String text) {
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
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
