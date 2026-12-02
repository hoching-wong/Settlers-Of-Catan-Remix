package catan.framework.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.text.DefaultCaret;

/**
 * Shows the game rules as a column of cards, in the same style as the game overview: one white card
 * per section with a bold heading, plain sentences, numbered steps, and bulleted lists of
 * coloured resource chips.
 */
final class RulesPanel extends JPanel {

  /** The width of each card. The rules window cannot be resized, so text wraps to this width. */
  static final int CARD_WIDTH = 560;

  /** How tall the scrolling part of the window is. */
  static final int VISIBLE_HEIGHT = 460;

  private static final Color PANEL_COLOR = new Color(0xF7F5F0);
  private static final Color TITLE_COLOR = new Color(0x35536B);
  private static final Color TEXT_COLOR = new Color(0x333333);
  private static final Color BORDER_COLOR = new Color(0xE6DED0);
  private static final Color SEPARATOR_COLOR = new Color(0xDCD7CD);

  private static final int CARD_PADDING = 12;
  private static final int MARKER_WIDTH = 20;
  private static final int MARKER_GAP = 4;
  private static final int CARD_GAP = 10;
  private static final int CHIP_GAP = 6;
  private static final int SCROLL_UNIT = 16;

  private static final int TEXT_WIDTH = CARD_WIDTH - 2 * CARD_PADDING;
  private static final int MARKED_TEXT_WIDTH = TEXT_WIDTH - MARKER_WIDTH - MARKER_GAP;

