package catan.framework.ui.swing;

import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * The Rolled Dice menu: die 1 on the left and die 2 on the right, the total rolled below them, and
 * then every player, in the same order as the player panel, with the resources they received. A
 * player who received nothing has nothing after their name. Everything after the labels is blank
 * until the dice are rolled, and again once the turn ends.
 */
public class RolledDicePanel extends JPanel implements PropertyChangeListener {

  /** The window title, also shown as the heading at the top. */
  public static final String TITLE = "Rolled Dice";

  /** The start of the line with the total. */
  static final String TOTAL_TEXT = "Total value rolled: ";

  private static final List<String> RESOURCES = List.of("LUMBER", "BRICK", "GRAIN", "WOOL", "ORE");

  private static final Color PANEL_COLOR = new Color(0xF7F5F0);
  private static final Color TITLE_COLOR = new Color(0x35536B);
  private static final Color HEADING_COLOR = new Color(0x7A6F5C);
  private static final Color TEXT_COLOR = new Color(0x333333);
  private static final Color BORDER_COLOR = new Color(0xE6DED0);
  private static final Color SEPARATOR_COLOR = new Color(0xDCD7CD);

  /** Wide enough for a player's name and a few resources, so the menu rarely changes width. */
  private static final int MIN_WIDTH = 440;

  private static final int CHIP_GAP = 6;

  private final RolledDiceViewModel viewModel;
  private final GameStatusViewModel players;

  private final JLabel dieOneValue = dieValueLabel("dieOneValue");
  private final JLabel dieTwoValue = dieValueLabel("dieTwoValue");
  private final DieFaceIcon dieOneFace = new DieFaceIcon();
  private final DieFaceIcon dieTwoFace = new DieFaceIcon();
  private final JLabel totalLabel = new JLabel(TOTAL_TEXT, SwingConstants.CENTER);
  private final JPanel playersCard = new RoundedPanel(12, BORDER_COLOR);

  /**
   * Creates the menu and listens to the roll and to the players.
   *
   * @param viewModel the last roll
   * @param players the players, in the order the player panel shows them
   */
  public RolledDicePanel(RolledDiceViewModel viewModel, GameStatusViewModel players) {
    this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    this.players = Objects.requireNonNull(players, "players");

    setLayout(new BorderLayout(0, 12));
    setBackground(PANEL_COLOR);
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    JLabel title = new JLabel(TITLE, SwingConstants.CENTER);
    title.setName("rolledDiceTitle");
    UiStyle.styleLabel(title, TITLE_COLOR, Font.BOLD, 24f);

    totalLabel.setName("totalValue");
    UiStyle.styleLabel(totalLabel, TITLE_COLOR, Font.BOLD, 16f);

    JPanel dice = new JPanel(new GridLayout(1, 2, 12, 0));
    dice.setOpaque(false);
    dice.add(dieCard("Die 1", "dieOne", dieOneFace, dieOneValue));
    dice.add(dieCard("Die 2", "dieTwo", dieTwoFace, dieTwoValue));

    JPanel middle = new JPanel(new BorderLayout(0, 10));
    middle.setOpaque(false);
    middle.add(dice, BorderLayout.NORTH);
    middle.add(totalLabel, BorderLayout.CENTER);

    playersCard.setName("receivedCard");
    playersCard.setBackground(Color.WHITE);
    playersCard.setLayout(new GridBagLayout());
    playersCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

    add(title, BorderLayout.NORTH);
    add(middle, BorderLayout.CENTER);
    add(playersCard, BorderLayout.SOUTH);

    viewModel.addPropertyChangeListener(this);
    players.addPropertyChangeListener(this);
    refresh();
  }

  private static JLabel dieValueLabel(String name) {
    JLabel label = new JLabel(" ", SwingConstants.LEFT);
    label.setName(name);
    UiStyle.styleLabel(label, TITLE_COLOR, Font.BOLD, 30f);
    return label;
  }

  /** A white card with the die's name, then a drawing of the die and its number below it. */
  private static JPanel dieCard(String heading, String name, DieFaceIcon face, JLabel value) {
    final RoundedPanel card = new RoundedPanel(12, BORDER_COLOR);
    card.setName(name + "Card");
    card.setBackground(Color.WHITE);
    card.setLayout(new BorderLayout(0, 6));
    card.setBorder(BorderFactory.createEmptyBorder(9, 12, 12, 12));

    JLabel title = new JLabel(heading, SwingConstants.CENTER);
    title.setName(name + "Title");
    UiStyle.styleLabel(title, HEADING_COLOR, Font.BOLD, 14f);

    value.setIcon(face);
    value.setIconTextGap(12);
    JPanel centred = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    centred.setOpaque(false);
    centred.add(value);

    card.add(title, BorderLayout.NORTH);
    card.add(centred, BorderLayout.CENTER);
    return card;
  }

  /** Returns true if a roll is shown. The menu only opens once the dice have been rolled. */
  public boolean hasRoll() {
    return viewModel.hasRoll();
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    SwingThread.run(this::refresh);
  }

