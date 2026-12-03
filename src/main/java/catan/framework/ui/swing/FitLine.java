package catan.framework.ui.swing;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * A line of labels that stays inside its width and always takes the same height, so nothing under
 * it moves when its words change. It has room for a set number of rows, or for as many rows as the
 * longest text it can show needs at its width (see {@link #reserveRoomFor(List, Set)}). The labels
 * wrap onto the next row between labels while there are rows left; only if they still do not fit
 * does every label's font shrink by the same amount, down to {@link #SMALLEST_SCALE} of its size. A
 * row can also be started on purpose with {@link #startNewRow()}.
 */
final class FitLine extends JPanel {

  /** The smallest the font may shrink to, as a share of its normal size. */
  static final float SMALLEST_SCALE = 0.3f;

  private static final float SCALE_STEP = 0.02f;

  private final int rows;
  private final Map<JLabel, Float> normalSizes = new LinkedHashMap<>();
  private final Set<JLabel> rowStarts = new HashSet<>();
  private boolean newRowNext;
  private int smallestRowHeight;
  private List<JLabel> longestText = List.of();
  private Set<JLabel> longestTextRowStarts = Set.of();
  private float scale = 1f;
  private int laidOutHeight = -1;

  /**
   * Creates an empty line.
   *
   * @param rows how many rows it has room for
   */
  FitLine(int rows) {
    super(null);
    if (rows < 1) {
      throw new IllegalArgumentException("rows must be at least 1");
    }
    this.rows = rows;
    setOpaque(false);
    setAlignmentX(LEFT_ALIGNMENT);
  }

  /**
   * Adds a label at the end of the line.
   *
   * @param label the label
   * @param style the font style, such as {@link Font#BOLD}
   * @param size the font size when there is room for it
   */
  void addPart(JLabel label, int style, float size) {
    label.setFont(label.getFont().deriveFont(style, size * scale));
    if (newRowNext && !normalSizes.isEmpty()) {
      rowStarts.add(label);
    }
    newRowNext = false;
    normalSizes.put(label, size);
    add(label);
    revalidate();
    repaint();
  }

  /**
   * Removes every label from the given position onwards.
   *
   * @param from the position of the first label to remove
   */
  void removePartsFrom(int from) {
    List<JLabel> labels = new ArrayList<>(normalSizes.keySet());
    for (int i = from; i < labels.size(); i++) {
      normalSizes.remove(labels.get(i));
      rowStarts.remove(labels.get(i));
      remove(labels.get(i));
    }
    newRowNext = false;
    revalidate();
    repaint();
  }

  /** Puts the next label added at the start of a new row, even if there is room for it. */
  void startNewRow() {
    newRowNext = true;
  }

  /**
   * Makes every row at least this tall, for something that is not always on the line, such as an
   * icon, so the line does not grow when it shows up.
   *
   * @param height the height in pixels
   */
  void reserveRowHeight(int height) {
    smallestRowHeight = height;
    revalidate();
  }

  /**
   * Keeps room for the longest text the line will show, so it fits at full size and the line does
   * not grow when it shows up. The labels are only measured, not shown, with the fonts they have.
   *
   * @param labels the longest text, as labels in order
   * @param rowStarts the labels among them that start a new row
   */
  void reserveRoomFor(List<JLabel> labels, Set<JLabel> rowStarts) {
    longestText = List.copyOf(labels);
    longestTextRowStarts = Set.copyOf(rowStarts);
    revalidate();
  }

  /** Returns how much the fonts are shrunk: 1 at their normal size. */
  float getScale() {
    return scale;
  }

  @Override
  public Dimension getPreferredSize() {
    Insets insets = getInsets();
    int width = availableWidth();
    int natural = widestRow(1f);
    int preferredWidth = width > 0 ? Math.min(natural, width) : natural;
    return new Dimension(
        preferredWidth + insets.left + insets.right,
        rowsAt(width) * rowHeight() + insets.top + insets.bottom);
  }

  @Override
  public Dimension getMaximumSize() {
    return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
  }

  @Override
  public Dimension getMinimumSize() {
    return new Dimension(0, getPreferredSize().height);
  }

  @Override
  public void doLayout() {
    Insets insets = getInsets();
    int width = getWidth() - insets.left - insets.right;
    scale = scaleFor(width);
    for (Map.Entry<JLabel, Float> part : normalSizes.entrySet()) {
      Font font = part.getKey().getFont();
      float size = part.getValue() * scale;
      if (font.getSize2D() != size) {
        part.getKey().setFont(font.deriveFont(size));
      }
    }

    int x = 0;
    int y = 0;
    int rowHeight = 0;
    for (JLabel label : normalSizes.keySet()) {
      Dimension size = label.getPreferredSize();
      if (x > 0 && breaksBefore(label, size.width, x, width)) {
        x = 0;
        y += rowHeight;
        rowHeight = 0;
      }
      label.setBounds(insets.left + x, insets.top + y, size.width, size.height);
      x += size.width;
      rowHeight = Math.max(rowHeight, size.height);
    }

    // The room kept for the longest text depends on the width, which is only known now.
    int height = getPreferredSize().height;
    if (laidOutHeight != height) {
      laidOutHeight = height;
      if (getHeight() != height) {
        SwingUtilities.invokeLater(this::revalidate);
      }
    }
  }

  /** How many rows the line has room for at this width. */
  private int rowsAt(int width) {
    if (longestText.isEmpty() || width <= 0) {
      return rows;
    }
    int needed = rowsUsed(longestText, longestTextRowStarts, width, FitLine::ownWidth);
    // Too narrow for even one of its words: the rows set aside are kept and the words shrink.
    return needed == Integer.MAX_VALUE ? rows : Math.max(rows, needed);
  }

  /**
   * How many rows these labels take when wrapped to the width, or a number too big to fit if one of
   * them is wider than the whole width.
   */
  private static int rowsUsed(
      List<JLabel> labels, Set<JLabel> rowStarts, int width, ToIntFunction<JLabel> widthOf) {
    int used = 1;
    int x = 0;
    for (JLabel label : labels) {
      int partWidth = widthOf.applyAsInt(label);
      if (partWidth > width) {
        return Integer.MAX_VALUE;
      }
      if (x > 0 && (rowStarts.contains(label) || x + partWidth > width)) {
        used++;
        x = 0;
      }
      x += partWidth;
    }
    return used;
  }

  /** The height of one row at full size: the tallest label, or the reserved height if taller. */
  private int rowHeight() {
    int height = smallestRowHeight;
    for (JLabel label : normalSizes.keySet()) {
      height = Math.max(height, partHeight(label, 1f));
    }
    for (JLabel label : longestText) {
      height = Math.max(height, heightOf(label, label.getFontMetrics(label.getFont())));
    }
    return height;
  }

  /** The width the line may use: its own, or its parent's before it has been laid out. */
  private int availableWidth() {
    Insets insets = getInsets();
    if (getWidth() > 0) {
      return getWidth() - insets.left - insets.right;
    }
    if (getParent() != null && getParent().getWidth() > 0) {
      Insets parentInsets = getParent().getInsets();
      return getParent().getWidth()
          - parentInsets.left
          - parentInsets.right
          - insets.left
          - insets.right;
    }
    return 0;
  }

  /** The largest scale at which the labels fit in the rows there are. */
  private float scaleFor(int width) {
    if (width <= 0) {
      return 1f;
    }
    float fit = 1f;
    while (fit > SMALLEST_SCALE && !fits(width, fit)) {
      fit = Math.max(SMALLEST_SCALE, fit - SCALE_STEP);
    }
    return fit;
  }

  /** Whether every label fits across the width and they all fit in the rows there are. */
  private boolean fits(int width, float fit) {
    List<JLabel> labels = new ArrayList<>(normalSizes.keySet());
    return rowsUsed(labels, rowStarts, width, label -> partWidth(label, fit)) <= rowsAt(width);
  }

  /** Whether a label starts a new row: one asked for, or because it would run past the width. */
  private boolean breaksBefore(JLabel label, int labelWidth, int x, int width) {
    return rowStarts.contains(label) || (width > 0 && x + labelWidth > width);
  }

  /** The width of the widest row asked for, with nothing wrapped. */
  private int widestRow(float fit) {
    int widest = 0;
    int row = 0;
    for (JLabel label : normalSizes.keySet()) {
      if (rowStarts.contains(label)) {
        row = 0;
      }
      row += partWidth(label, fit);
      widest = Math.max(widest, row);
    }
    return widest;
  }

  /** How wide a label would be with its font at this scale. */
  private int partWidth(JLabel label, float fit) {
    return widthOf(label, metricsAt(label, fit));
  }

  /** How wide a label is with the font it has. */
  private static int ownWidth(JLabel label) {
    return widthOf(label, label.getFontMetrics(label.getFont()));
  }

  private static int widthOf(JLabel label, FontMetrics metrics) {
    int width = metrics.stringWidth(label.getText());
    Icon icon = label.getIcon();
    if (icon != null) {
      width += icon.getIconWidth() + label.getIconTextGap();
    }
    Insets insets = label.getInsets();
    return width + insets.left + insets.right;
  }

  /** How tall a label would be with its font at this scale. */
  private int partHeight(JLabel label, float fit) {
    return heightOf(label, metricsAt(label, fit));
  }

  private static int heightOf(JLabel label, FontMetrics metrics) {
    int height = metrics.getHeight();
    Icon icon = label.getIcon();
    if (icon != null) {
      height = Math.max(height, icon.getIconHeight());
    }
    Insets insets = label.getInsets();
    return height + insets.top + insets.bottom;
  }

  private FontMetrics metricsAt(JLabel label, float fit) {
    return label.getFontMetrics(label.getFont().deriveFont(normalSizes.get(label) * fit));
  }
}