  /**
   * Creates the panel.
   *
   * @param title the heading at the top, such as "Game Rules"
   * @param sections the rules to show, one card each
   */
  RulesPanel(String title, List<RulesContent.Section> sections) {
    Objects.requireNonNull(title, "title");
    Objects.requireNonNull(sections, "sections");

    setLayout(new BorderLayout());
    setBackground(PANEL_COLOR);

    JLabel heading = new JLabel(title, SwingConstants.CENTER);
    heading.setName("rulesTitle");
    UiStyle.styleLabel(heading, TITLE_COLOR, Font.BOLD, 22f);
    heading.setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));
    add(heading, BorderLayout.NORTH);

    final JPanel cards = new CardColumn();
    cards.setName("rulesCards");
    cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
    cards.setBackground(PANEL_COLOR);
    cards.setBorder(BorderFactory.createEmptyBorder(0, CARD_PADDING, CARD_PADDING, CARD_PADDING));

    for (RulesContent.Section section : sections) {
      if (cards.getComponentCount() > 0) {
        cards.add(Box.createVerticalStrut(CARD_GAP));
      }
      cards.add(createCard(section));
    }

    final JScrollPane scroll = new JScrollPane(cards);
    scroll.setName("rulesScroll");
    scroll.setBorder(BorderFactory.createEmptyBorder());
    scroll.getViewport().setBackground(PANEL_COLOR);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    scroll.setPreferredSize(
        new Dimension(
            CARD_WIDTH + 2 * CARD_PADDING + scroll.getVerticalScrollBar().getPreferredSize().width,
            VISIBLE_HEIGHT));
    add(scroll, BorderLayout.CENTER);
  }

  /** Creates the card for one section: its bold heading, a line, then its rules. */
  private static JPanel createCard(RulesContent.Section section) {
    final RoundedPanel card = new RoundedPanel(12, BORDER_COLOR);
    card.setName("rules-section-" + section.title());
    card.setBackground(Color.WHITE);
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBorder(
        BorderFactory.createEmptyBorder(10, CARD_PADDING, CARD_PADDING, CARD_PADDING));

    JLabel title = new JLabel(section.title());
    UiStyle.styleLabel(title, TITLE_COLOR, Font.BOLD, 16f);
    addRow(card, title);

    card.add(Box.createVerticalStrut(6));
    addRow(card, UiStyle.createSeparator(SEPARATOR_COLOR, true));

    for (int i = 0; i < section.rules().size(); i++) {
      card.add(Box.createVerticalStrut(8));

      RulesContent.Rule rule = section.rules().get(i);

      // Steps are numbered and lists are bulleted; a sentence is shown as plain text.
      if (section.numbered()) {
        addRow(card, withMarker((i + 1) + ".", wrappedText(rule.text(), MARKED_TEXT_WIDTH), 0));
      } else if (rule.isListItem()) {
        JPanel item = createListItem(rule, MARKED_TEXT_WIDTH);
        int firstLineHeight =
            ((BorderLayout) item.getLayout())
                .getLayoutComponent(BorderLayout.NORTH)
                .getPreferredSize()
                .height;
        addRow(card, withMarker("•", item, firstLineHeight));
      } else {
        addRow(card, wrappedText(rule.text(), TEXT_WIDTH));
      }
    }

    card.setAlignmentX(LEFT_ALIGNMENT);
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));

    return card;
  }

  /** Adds a row to a card, lined up on the left. */
  private static void addRow(JPanel card, JComponent row) {
    row.setAlignmentX(LEFT_ALIGNMENT);
    card.add(row);
  }

  /**
   * Puts a bullet or step number in front of a rule, with the rule lined up beside it.
   *
   * @param marker the bullet or number
   * @param content the rule
   * @param firstLineHeight the height of the rule's first line, to centre the marker on it, or 0
   *     to line it up with the top
   */
  private static JPanel withMarker(String marker, JComponent content, int firstLineHeight) {
    final JPanel row = new JPanel(new BorderLayout(MARKER_GAP, 0));
    row.setOpaque(false);

    JLabel markerLabel = new JLabel(marker, SwingConstants.RIGHT);
    UiStyle.styleLabel(markerLabel, TITLE_COLOR, Font.BOLD, 13f);
    markerLabel.setVerticalAlignment(SwingConstants.TOP);
    int markerHeight = markerLabel.getPreferredSize().height;
    int topGap = Math.max(0, (firstLineHeight - markerHeight) / 2);
    markerLabel.setBorder(BorderFactory.createEmptyBorder(topGap, 0, 0, 0));
    markerLabel.setPreferredSize(new Dimension(MARKER_WIDTH, markerHeight + topGap));

    row.add(markerLabel, BorderLayout.WEST);
    row.add(content, BorderLayout.CENTER);

    return row;
  }

  /**
   * One item of a list: its bold label, such as "Road:", and its resource chips on one line, with
   * any explanation below.
   */
  private static JPanel createListItem(RulesContent.Rule rule, int width) {
    final JPanel item = new JPanel(new BorderLayout(0, 4));
    item.setOpaque(false);

    // No gap before the first part, so it lines up with the explanation below it.
    final JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    line.setOpaque(false);
    int lineWidth = 0;

    if (rule.hasLabel()) {
      JLabel label = new JLabel(rule.label() + ":");
      UiStyle.styleLabel(label, TEXT_COLOR, Font.BOLD, 14f);
      line.add(label);
      lineWidth = label.getPreferredSize().width;
    }

    for (RulesContent.Chip chip : rule.chips()) {
      if (line.getComponentCount() > 0) {
        line.add(Box.createHorizontalStrut(CHIP_GAP));
      }
      line.add(createChip(chip));
    }

    if (!rule.text().isEmpty()) {
      JLabel inline = styledText(rule.text());
      boolean fitsOnTheLine =
          rule.chips().isEmpty() && lineWidth + CHIP_GAP + inline.getPreferredSize().width <= width;

      // A short note such as "No bonus." goes beside the label; anything longer wraps below it.
      if (fitsOnTheLine) {
        line.add(Box.createHorizontalStrut(CHIP_GAP));
        line.add(inline);
      } else {
        item.add(wrappedText(rule.text(), width), BorderLayout.CENTER);
      }
    }

    item.add(line, BorderLayout.NORTH);

    return item;
  }

  /** A rounded chip in the resource's colour with its icon, such as "1 Lumber". */
  private static JPanel createChip(RulesContent.Chip chip) {
    final RoundedPanel block = new RoundedPanel(9, null);
    block.setName("chip-" + chip.resource());
    block.setLayout(new BorderLayout());
    block.setBackground(UiStyle.resourceColor(chip.resource()));
    block.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 8));

    JLabel text = new JLabel(chip.text(), new ResourceIcon(chip.resource()), SwingConstants.LEFT);
    UiStyle.styleLabel(text, TEXT_COLOR, Font.PLAIN, 13f);
    text.setIconTextGap(4);
    block.add(text, BorderLayout.CENTER);

    return block;
  }

  /** A one-line label in the body text style. */
  private static JLabel styledText(String text) {
    JLabel label = new JLabel(text);
    UiStyle.styleLabel(label, TEXT_COLOR, Font.PLAIN, 13f);
    return label;
  }

  /**
   * Text that wraps onto as many lines as it needs at the given width. It cannot be edited or
   * selected.
   */
  private static JTextArea wrappedText(String text, int width) {
    final JTextArea area = new JTextArea();
    // Set before the text, so placing the text cursor never scrolls the window down on opening.
    area.setCaret(new StillCaret());
    area.setText(text);
    area.setName("rule-text");
    area.setFont(UIManager.getFont("Label.font").deriveFont(Font.PLAIN, 13f));
    area.setForeground(TEXT_COLOR);
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    area.setEditable(false);
    area.setFocusable(false);
    area.setHighlighter(null);
    area.setOpaque(false);
    area.setBorder(BorderFactory.createEmptyBorder());

    // Giving the width first makes the text area work out how many lines it wraps onto.
    area.setSize(width, Short.MAX_VALUE);
    area.setPreferredSize(new Dimension(width, area.getPreferredSize().height));

    return area;
  }

  /**
   * A text cursor that never scrolls to itself. The rules are only for reading, and the cursors of
   * all the rules would otherwise scroll the window down to the last rule when it opens.
   */
  private static final class StillCaret extends DefaultCaret {
    @Override
    protected void adjustVisibility(Rectangle cursor) {
      // Stays where it is.
    }
  }

  /** Holds the cards. They always take the scroll pane's width, so nothing is cut off. */
  private static final class CardColumn extends JPanel implements Scrollable {

    @Override
    public Dimension getPreferredScrollableViewportSize() {
      return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
      return SCROLL_UNIT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
      return orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
      return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
      return false;
    }
  }
}