  private void refresh() {
    boolean rolled = viewModel.hasRoll();
    dieOneFace.setValue(viewModel.getDieOne());
    dieTwoFace.setValue(viewModel.getDieTwo());
    dieOneValue.setText(rolled ? String.valueOf(viewModel.getDieOne()) : " ");
    dieTwoValue.setText(rolled ? String.valueOf(viewModel.getDieTwo()) : " ");
    totalLabel.setText(TOTAL_TEXT + (rolled ? viewModel.getTotal() : ""));
    rebuildPlayers();

    // Never narrower than the minimum, so a roll with few resources does not shrink the menu.
    setPreferredSize(null);
    Dimension natural = getPreferredSize();
    setPreferredSize(new Dimension(Math.max(MIN_WIDTH, natural.width), natural.height));

    revalidate();
    repaint();
    fitOpenWindow();
  }

  /** One row per player: "Ann received:" and then a chip for each resource they received. */
  private void rebuildPlayers() {
    playersCard.removeAll();
    GridBagConstraints c = new GridBagConstraints();
    c.gridy = 0;
    c.anchor = GridBagConstraints.WEST;

    for (GameStatusViewModel.PlayerStatus player : players.getPlayers()) {
      if (c.gridy > 0) {
        c.gridx = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(7, 0, 7, 0);
        playersCard.add(UiStyle.createSeparator(SEPARATOR_COLOR, true), c);
        c.gridy++;
      }
      c.gridwidth = 1;
      c.fill = GridBagConstraints.NONE;
      c.gridx = 0;
      c.weightx = 0;
      c.insets = new Insets(0, 0, 0, 10);
      JLabel name = new JLabel(player.playerName() + " received:");
      name.setName("received-" + player.playerName());
      UiStyle.styleLabel(name, TEXT_COLOR, Font.BOLD, 14f);
      playersCard.add(name, c);

      c.gridx = 1;
      c.weightx = 1;
      c.insets = new Insets(0, 0, 0, 0);
      playersCard.add(receivedChips(player.playerName()), c);
      c.gridy++;
    }
  }

  /** The resources a player received, one chip each, in the usual resource order. */
  private JPanel receivedChips(String playerName) {
    JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    chips.setName("chips-" + playerName);
    chips.setOpaque(false);
    Map<String, Integer> received = viewModel.getReceived(playerName);
    for (String resource : RESOURCES) {
      int count = received.getOrDefault(resource, 0);
      if (count <= 0) {
        continue;
      }
      if (chips.getComponentCount() > 0) {
        chips.add(Box.createHorizontalStrut(CHIP_GAP));
      }
      chips.add(
          UiStyle.createResourceChip(
              resource, count + " " + RulesContent.displayName(resource)));
    }
    // Keeps an empty row as tall as a row with chips.
    chips.setPreferredSize(null);
    int chipHeight = UiStyle.createResourceChip("LUMBER", "1 Lumber").getPreferredSize().height;
    Dimension size = chips.getPreferredSize();
    chips.setPreferredSize(new Dimension(size.width, Math.max(size.height, chipHeight)));
    return chips;
  }

  /** The window is sized when it opens, so it is resized when the rows change. */
  private void fitOpenWindow() {
    Window window = SwingUtilities.getWindowAncestor(this);
    // A window that has not been closed is resized, whether or not it is on screen yet.
    if (window != null && window.isDisplayable()) {
      window.pack();
    }
  }

  /** A die drawn with its pips; with no value it is a blank die. */
  static final class DieFaceIcon implements Icon {
    private static final int SIZE = 34;
    private static final double[][][] PIPS = {
      {},
      {{0.5, 0.5}},
      {{0.27, 0.27}, {0.73, 0.73}},
      {{0.27, 0.27}, {0.5, 0.5}, {0.73, 0.73}},
      {{0.27, 0.27}, {0.73, 0.27}, {0.27, 0.73}, {0.73, 0.73}},
      {{0.27, 0.27}, {0.73, 0.27}, {0.5, 0.5}, {0.27, 0.73}, {0.73, 0.73}},
      {{0.27, 0.25}, {0.73, 0.25}, {0.27, 0.5}, {0.73, 0.5}, {0.27, 0.75}, {0.73, 0.75}}
    };

    private int value;

    /** Sets the number of pips, from 1 to 6, or 0 for a blank die. */
    void setValue(int value) {
      this.value = value >= 1 && value <= 6 ? value : 0;
    }

    int getValue() {
      return value;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
      Graphics2D drawing = UiStyle.iconGraphics(graphics, x, y, 1.5f);
      RoundRectangle2D face = new RoundRectangle2D.Double(1, 1, SIZE - 2, SIZE - 2, 9, 9);
      drawing.setColor(PANEL_COLOR);
      drawing.fill(face);
      drawing.setColor(TITLE_COLOR);
      drawing.draw(face);
      double pip = SIZE * 0.16;
      for (double[] spot : PIPS[value]) {
        drawing.fill(
            new Ellipse2D.Double(spot[0] * SIZE - pip / 2, spot[1] * SIZE - pip / 2, pip, pip));
      }
      drawing.dispose();
    }

    @Override
    public int getIconWidth() {
      return SIZE;
    }

    @Override
    public int getIconHeight() {
      return SIZE;
    }
  }
}
