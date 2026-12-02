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

/**
 * Shows the game rules as a column of cards, in the same style as the game overview: one white card
 * per section with a bold heading, bullet points or numbered steps, and coloured resource chips.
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
      String marker = section.numbered() ? (i + 1) + "." : "•";

      addRow(card, rule.hasLabel() ? createLabelledRule(rule) : createPlainRule(marker, rule));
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

  /** A bullet point or numbered step: the marker, then the text wrapped beside it. */
  private static JPanel createPlainRule(String marker, RulesContent.Rule rule) {
    final JPanel row = new JPanel(new BorderLayout(MARKER_GAP, 0));
    row.setOpaque(false);

    JLabel markerLabel = new JLabel(marker, SwingConstants.RIGHT);
    UiStyle.styleLabel(markerLabel, TITLE_COLOR, Font.BOLD, 13f);
    markerLabel.setVerticalAlignment(SwingConstants.TOP);
    markerLabel.setPreferredSize(
        new Dimension(MARKER_WIDTH, markerLabel.getPreferredSize().height));

    row.add(markerLabel, BorderLayout.WEST);
    row.add(wrappedText(rule.text(), TEXT_WIDTH - MARKER_WIDTH - MARKER_GAP), BorderLayout.CENTER);

    return row;
  }

  /** A rule with a bold label and resource chips on one line, and its explanation below. */
  private static JPanel createLabelledRule(RulesContent.Rule rule) {
    final JPanel row = new JPanel(new BorderLayout(0, 4));
    row.setOpaque(false);

    // No gap before the label, so it lines up with the explanation below it.
    final JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    line.setOpaque(false);

    JLabel label = new JLabel(rule.label());
    UiStyle.styleLabel(label, TEXT_COLOR, Font.BOLD, 14f);
    line.add(label);

    for (RulesContent.Chip chip : rule.chips()) {
      line.add(Box.createHorizontalStrut(CHIP_GAP));
      line.add(createChip(chip));
    }

    if (!rule.text().isEmpty()) {
      JLabel inline = styledText(rule.text());
      boolean fitsOnTheLine =
          rule.chips().isEmpty()
              && label.getPreferredSize().width + CHIP_GAP + inline.getPreferredSize().width
                  <= TEXT_WIDTH;

      // A short note such as "No bonus." goes beside the label; anything longer wraps below it.
      if (fitsOnTheLine) {
        line.add(Box.createHorizontalStrut(CHIP_GAP));
        line.add(inline);
      } else {
        row.add(wrappedText(rule.text(), TEXT_WIDTH), BorderLayout.CENTER);
      }
    }

    row.add(line, BorderLayout.NORTH);

    return row;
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
    final JTextArea area = new JTextArea(text);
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
