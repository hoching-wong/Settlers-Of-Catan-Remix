package catan.framework.ui.swing;

import catan.interfaceadapter.controller.ResourceShopController;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.ResourceShopViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** Displays the resource shop and allows the current player to exchange resources. */
public class ResourceShopPanel extends JPanel implements PropertyChangeListener {

  private static final Color PANEL_COLOR = new Color(0xF7F5F0);
  private static final Color TITLE_COLOR = new Color(0x35536B);
  private static final Color TEXT_COLOR = new Color(0x555555);
  private static final Color SUCCESS_COLOR = new Color(0x568C65);
  private static final Color ERROR_COLOR = new Color(0xB00020);

  private static final String[] RESOURCE_NAMES = {"LUMBER", "BRICK", "GRAIN", "WOOL", "ORE"};

  private final ResourceShopController controller;
  private final ResourceShopViewModel viewModel;
  private final GameStatusViewModel gameStatusViewModel;

  private final JLabel playerLabel = new JLabel();
  private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);

  private final JPanel inventoryPanel = new JPanel(new GridLayout(1, 0, 6, 0));

  private final JComboBox<String> offeredBox = new JComboBox<>(RESOURCE_NAMES);

  private final JComboBox<String> requestedBox = new JComboBox<>(RESOURCE_NAMES);

  /**
   * Creates the resource shop panel and registers its view model listeners.
   *
   * @param controller the controller that handles exchange requests
   * @param viewModel the resource shop view model
   * @param gameStatusViewModel the view model containing player resource counts
   */
  public ResourceShopPanel(
      ResourceShopController controller,
      ResourceShopViewModel viewModel,
      GameStatusViewModel gameStatusViewModel) {

    this.controller = Objects.requireNonNull(controller);
    this.viewModel = Objects.requireNonNull(viewModel);
    this.gameStatusViewModel = Objects.requireNonNull(gameStatusViewModel);

    buildLayout();

    viewModel.addPropertyChangeListener(this);
    gameStatusViewModel.addPropertyChangeListener(this);

    refreshInventory();
    refreshMessage();
  }

  private void buildLayout() {
    setLayout(new BorderLayout(0, 12));
    setBackground(PANEL_COLOR);
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    add(createHeaderPanel(), BorderLayout.NORTH);
    add(createExchangePanel(), BorderLayout.CENTER);
    add(createFooterPanel(), BorderLayout.SOUTH);
  }

  private JPanel createHeaderPanel() {
    JPanel header = new JPanel(new BorderLayout(0, 8));

    header.setOpaque(false);

    JLabel title = new JLabel("Resource Shop", SwingConstants.CENTER);

    UiStyle.styleLabel(title, TITLE_COLOR, Font.BOLD, 24f);
    UiStyle.styleLabel(playerLabel, TEXT_COLOR, Font.PLAIN, 14f);

    inventoryPanel.setOpaque(false);

    header.add(title, BorderLayout.NORTH);
    header.add(playerLabel, BorderLayout.CENTER);
    header.add(inventoryPanel, BorderLayout.SOUTH);

    return header;
  }

  private JPanel createExchangePanel() {
    JPanel panel = new JPanel(new BorderLayout(0, 8));

    panel.setOpaque(false);

    final int offeredAmount = viewModel.getOfferedAmount();
    final int requestedAmount = viewModel.getRequestedAmount();

    JLabel rateLabel =
        new JLabel(
            "Exchange Rate: " + offeredAmount + " : " + requestedAmount, SwingConstants.CENTER);

    UiStyle.styleLabel(rateLabel, TITLE_COLOR, Font.BOLD, 15f);

    offeredBox.setName("offeredResource");
    requestedBox.setName("requestedResource");

    offeredBox.setRenderer(new ResourceCellRenderer());
    requestedBox.setRenderer(new ResourceCellRenderer());

    requestedBox.setSelectedItem("BRICK");

    JPanel selectionPanel = new JPanel(new GridLayout(2, 2, 12, 6));

    selectionPanel.setOpaque(false);

    selectionPanel.add(new JLabel("Give (" + offeredAmount + ")"));
    selectionPanel.add(new JLabel("Receive (" + requestedAmount + ")"));
    selectionPanel.add(offeredBox);
    selectionPanel.add(requestedBox);

    panel.add(rateLabel, BorderLayout.NORTH);
    panel.add(selectionPanel, BorderLayout.CENTER);

    return panel;
  }

  private JPanel createFooterPanel() {
    JPanel footer = new JPanel(new BorderLayout(0, 8));

    footer.setOpaque(false);

    JButton exchangeButton = new JButton("Exchange Resources");

    exchangeButton.setName("exchangeResources");
    exchangeButton.addActionListener(event -> exchangeResources());

    // A centred row keeps the button just wide enough for its text instead of the whole shop.
    JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));

    buttonRow.setOpaque(false);
    buttonRow.add(exchangeButton);

    footer.add(buttonRow, BorderLayout.NORTH);
    footer.add(messageLabel, BorderLayout.SOUTH);

    return footer;
  }

  private void exchangeResources() {
    String offeredResource = (String) offeredBox.getSelectedItem();
    String requestedResource = (String) requestedBox.getSelectedItem();

    controller.execute(offeredResource, requestedResource);
  }

  /** Clears previous exchange messages and refreshes the inventory before opening the shop. */
  public void prepareForDisplay() {
    viewModel.reset();
    refreshInventory();
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    String propertyName = event.getPropertyName();

    if (GameStatusViewModel.STATUS.equals(propertyName)) {
      runOnSwingThread(this::refreshInventory);
    } else if (ResourceShopViewModel.SUCCESS.equals(propertyName)
        || ResourceShopViewModel.ERROR.equals(propertyName)
        || ResourceShopViewModel.RESET.equals(propertyName)) {
      runOnSwingThread(this::refreshMessage);
    }
  }

  private static void runOnSwingThread(Runnable action) {
    if (SwingUtilities.isEventDispatchThread()) {
      action.run();
    } else {
      SwingUtilities.invokeLater(action);
    }
  }

  private void refreshInventory() {
    String currentPlayer = gameStatusViewModel.getCurrentPlayerName();

    playerLabel.setText("Current Player: " + currentPlayer);

    Map<String, Integer> resources = getCurrentResources();

    inventoryPanel.removeAll();

    for (String resource : RESOURCE_NAMES) {
      int count = resources.getOrDefault(resource, 0);

      inventoryPanel.add(createResourceCard(resource, count));
    }

    inventoryPanel.revalidate();
    inventoryPanel.repaint();
  }

  private Map<String, Integer> getCurrentResources() {
    String currentPlayer = gameStatusViewModel.getCurrentPlayerName();

    for (GameStatusViewModel.PlayerStatus player : gameStatusViewModel.getPlayers()) {
      if (player.playerName().equals(currentPlayer)) {
        return player.resources();
      }
    }

    return Map.of();
  }

  private JPanel createResourceCard(String resource, int count) {
    JPanel card = new JPanel(new BorderLayout(0, 4));

    card.setBackground(UiStyle.resourceColor(resource));
    card.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

    JLabel iconLabel = new JLabel(new ResourceIcon(resource));
    JLabel nameLabel = new JLabel(formatResourceName(resource), SwingConstants.CENTER);
    JLabel countLabel = new JLabel(String.valueOf(count), SwingConstants.CENTER);

    iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

    UiStyle.styleLabel(nameLabel, TEXT_COLOR, Font.PLAIN, 12f);
    UiStyle.styleLabel(countLabel, TITLE_COLOR, Font.BOLD, 20f);

    card.add(iconLabel, BorderLayout.NORTH);
    card.add(nameLabel, BorderLayout.CENTER);
    card.add(countLabel, BorderLayout.SOUTH);

    return card;
  }

  private static String formatResourceName(String resource) {
    String name = resource.toLowerCase(Locale.ROOT);

    return Character.toUpperCase(name.charAt(0)) + name.substring(1);
  }

  private void refreshMessage() {
    final int width = messageWidth();

    if (!viewModel.getErrorMessage().isEmpty()) {
      messageLabel.setForeground(ERROR_COLOR);
      UiStyle.setWrappedText(messageLabel, viewModel.getErrorMessage(), width);
    } else if (!viewModel.getSuccessMessage().isEmpty()) {
      messageLabel.setForeground(SUCCESS_COLOR);
      UiStyle.setWrappedText(messageLabel, viewModel.getSuccessMessage(), width);
    }

    fitOpenWindow();
  }

  /**
   * Returns the width a message can use: the width of the shop without any message. Leaves the
   * message empty.
   *
   * @return the width in pixels
   */
  private int messageWidth() {
    messageLabel.setText(" ");

    final Insets insets = getInsets();
    final int width = getWidth() > 0 ? getWidth() : getPreferredSize().width;

    return width - insets.left - insets.right;
  }

  /** The shop window is sized when it opens, so it is resized when a message needs more lines. */
  private void fitOpenWindow() {
    final Window window = SwingUtilities.getWindowAncestor(this);

    if (window != null && window.isShowing()) {
      window.pack();
    }
  }

  /** Displays the resource name and icon in a combo box. */
  private static class ResourceCellRenderer extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(
        JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

      super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

      if (value instanceof String resource) {
        setText(formatResourceName(resource));
        setIcon(new ResourceIcon(resource));
        setIconTextGap(8);
      } else {
        setText("");
        setIcon(null);
      }

      return this;
    }
  }
}
