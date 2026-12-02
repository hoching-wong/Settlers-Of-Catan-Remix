package catan.framework.ui.swing;

import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Displays player scores, resources, current turn, city, and weather. The panel is {@value
 * #DEFAULT_WIDTH} pixels wide, and wider when a player's name needs more room, so a name is never
 * cut off.
 */
public class GameStatusPanel extends JPanel implements PropertyChangeListener {
  /** The width of the panel when every name fits in it. */
  static final int DEFAULT_WIDTH = 320;

  /** The preferred height of the panel. */
  static final int DEFAULT_HEIGHT = 520;

  private static final String[] RESOURCE_NAMES = {"LUMBER", "BRICK", "GRAIN", "WOOL", "ORE"};

  /** The space inside a player card's outline, on each side. */
  private static final int CARD_BORDER = 1;

  private static final Color PANEL_COLOR = new Color(0xF7F5F0);
  private static final Color TITLE_COLOR = new Color(0x35536B);
  private static final Color TEXT_COLOR = new Color(0x333333);
  private static final Color SECONDARY_TEXT_COLOR = new Color(0x555555);
  private static final Color WEATHER_HEADING_COLOR = new Color(0x7A6F5C);
  private static final Color POINTS_COLOR = new Color(0x2E4D66);
  private static final Color BORDER_COLOR = new Color(0xE6DED0);
  private static final Color SEPARATOR_COLOR = new Color(0xDCD7CD);
  private static final Color NO_BONUS_COLOR = new Color(0xF1EEE8);
  private static final Color TROPHY_COLOR = new Color(0xB4893E);

  private static final Color[] PLAYER_HEADER_COLORS = {
    new Color(0xE7BDC8), new Color(0xC9DDF2), new Color(0xEBCFAE), new Color(0xC9DDCC)
  };

  private static final Color[] PLAYER_ACCENT_COLORS = {
    new Color(0xB45B72), new Color(0x5686B2), new Color(0xBF8342), new Color(0x568C65)
  };

  private final GameStatusViewModel viewModel;
  private final StartMenuViewModel startMenuViewModel;
  private final JLabel cityLabel = new JLabel();
  private final JLabel weatherLabel = new JLabel();
  private final JLabel weatherTitle = new JLabel("Weather");
  private final JLabel bonusLabel = new JLabel();
  private final RoundedPanel bonusBlock = new RoundedPanel(10, null);
  private final JLabel errorLabel = new JLabel();
  private final JPanel playersPanel = new PlayerListPanel();
  private final JScrollPane scrollPane = new JScrollPane(playersPanel);
  private final JPanel overviewPanel = new JPanel(new BorderLayout(0, 8));
  private final JPanel overviewCards = new JPanel(new BorderLayout(0, 8));
  private LongestRoadPanel longestRoadPanel;

  /** The width of the widest player card when it shows the Current Turn badge. */
  private int widestCardWidth;

  /** The width of the widest card's name row with the Current Turn badge, for these names. */
  private int widestHeaderWidth;

  /** The player names {@link #widestHeaderWidth} was worked out for. */
  private List<String> measuredNames = List.of();

  /**
   * Creates the game status panel and registers listeners.
   *
   * @param viewModel the game status view model
   * @param startMenuViewModel the start menu view model
   * @throws NullPointerException if either view model is null
   */
  public GameStatusPanel(GameStatusViewModel viewModel, StartMenuViewModel startMenuViewModel) {
    this.viewModel = Objects.requireNonNull(viewModel);
    this.startMenuViewModel = Objects.requireNonNull(startMenuViewModel);

    setLayout(new BorderLayout(0, 8));
    setBackground(PANEL_COLOR);
    setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

    overviewPanel.setOpaque(false);

    overviewCards.setOpaque(false);
    overviewCards.add(createWeatherPanel(), BorderLayout.NORTH);

    overviewPanel.add(createTitlePanel(), BorderLayout.NORTH);
    overviewPanel.add(overviewCards, BorderLayout.CENTER);

    JLabel playersLabel = new JLabel("Players");

    UiStyle.styleLabel(playersLabel, new Color(0x5E5547), Font.BOLD, 15f);
    playersLabel.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 0));

    overviewPanel.add(playersLabel, BorderLayout.SOUTH);

    add(overviewPanel, BorderLayout.NORTH);

    playersPanel.setLayout(new BoxLayout(playersPanel, BoxLayout.Y_AXIS));
    playersPanel.setBackground(PANEL_COLOR);

    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    scrollPane.getViewport().setBackground(PANEL_COLOR);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

    add(scrollPane, BorderLayout.CENTER);

    errorLabel.setForeground(new Color(0xB00020));

    add(errorLabel, BorderLayout.SOUTH);

    viewModel.addPropertyChangeListener(this);
    startMenuViewModel.addPropertyChangeListener(this);

    refresh();
  }

  /**
   * Adds the Longest Road panel between the weather information and player status.
   *
   * @param longestRoadPanel the panel displaying Longest Road information
   * @throws NullPointerException if longestRoadPanel is null
   */
  public void setLongestRoadPanel(LongestRoadPanel longestRoadPanel) {
    Objects.requireNonNull(longestRoadPanel, "longestRoadPanel");

    Component previousPanel =
        ((BorderLayout) overviewCards.getLayout()).getLayoutComponent(BorderLayout.CENTER);

    if (previousPanel != null) {
      overviewCards.remove(previousPanel);
    }

    overviewCards.add(longestRoadPanel, BorderLayout.CENTER);
    this.longestRoadPanel = longestRoadPanel;
    longestRoadPanel.reserveWidthFor(measuredNames);

    overviewCards.revalidate();
    overviewCards.repaint();
  }

  /**
   * Returns a width that fits every player's name and the Current Turn badge, so the panel does not
   * cut off a long name or change width when the turn passes to another player.
   *
   * @return the preferred size of the panel
   */
  @Override
  public Dimension getPreferredSize() {
    if (isPreferredSizeSet()) {
      return super.getPreferredSize();
    }

    final Insets insets = getInsets();
    int cardsWidth = widestCardWidth + scrollPane.getVerticalScrollBar().getPreferredSize().width;
    int contentWidth = Math.max(overviewPanel.getPreferredSize().width, cardsWidth);
    int width = Math.max(DEFAULT_WIDTH, contentWidth + insets.left + insets.right);

    return new Dimension(width, DEFAULT_HEIGHT);
  }

  /** Creates the game overview title. */
  private JPanel createTitlePanel() {
    final RoundedPanel panel = new RoundedPanel(12, null);

    panel.setLayout(new BorderLayout());
    panel.setBackground(TITLE_COLOR);
    panel.setBorder(BorderFactory.createEmptyBorder(9, 6, 9, 6));

    final JLabel label = new JLabel("Game Overview", SwingConstants.CENTER);

    UiStyle.styleLabel(label, Color.WHITE, Font.BOLD, 20f);

    panel.add(label, BorderLayout.CENTER);

    return panel;
  }

  /** Creates the compact city, weather, and bonus panel. */
  private JPanel createWeatherPanel() {
    final RoundedPanel panel = new RoundedPanel(12, BORDER_COLOR);

    panel.setLayout(new BorderLayout(0, 7));
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createEmptyBorder(9, 9, 9, 9));

    final JPanel top = new JPanel(new GridLayout(2, 2, 6, 4));
    top.setOpaque(false);

    final JLabel cityTitle = new JLabel("City");

    cityTitle.setIcon(new LocationIcon());

    UiStyle.styleLabel(cityTitle, WEATHER_HEADING_COLOR, Font.BOLD, 13f);
    cityTitle.setIconTextGap(5);

    UiStyle.styleLabel(weatherTitle, WEATHER_HEADING_COLOR, Font.BOLD, 13f);
    weatherTitle.setIconTextGap(5);

    UiStyle.styleLabel(cityLabel, TEXT_COLOR, Font.PLAIN, 14f);
    UiStyle.styleLabel(weatherLabel, TEXT_COLOR, Font.PLAIN, 14f);

    // Kept against the right edge of the box, however wide long player names make the panel.
    cityLabel.setHorizontalAlignment(SwingConstants.RIGHT);
    weatherLabel.setHorizontalAlignment(SwingConstants.RIGHT);

    top.add(cityTitle);
    top.add(cityLabel);
    top.add(weatherTitle);
    top.add(weatherLabel);

    panel.add(top, BorderLayout.NORTH);

    // Separates the weather information from the weather bonus.
    panel.add(UiStyle.createSeparator(SEPARATOR_COLOR, true), BorderLayout.CENTER);

    final JPanel bonusRow = new JPanel(new BorderLayout(4, 0));
    bonusRow.setOpaque(false);

    final JLabel title = new JLabel("Weather Bonus");

    UiStyle.styleLabel(title, WEATHER_HEADING_COLOR, Font.BOLD, 13f);

    bonusRow.add(title, BorderLayout.WEST);

    bonusBlock.setLayout(new BorderLayout());
    bonusBlock.setBorder(BorderFactory.createEmptyBorder(4, 3, 4, 3));

    UiStyle.styleLabel(bonusLabel, TITLE_COLOR, Font.BOLD, 14f);

    bonusLabel.setHorizontalAlignment(SwingConstants.CENTER);
    bonusLabel.setIconTextGap(3);

    bonusBlock.add(bonusLabel, BorderLayout.CENTER);
    bonusRow.add(bonusBlock, BorderLayout.EAST);

    panel.add(bonusRow, BorderLayout.SOUTH);

    return panel;
  }

  /** Updates the displayed game status. */
  private void refresh() {
    cityLabel.setText(startMenuViewModel.getCityName());

    String weather = viewModel.getWeatherText().replaceFirst("^Weather: ", "");

    if (weather.isBlank() || "None".equals(weather)) {
      weather = "Unavailable";
    }

    weatherLabel.setText(weather);
    weatherTitle.setIcon(new WeatherIcon(weather));

    updateWeatherBonus();

    errorLabel.setText(viewModel.getErrorMessage());

    // The names only change when a new game starts, so the room they need is only worked out then.
    final List<String> names = playerNames();

    if (!names.equals(measuredNames)) {
      measuredNames = names;
      widestHeaderWidth = measureWidestHeader();

      if (longestRoadPanel != null) {
        longestRoadPanel.reserveWidthFor(names);
      }
    }

    playersPanel.removeAll();
    widestCardWidth = widestHeaderWidth;

    int playerIndex = 0;

    for (GameStatusViewModel.PlayerStatus player : viewModel.getPlayers()) {
      boolean currentPlayer = player.playerName().equals(viewModel.getCurrentPlayerName());
      JPanel card = createPlayerCard(player, playerIndex, currentPlayer);

      playersPanel.add(card);
      playersPanel.add(Box.createVerticalStrut(8));

      // The rest of a card can be wider than its name row, so the shown cards are counted too.
      widestCardWidth = Math.max(widestCardWidth, card.getPreferredSize().width);

      playerIndex++;
    }

    // The scroll pane stops the cards from resizing the panel, so the panel itself is revalidated.
    revalidate();
    repaint();
  }

  /**
   * Returns how wide the widest card's name row is with the Current Turn badge, so the panel keeps
   * the same width whoever's turn it is. Only the name rows are made for this, not whole cards.
   *
   * @return the width in pixels, including the card's border, or 0 if there are no players
   */
  private int measureWidestHeader() {
    int widest = 0;
    int playerIndex = 0;

    for (GameStatusViewModel.PlayerStatus player : viewModel.getPlayers()) {
      int headerWidth = createCardHeader(player, playerIndex, true).getPreferredSize().width;
      widest = Math.max(widest, headerWidth + 2 * CARD_BORDER);
      playerIndex++;
    }

    return widest;
  }

  /**
   * Returns the names of the players in game order.
   *
   * @return the player names
   */
  private List<String> playerNames() {
    List<String> names = new ArrayList<>();

    for (GameStatusViewModel.PlayerStatus player : viewModel.getPlayers()) {
      names.add(player.playerName());
    }

    return names;
  }

  /** Updates the bonus label using the current resource colours and icons. */
  private void updateWeatherBonus() {
    String bonus = viewModel.getBonusText().replaceFirst("^Bonus: ", "");

    if (bonus.isBlank() || "None".equals(bonus)) {
      bonusLabel.setText("No Bonus");
      bonusLabel.setForeground(SECONDARY_TEXT_COLOR);
      bonusLabel.setIcon(null);

      bonusBlock.setBackground(NO_BONUS_COLOR);
    } else {
      String resource = bonus.split("\\s+", 2)[0].toUpperCase(Locale.ROOT);

      bonusLabel.setText(bonus.replace(" x", " ×"));
      bonusLabel.setForeground(TITLE_COLOR);

      final Color resourceColor = UiStyle.resourceColor(resource);

      if (resourceColor != null) {
        bonusBlock.setBackground(resourceColor);
        bonusLabel.setIcon(new ResourceIcon(resource));
      } else {
        bonusBlock.setBackground(NO_BONUS_COLOR);
        bonusLabel.setIcon(null);
      }
    }

    bonusBlock.revalidate();
    bonusBlock.repaint();
  }

  /**
   * Creates a rounded player card with a coloured accent strip.
   *
   * @param player the player's status
   * @param playerIndex the player's index
   * @param currentPlayer whether it is this player's turn, which adds the Current Turn badge
   * @return the player card
   */
  private JPanel createPlayerCard(
      GameStatusViewModel.PlayerStatus player, int playerIndex, boolean currentPlayer) {
    final Color headerColor = PLAYER_HEADER_COLORS[playerIndex];
    final Color accentColor = PLAYER_ACCENT_COLORS[playerIndex];

    Color outlineColor = BORDER_COLOR;
    if (currentPlayer) {
      outlineColor = accentColor;
    }

    final RoundedPanel card = new RoundedPanel(14, outlineColor);

    card.setName("player-card-" + player.playerName());
    card.setBackground(Color.WHITE);
    card.setLayout(new BorderLayout());
    card.setBorder(
        BorderFactory.createEmptyBorder(CARD_BORDER, CARD_BORDER, CARD_BORDER, CARD_BORDER));

    // A thin coloured strip identifies each player.
    final JPanel colourStrip = new JPanel();

    colourStrip.setBackground(headerColor);
    colourStrip.setPreferredSize(new Dimension(0, 5));

    final JPanel header = createCardHeader(player, playerIndex, currentPlayer);

    final JPanel headerSection = new JPanel(new BorderLayout());

    headerSection.setOpaque(false);
    headerSection.add(colourStrip, BorderLayout.NORTH);
    headerSection.add(header, BorderLayout.CENTER);

    card.add(headerSection, BorderLayout.NORTH);

    final JPanel details = new JPanel(new BorderLayout(0, 10));

    details.setOpaque(false);
    details.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

    // Victory Points remains on a white background.
    final JPanel pointsPanel = new JPanel(new BorderLayout(4, 0));

    pointsPanel.setOpaque(false);

    final JLabel pointsLabel = new JLabel("Victory Points");

    UiStyle.styleLabel(pointsLabel, new Color(0x4A4A4A), Font.BOLD, 14f);

    pointsLabel.setIcon(new TrophyIcon(20, TROPHY_COLOR, 1.4f));
    pointsLabel.setIconTextGap(7);

    final JLabel pointsValue = new JLabel(String.valueOf(player.victoryPoints()));

    pointsValue.setName("victory-points-value");

    UiStyle.styleLabel(pointsValue, POINTS_COLOR, Font.BOLD, 20f);

    pointsPanel.add(pointsLabel, BorderLayout.WEST);
    pointsPanel.add(pointsValue, BorderLayout.EAST);

    // Separates the victory points from the resource blocks.
    final JPanel pointsSection = new JPanel(new BorderLayout(0, 3));

    pointsSection.setOpaque(false);
    pointsSection.add(pointsPanel, BorderLayout.NORTH);
    pointsSection.add(UiStyle.createSeparator(SEPARATOR_COLOR, true), BorderLayout.SOUTH);

    details.add(pointsSection, BorderLayout.NORTH);

    // Displays the five resources in two columns.
    final JPanel resourcePanel = new JPanel(new GridLayout(0, 2, 5, 5));

    resourcePanel.setOpaque(false);

    for (String resource : RESOURCE_NAMES) {
      int count = player.resources().getOrDefault(resource, 0);

      resourcePanel.add(createResourceBlock(resource, count));
    }

    details.add(resourcePanel, BorderLayout.CENTER);

    card.add(details, BorderLayout.CENTER);

    card.setAlignmentX(LEFT_ALIGNMENT);
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));

    return card;
  }

  /**
   * Creates the top row of a player card: the player's name, and the Current Turn badge if it is
   * their turn.
   *
   * @param player the player's status
   * @param playerIndex the player's index
   * @param currentPlayer whether to add the Current Turn badge
   * @return the name row
   */
  private static JPanel createCardHeader(
      GameStatusViewModel.PlayerStatus player, int playerIndex, boolean currentPlayer) {
    // The player name and current turn label use a white background.
    final JPanel header = new JPanel(new BorderLayout(5, 0));

    header.setOpaque(false);
    header.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

    final JLabel nameLabel = new JLabel(player.playerName());

    UiStyle.styleLabel(nameLabel, TEXT_COLOR, Font.BOLD, 16f);

    nameLabel.setIcon(new DotIcon(PLAYER_ACCENT_COLORS[playerIndex]));
    nameLabel.setIconTextGap(7);
    nameLabel.setToolTipText(player.playerName());

    header.add(nameLabel, BorderLayout.CENTER);

    if (currentPlayer) {
      final RoundedPanel turnBlock = new RoundedPanel(18, null);

      turnBlock.setBackground(TITLE_COLOR);
      turnBlock.setLayout(new BorderLayout());
      turnBlock.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

      final JLabel turnLabel = new JLabel("Current Turn");

      UiStyle.styleLabel(turnLabel, Color.WHITE, Font.BOLD, 11f);

      turnBlock.add(turnLabel, BorderLayout.CENTER);
      header.add(turnBlock, BorderLayout.EAST);
    }

    return header;
  }

  /**
   * Creates a resource block with a left-aligned name and a right-aligned count.
   *
   * @param resource the resource name
   * @param count the resource count
   * @return the resource block
   */
  private JPanel createResourceBlock(String resource, int count) {
    final RoundedPanel block = new RoundedPanel(9, null);

    block.setName("resource-" + resource);
    block.setBackground(UiStyle.resourceColor(resource));
    block.setLayout(new BorderLayout(2, 0));
    block.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));

    String displayName = resource.substring(0, 1) + resource.substring(1).toLowerCase(Locale.ROOT);

    final JLabel label = new JLabel(displayName);

    UiStyle.styleLabel(label, TEXT_COLOR, Font.PLAIN, 13f);

    label.setIcon(new ResourceIcon(resource));
    label.setIconTextGap(3);

    final JLabel countLabel = new JLabel(String.valueOf(count));

    countLabel.setName("resource-count");

    UiStyle.styleLabel(countLabel, TEXT_COLOR, Font.BOLD, 14f);

    block.add(label, BorderLayout.CENTER);
    block.add(countLabel, BorderLayout.EAST);

    block.setToolTipText(displayName + ": " + count);

    return block;
  }

  /**
   * Holds the player cards. The cards always take the width of the scroll pane, so nothing is drawn
   * past its edge.
   */
  private static final class PlayerListPanel extends JPanel implements Scrollable {
    private static final int SCROLL_UNIT = 16;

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

  /** A small coloured marker identifying a player. */
  private static class DotIcon implements Icon {
    private static final int ICON_SIZE = 10;

    private final Color colour;

    DotIcon(Color colour) {
      this.colour = colour;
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
      final Graphics2D drawing = (Graphics2D) graphics.create();

      drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

      drawing.setColor(colour);
      drawing.fillOval(x, y, getIconWidth(), getIconHeight());

      drawing.dispose();
    }
  }

  /** An icon representing the selected city. */
  private static class LocationIcon implements Icon {
    private static final int ICON_SIZE = 22;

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
      final Graphics2D drawing = UiStyle.iconGraphics(graphics, x, y, 1.6f);

      drawing.scale(22.0 / 18.0, 22.0 / 18.0);
      drawing.setColor(TITLE_COLOR);

      final Path2D pin = new Path2D.Double();

      pin.moveTo(9, 16);
      pin.curveTo(6, 12, 3, 10, 3, 6.8);
      pin.curveTo(3, 3.6, 5.7, 1.5, 9, 1.5);
      pin.curveTo(12.3, 1.5, 15, 3.6, 15, 6.8);
      pin.curveTo(15, 10, 12, 12, 9, 16);
      pin.closePath();

      drawing.draw(pin);
      drawing.drawOval(7, 5, 4, 4);

      drawing.dispose();
    }
  }

  /** An icon representing the current weather condition. */
  private static class WeatherIcon implements Icon {
    private static final int ICON_SIZE = 22;
    private static final int DRAWING_SIZE = 32;

    private final String weather;

    WeatherIcon(String weather) {
      this.weather = weather;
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
      final Graphics2D drawing = UiStyle.iconGraphics(graphics, x, y, 2f);

      double scale = (double) ICON_SIZE / DRAWING_SIZE;

      drawing.scale(scale, scale);

      switch (weather) {
        case "Sunny" -> drawSun(drawing);

        case "Cloudy" -> {
          drawing.setColor(new Color(0x8594A5));
          drawing.translate(0, 4);
          drawCloud(drawing);
        }

        case "Rainy" -> {
          drawing.setColor(new Color(0x528BC0));

          drawCloud(drawing);

          drawing.drawLine(9, 23, 9, 28);
          drawing.drawLine(16, 25, 16, 30);
          drawing.drawLine(23, 23, 23, 28);
        }

        case "Snowy" -> drawSnow(drawing);

        case "Stormy" -> {
          drawing.setColor(new Color(0x79649E));

          drawCloud(drawing);

          final Path2D lightning = new Path2D.Double();

          lightning.moveTo(17, 17);
          lightning.lineTo(12, 24);
          lightning.lineTo(18, 24);
          lightning.lineTo(14, 30);

          drawing.draw(lightning);
        }

        case "Fog" -> {
          drawing.setColor(new Color(0x8B9DA9));

          drawCloud(drawing);

          drawing.drawLine(4, 24, 28, 24);
          drawing.drawLine(8, 28, 24, 28);
        }

        default -> {
          drawing.setColor(new Color(0x96958D));
          drawing.translate(0, 4);

          drawCloud(drawing);

          drawing.drawLine(3, 0, 29, 26);
        }
      }

      drawing.dispose();
    }

    /** Draws the sun and its rays. */
    private static void drawSun(Graphics2D drawing) {
      drawing.setColor(new Color(0xDDA329));

      drawing.drawOval(10, 10, 12, 12);

      for (int index = 0; index < 8; index++) {
        double angle = index * Math.PI / 4;

        int startX = (int) Math.round(16 + 10 * Math.cos(angle));
        int startY = (int) Math.round(16 + 10 * Math.sin(angle));

        int endX = (int) Math.round(16 + 14 * Math.cos(angle));
        int endY = (int) Math.round(16 + 14 * Math.sin(angle));

        drawing.drawLine(startX, startY, endX, endY);
      }
    }

    /** Draws the outline of a cloud. */
    private static void drawCloud(Graphics2D drawing) {
      final Path2D cloud = new Path2D.Double();

      cloud.moveTo(9, 20);

      cloud.curveTo(1, 20, 1, 10, 8, 9);
      cloud.curveTo(9, 1, 21, 1, 23, 10);
      cloud.curveTo(32, 9, 33, 20, 25, 20);

      cloud.closePath();

      drawing.draw(cloud);
    }

    /** Draws a snowflake. */
    private static void drawSnow(Graphics2D drawing) {
      drawing.setColor(new Color(0x7CAACB));

      for (int index = 0; index < 6; index++) {
        Graphics2D branch = (Graphics2D) drawing.create();

        branch.translate(16, 16);
        branch.rotate(index * Math.PI / 3);

        branch.drawLine(0, 0, 0, -13);
        branch.drawLine(0, -8, -4, -12);
        branch.drawLine(0, -8, 4, -12);

        branch.dispose();
      }
    }
  }

  /**
   * Refreshes the panel when a relevant view model property changes.
   *
   * @param event the property change notification
   */
  @Override
  public void propertyChange(PropertyChangeEvent event) {
    String property = event.getPropertyName();
    boolean statusChanged =
        event.getSource() == viewModel
            && (GameStatusViewModel.STATUS.equals(property)
                || GameStatusViewModel.ERROR.equals(property));
    boolean cityChanged =
        event.getSource() == startMenuViewModel && StartMenuViewModel.SUMMARY.equals(property);

    if (!statusChanged && !cityChanged) {
      return;
    }

    if (SwingUtilities.isEventDispatchThread()) {
      refresh();
    } else {
      SwingUtilities.invokeLater(this::refresh);
    }
  }
}
