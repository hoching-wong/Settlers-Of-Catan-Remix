package catan.framework.ui.swing;

import catan.interfaceadapter.controller.EndTurnController;
import catan.interfaceadapter.controller.RollDiceController;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * The game screen: whose turn it is and what they should do, the weather and its bonus, the latest
 * message, and the game action buttons. The board goes in the middle: see {@link
 * #setBoardComponent(JComponent)}.
 */
public class GameView extends JPanel implements PropertyChangeListener {
  private final GameViewModel viewModel;
  private final EndTurnController endTurnController;
  private RollDiceController rollDiceController;
  private final LongestRoadPanel longestRoadPanel;
  private Consumer<Window> resourceShopOpener;

  private final JLabel turnLabel = new JLabel(" ");
  private final JLabel instructionLabel = new JLabel(" ");
  private final JLabel playersLabel = new JLabel(" ");
  private final JLabel weatherLabel = new JLabel(" ");
  private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JButton rollDiceButton = new JButton("Roll Dice");
  private final JButton shopButton = new JButton("Shop");
  private final JButton endTurnButton = new JButton("End Turn");
  private final JPanel boardSlot = new JPanel(new BorderLayout());
  private final JPanel sidePanel = new JPanel(new BorderLayout(0, 8));

  /**
   * Creates a game view without a Longest Road panel.
   *
   * @param viewModel the view model containing the game state
   * @param endTurnController the controller for ending the current turn
   */
  public GameView(GameViewModel viewModel, EndTurnController endTurnController) {
    this(viewModel, endTurnController, null);
  }

  /** Creates a game view with a Longest Road status panel. */
  public GameView(
      GameViewModel viewModel,
      EndTurnController endTurnController,
      LongestRoadViewModel longestRoadViewModel) {
    this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    this.endTurnController = Objects.requireNonNull(endTurnController, "endTurnController");
    this.longestRoadPanel =
        longestRoadViewModel == null ? null : new LongestRoadPanel(longestRoadViewModel);

    buildLayout();
    viewModel.addPropertyChangeListener(this);
    refresh();
  }

  private void buildLayout() {
    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

    turnLabel.setName("turn");
    turnLabel.setFont(turnLabel.getFont().deriveFont(Font.BOLD, 22f));
    instructionLabel.setName("instruction");
    instructionLabel.setFont(instructionLabel.getFont().deriveFont(Font.PLAIN, 16f));
    playersLabel.setName("players");
    weatherLabel.setName("weather");
    messageLabel.setName("message");
    errorLabel.setName("gameError");
    errorLabel.setForeground(new Color(0xB00020));

    rollDiceButton.setName("rollDice");
    rollDiceButton.addActionListener(
        e -> {
          if (rollDiceController != null) {
            rollDiceController.rollDice();
          }
        });

    shopButton.setName("resourceShop");
    shopButton.setEnabled(false);
    shopButton.addActionListener(event -> openResourceShop());

    endTurnButton.setName("endTurn");
    endTurnButton.addActionListener(e -> endTurnController.endTurn());

    JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.add(turnLabel);
    header.add(instructionLabel);
    header.add(playersLabel);
    header.add(weatherLabel);
    add(header, BorderLayout.NORTH);

    JLabel placeholder = new JLabel("The board will appear here", SwingConstants.CENTER);
    placeholder.setName("boardPlaceholder");
    boardSlot.setName("boardSlot");
    boardSlot.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    boardSlot.add(placeholder, BorderLayout.CENTER);
    add(boardSlot, BorderLayout.CENTER);

    if (longestRoadPanel != null) {
      longestRoadPanel.setPreferredSize(new Dimension(320, 150));
      sidePanel.add(longestRoadPanel, BorderLayout.NORTH);
      add(sidePanel, BorderLayout.EAST);
    }

    JPanel footer = new JPanel();
    footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
    messageLabel.setAlignmentX(CENTER_ALIGNMENT);
    errorLabel.setAlignmentX(CENTER_ALIGNMENT);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttons.setAlignmentX(CENTER_ALIGNMENT);

    buttons.add(rollDiceButton);
    buttons.add(shopButton);
    buttons.add(endTurnButton);

    footer.add(messageLabel);
    footer.add(errorLabel);
    footer.add(buttons);
    add(footer, BorderLayout.SOUTH);
  }

  /** What the Roll Dice button calls. Until it is set, the button does nothing. */
  public void setRollDiceController(RollDiceController controller) {
    this.rollDiceController = Objects.requireNonNull(controller, "controller");
  }

  /**
   * Connects the Shop button to the resource shop dialog.
   *
   * @param opener the callback that opens the resource shop over the game window
   */
  public void setResourceShopOpener(Consumer<Window> opener) {
    this.resourceShopOpener = Objects.requireNonNull(opener, "opener");
    shopButton.setEnabled(true);
  }

  /** Opens the resource shop over the current game window. */
  private void openResourceShop() {
    if (resourceShopOpener != null) {
      resourceShopOpener.accept(SwingUtilities.getWindowAncestor(this));
    }
  }

  /** Puts the board view in the middle of the screen, in place of the placeholder. */
  public void setBoardComponent(JComponent board) {
    Objects.requireNonNull(board, "board");
    boardSlot.removeAll();
    boardSlot.add(board, BorderLayout.CENTER);
    boardSlot.revalidate();
    boardSlot.repaint();
  }

  /**
   * Adds the game status panel to the right side of the game screen. Embeds the Longest Road panel
   * into the game overview when available.
   *
   * @param statusPanel the panel displaying the current game status
   */
  public void setGameStatusPanel(JComponent statusPanel) {
    Objects.requireNonNull(statusPanel, "statusPanel");

    // A GameStatusPanel sizes itself so long player names fit; any other panel gets a fixed size.
    if (!(statusPanel instanceof GameStatusPanel)) {
      statusPanel.setPreferredSize(
          new Dimension(GameStatusPanel.DEFAULT_WIDTH, GameStatusPanel.DEFAULT_HEIGHT));
    }

    JComponent previousPanel =
        (JComponent) ((BorderLayout) sidePanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);

    if (previousPanel != null) {
      sidePanel.remove(previousPanel);
    }

    if (longestRoadPanel != null) {
      if (statusPanel instanceof GameStatusPanel gameStatusPanel) {
        longestRoadPanel.setPreferredSize(null);
        gameStatusPanel.setLongestRoadPanel(longestRoadPanel);
      } else {
        longestRoadPanel.setPreferredSize(new Dimension(320, 150));
        sidePanel.add(longestRoadPanel, BorderLayout.NORTH);
      }
    }

    sidePanel.add(statusPanel, BorderLayout.CENTER);

    if (sidePanel.getParent() != this) {
      add(sidePanel, BorderLayout.EAST);
    }

    revalidate();
    repaint();
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    SwingThread.run(this::refresh);
  }

  private void refresh() {
    String current = viewModel.getCurrentPlayerName();
    turnLabel.setText(current.isEmpty() ? " " : "Current turn: " + current);
    instructionLabel.setText(orSpace(viewModel.getInstruction()));
    playersLabel.setText(
        viewModel.getPlayerNames().isEmpty()
            ? " "
            : "Players: " + String.join(", ", viewModel.getPlayerNames()));
    weatherLabel.setText(
        viewModel.getWeatherText().isEmpty()
            ? " "
            : viewModel.getWeatherText() + "   |   " + viewModel.getBonusText());
    messageLabel.setText(orSpace(viewModel.getMessage()));
    errorLabel.setText(orSpace(viewModel.getErrorMessage()));
  }

  private static String orSpace(String text) {
    return text.isEmpty() ? " " : text;
  }
}
