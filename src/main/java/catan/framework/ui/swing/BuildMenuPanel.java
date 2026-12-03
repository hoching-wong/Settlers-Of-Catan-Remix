package catan.framework.ui.swing;

import catan.interfaceadapter.controller.SelectStructureController;
import catan.interfaceadapter.viewmodel.BuildMenuViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * The Build menu: one row for each building, in the order Road, Settlement, City, with its cost in
 * the middle and a Build button on the right. Pressing Build asks for the spots that building can
 * go. Once they are highlighted the player is placing it: the bottom of the menu says where, and
 * every other action is refused until it is placed or Cancel is pressed. If it cannot be built,
 * such as when the player cannot afford it, the reason shows at the bottom instead.
 */
public class BuildMenuPanel extends JPanel implements PropertyChangeListener {

  /** The window title, also shown as the heading at the top. */
  public static final String TITLE = "Build";

  /** The buildings, in the order they are listed, with the names the controller expects. */
  static final List<String> BUILDINGS = List.of("Road", "Settlement", "City");

  private static final Color PANEL_COLOR = new Color(0xF7F5F0);
  private static final Color TITLE_COLOR = new Color(0x35536B);
  private static final Color HEADING_COLOR = new Color(0x7A6F5C);
  private static final Color BORDER_COLOR = new Color(0xE6DED0);
  private static final Color SEPARATOR_COLOR = new Color(0xDCD7CD);
  private static final Color ERROR_COLOR = new Color(0xB00020);
  private static final Color INFO_COLOR = new Color(0x35536B);

  private static final int CELL_GAP = 16;
  private static final int CHIP_GAP = 6;

  private final SelectStructureController controller;
  private final BuildMenuViewModel viewModel;
  private final Runnable cancelBuilding;

  private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);

  /**
   * Creates the menu and listens to its view model.
   *
   * @param controller asks where the chosen building can go
   * @param viewModel says what is being placed, or why it cannot be built
   * @param cancelBuilding clears the highlights on the board, for Cancel
   */
  public BuildMenuPanel(
      SelectStructureController controller,
      BuildMenuViewModel viewModel,
      Runnable cancelBuilding) {
    this.controller = Objects.requireNonNull(controller, "controller");
    this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    this.cancelBuilding = Objects.requireNonNull(cancelBuilding, "cancelBuilding");

    setLayout(new BorderLayout(0, 12));
    setBackground(PANEL_COLOR);
    setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));

    JLabel title = new JLabel(TITLE, SwingConstants.CENTER);
    title.setName("buildTitle");
    UiStyle.styleLabel(title, TITLE_COLOR, Font.BOLD, 24f);

    messageLabel.setName("buildMessage");
    messageLabel.setForeground(ERROR_COLOR);

    add(title, BorderLayout.NORTH);
    add(createTable(), BorderLayout.CENTER);
    add(messageLabel, BorderLayout.SOUTH);

    viewModel.addPropertyChangeListener(this);
  }

  /** A white card with a heading row, then one row per building, divided by lines. */
  private JPanel createTable() {
    final RoundedPanel card = new RoundedPanel(12, BORDER_COLOR);
    card.setName("buildTable");
    card.setBackground(Color.WHITE);
    card.setLayout(new GridBagLayout());
    card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

    GridBagConstraints c = new GridBagConstraints();
    c.gridy = 0;
    c.anchor = GridBagConstraints.WEST;
    c.insets = new Insets(0, 0, 0, CELL_GAP);
    c.gridx = 0;
    card.add(heading("Building"), c);
    c.gridx = 1;
    card.add(heading("Cost"), c);

    for (String building : BUILDINGS) {
      c.gridy++;
      c.gridx = 0;
      c.gridwidth = 3;
      c.fill = GridBagConstraints.HORIZONTAL;
      c.insets = new Insets(8, 0, 8, 0);
      card.add(UiStyle.createSeparator(SEPARATOR_COLOR, true), c);

      c.gridy++;
      c.gridwidth = 1;
      c.fill = GridBagConstraints.NONE;
      c.insets = new Insets(0, 0, 0, CELL_GAP);
      c.gridx = 0;
      card.add(nameLabel(building), c);
      c.gridx = 1;
      card.add(costChips(building), c);
      c.gridx = 2;
      c.insets = new Insets(0, 0, 0, 0);
      card.add(buildButton(building), c);
    }

    return card;
  }

  private static JLabel heading(String text) {
    JLabel label = new JLabel(text);
    UiStyle.styleLabel(label, HEADING_COLOR, Font.BOLD, 13f);
    return label;
  }

  private static JLabel nameLabel(String building) {
    JLabel label = new JLabel(building, new StructureIcon(building), SwingConstants.LEFT);
    label.setName("building-" + building);
    UiStyle.styleLabel(label, TITLE_COLOR, Font.BOLD, 15f);
    label.setIconTextGap(7);
    return label;
  }

  /** The building's cost as resource chips, the same as in the rules. */
  private static JPanel costChips(String building) {
    JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    chips.setName("cost-" + building);
    chips.setOpaque(false);
    for (RulesContent.Chip chip : RulesContent.buildingCost(building)) {
      if (chips.getComponentCount() > 0) {
        chips.add(Box.createHorizontalStrut(CHIP_GAP));
      }
      chips.add(UiStyle.createResourceChip(chip.resource(), chip.text()));
    }
    return chips;
  }

  private JButton buildButton(String building) {
    JButton button = new JButton("Build");
    button.setName("build-" + building);
    button.setToolTipText("Build a " + building.toLowerCase(Locale.ROOT));
    button.addActionListener(event -> choose(building));
    return button;
  }

  /** Asks where the building can go, unless something is already being placed. */
  private void choose(String building) {
    if (viewModel.isBuilding()) {
      viewModel.showActionRefused();
      return;
    }
    controller.execute(building.toUpperCase(Locale.ROOT));
  }

  /** Clears an old error, so the menu opens without it. */
  public void prepareForDisplay() {
    viewModel.clearMessage();
  }

  /**
   * Stops placing: nothing stays highlighted on the board and the menu goes back to normal. The
   * menu stays open. Does nothing when nothing is being placed.
   */
  public void cancelBuilding() {
    if (viewModel.isBuilding()) {
      cancelBuilding.run();
      viewModel.stopBuilding();
    }
  }

  /**
   * Checks whether another game action, such as Roll Dice, may go ahead. While a building is being
   * placed it may not, and the menu reminds the player to place it.
   *
   * @return true if the action may go ahead
   */
  public boolean allowOtherAction() {
    if (viewModel.isBuilding()) {
      viewModel.showActionRefused();
      return false;
    }
    return true;
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    SwingThread.run(this::refreshMessage);
  }

  /**
   * Shows the message, red for an error, wrapping it onto more lines instead of widening the menu.
   */
  private void refreshMessage() {
    String message = viewModel.getMessage();
    messageLabel.setForeground(viewModel.isError() ? ERROR_COLOR : INFO_COLOR);
    if (message.isEmpty()) {
      messageLabel.setText(" ");
    } else {
      UiStyle.setWrappedText(messageLabel, message, messageWidth());
    }
    fitOpenWindow();
  }

  /** The width a message can use: the menu's width without any message. */
  private int messageWidth() {
    messageLabel.setText(" ");
    Insets insets = getInsets();
    int width = getWidth() > 0 ? getWidth() : getPreferredSize().width;
    return width - insets.left - insets.right;
  }

  /** The window is sized when it opens, so it grows taller when a message needs more lines. */
  private void fitOpenWindow() {
    Window window = SwingUtilities.getWindowAncestor(this);
    // A window that has not been closed is resized, whether or not it is on screen yet.
    if (window != null && window.isDisplayable()) {
      window.pack();
    }
  }

  /** A small drawing of a road, a settlement or a city, in the heading colour. */
  static final class StructureIcon implements Icon {
    private static final int SIZE = 18;

    private final String building;

    StructureIcon(String building) {
      this.building = Objects.requireNonNull(building, "building");
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
      Graphics2D drawing = UiStyle.iconGraphics(graphics, x, y, 1.6f);
      drawing.setColor(TITLE_COLOR);
      switch (building) {
        case "Road" -> {
          drawing.rotate(Math.toRadians(-30), SIZE / 2.0, SIZE / 2.0);
          drawing.fill(new RoundRectangle2D.Double(1, SIZE / 2.0 - 2.5, SIZE - 2, 5, 5, 5));
        }
        case "Settlement" -> drawing.fill(house(3, 3, 12, 13));
        default -> {
          drawing.fill(house(0, 6, 10, 11));
          drawing.fill(new RoundRectangle2D.Double(10, 2, 8, 15, 2, 2));
        }
      }
      drawing.dispose();
    }

    /** A house: a box with a pointed roof, filling the given area. */
    private static Path2D house(double left, double top, double width, double height) {
      double eaves = top + height * 0.4;
      Path2D shape = new Path2D.Double();
      shape.moveTo(left, eaves);
      shape.lineTo(left + width / 2, top);
      shape.lineTo(left + width, eaves);
      shape.lineTo(left + width, top + height);
      shape.lineTo(left, top + height);
      shape.closePath();
      return shape;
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
