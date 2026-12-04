package catan.framework.ui.swing;

import catan.interfaceadapter.controller.EndTurnController;
import catan.interfaceadapter.controller.RollDiceController;
import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.OverlayLayout;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * The game screen: whose turn it is, what they can do next and what just happened at the top, the
 * board in the middle with the game action buttons and the latest message right under it, and the
 * game overview on the right. The board goes in through {@link #setBoardComponent(JComponent)}. The
 * R, B, S and E keys press the action buttons.
 */
public class GameView extends JPanel implements PropertyChangeListener {
  private static final float TURN_SIZE = 22f;
  /** The size of the next and previous action lines, small so the board gets more room. */
  static final float LINE_SIZE = 13f;

  /** The gap between the board and the game overview, which the header keeps too. */
  private static final int OVERVIEW_GAP = 8;

  private final GameViewModel viewModel;
  private final EndTurnController endTurnController;
  private RollDiceController rollDiceController;
  private final LongestRoadPanel longestRoadPanel;
  private Consumer<Window> resourceShopOpener;
  private Consumer<Window> buildMenuOpener;
  private Consumer<Window> rolledDiceOpener;
  private BooleanSupplier actionGuard = () -> true;
  private BiPredicate<Window, String> endTurnConfirm = GameView::askYesOrNo;

  private final JLabel turnLabel = new JLabel(" ");
  private final JLabel instructionLabel = new JLabel(" ");
  // Each line keeps the same height whatever it says, so the board under them never moves.
  private final FitLine turnLine = new FitLine(1);
  private final FitLine actionsLine = new FitLine(1);
  // What happened gets two rows at least: the action, then who got what. It also keeps room for the
  // longest roll there can be, so long text wraps word by word at full size instead of shrinking.
  private final FitLine previousLine = new FitLine(2);
  private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JButton rollDiceButton = new JButton("Roll Dice");
  private final JButton buildButton = new JButton("Build");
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
    setLayout(new BorderLayout(OVERVIEW_GAP, 8));
    setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

    turnLabel.setName("turn");
    instructionLabel.setName("instruction");
    messageLabel.setName("message");
    errorLabel.setName("gameError");
    errorLabel.setForeground(new Color(0xB00020));

    rollDiceButton.setName("rollDice");
    rollDiceButton.addActionListener(
        e -> {
          if (viewModel.refuseDuringSetup()) {
            return;
          }
          if (rollDiceController != null && actionGuard.getAsBoolean()) {
            rollDiceController.rollDice();
            if (rolledDiceOpener != null) {
              rolledDiceOpener.accept(SwingUtilities.getWindowAncestor(this));
            }
          }
        });

    buildButton.setName("build");
    buildButton.setEnabled(false);
    buildButton.addActionListener(
        event -> {
          if (!viewModel.refuseDuringSetup()) {
            openBuildMenu();
          }
        });

    shopButton.setName("resourceShop");
    shopButton.setEnabled(false);
    shopButton.addActionListener(event -> openResourceShop());

    endTurnButton.setName("endTurn");
    endTurnButton.addActionListener(
        e -> {
          if (!viewModel.refuseDuringSetup() && actionGuard.getAsBoolean()) {
            endTurnController.endTurn();
          }
        });

    addShortcut(rollDiceButton, KeyEvent.VK_R, "Roll the dice");
    addShortcut(buildButton, KeyEvent.VK_B, "Open or close the Build menu");
    addShortcut(shopButton, KeyEvent.VK_S, "Exchange resources");
    addShortcut(endTurnButton, KeyEvent.VK_E, "Pass the turn to the next player");

    add(buildHeader(), BorderLayout.NORTH);

    JLabel placeholder = new JLabel("The board will appear here", SwingConstants.CENTER);
    placeholder.setName("boardPlaceholder");
    boardSlot.setName("boardSlot");
    boardSlot.add(placeholder, BorderLayout.CENTER);

    if (longestRoadPanel != null) {
      longestRoadPanel.setPreferredSize(new Dimension(320, 150));
      sidePanel.add(longestRoadPanel, BorderLayout.NORTH);
      add(sidePanel, BorderLayout.EAST);
    }

    // The buttons and messages go right under the board, centred on it, not on the whole window.
    JPanel footer = new JPanel();
    footer.setName("boardFooter");
    footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
    buttons.setName("gameButtons");
    buttons.setAlignmentX(CENTER_ALIGNMENT);

    buttons.add(rollDiceButton);
    buttons.add(buildButton);
    buttons.add(shopButton);
    buttons.add(endTurnButton);

    footer.add(buttons);
    footer.add(createStatusLine());

    JPanel boardColumn = new JPanel(new BorderLayout());
    boardColumn.setName("boardColumn");
    boardColumn.add(boardSlot, BorderLayout.CENTER);
    boardColumn.add(footer, BorderLayout.SOUTH);
    add(boardColumn, BorderLayout.CENTER);
  }

  /**
   * Lets a key press a button while the game screen is showing. The letter is underlined on the
   * button and the tooltip names the key.
   *
   * @param button the button to press
   * @param keyCode a letter in the button's text, such as {@link KeyEvent#VK_R}
   * @param description what the button does, for the tooltip
   */
  private void addShortcut(JButton button, int keyCode, String description) {
    char letter = (char) keyCode;
    button.setDisplayedMnemonicIndex(button.getText().toUpperCase(Locale.ROOT).indexOf(letter));
    button.setToolTipText(description + " (" + letter + ")");

    // When the key comes up, so holding it down does not press the button again and again.
    getInputMap(WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(keyCode, 0, true), button.getName());
    getActionMap()
        .put(
            button.getName(),
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent event) {
                button.doClick();
              }
            });
  }

  /**
   * The three lines at the top. They stop where the game overview starts, so a long player name
   * shrinks the words instead of running into it.
   */
  private JPanel buildHeader() {
    turnLine.setName("turnLine");
    turnLine.addPart(turnLabel, Font.BOLD, TURN_SIZE);

    actionsLine.setName("nextActions");
    actionsLine.addPart(new JLabel("Next possible actions: "), Font.BOLD, LINE_SIZE);
    actionsLine.addPart(instructionLabel, Font.PLAIN, LINE_SIZE);

    previousLine.setName("previousAction");
    previousLine.reserveRowHeight(new ResourceIcon("ORE").getIconHeight());
    previousLine.addPart(new JLabel("Previous action: "), Font.BOLD, LINE_SIZE);
    reserveRoomForTheLongestRoll();

    JPanel lines = new JPanel();
    lines.setName("headerLines");
    lines.setLayout(new BoxLayout(lines, BoxLayout.Y_AXIS));
    lines.add(turnLine);
    lines.add(actionsLine);
    lines.add(previousLine);

    // Takes up the game overview's width, plus the gap beside it, on the right of the header.
    JPanel besideOverview =
        new JPanel() {
          @Override
          public Dimension getPreferredSize() {
            int width = 0;
            if (sidePanel.getParent() == GameView.this) {
              width =
                  sidePanel.getWidth() > 0
                      ? sidePanel.getWidth()
                      : sidePanel.getPreferredSize().width;
              width += OVERVIEW_GAP;
            }
            return new Dimension(width, 0);
          }
        };
    besideOverview.setName("besideOverview");
    besideOverview.setOpaque(false);

    JPanel header = new JPanel(new BorderLayout());
    header.setName("header");
    header.add(lines, BorderLayout.CENTER);
    header.add(besideOverview, BorderLayout.EAST);
    return header;
  }

  /**
   * The line under the buttons where every message and error appears, in the same place. The two
   * labels sit on top of each other and only one shows at a time: an error while there is one,
   * otherwise the latest message. The line starts half a line below the buttons.
   */
  private JPanel createStatusLine() {
    final JPanel statusLine = new JPanel();
    statusLine.setName("statusLine");
    statusLine.setLayout(new OverlayLayout(statusLine));
    statusLine.setAlignmentX(CENTER_ALIGNMENT);

    for (JLabel label : new JLabel[] {errorLabel, messageLabel}) {
      label.setAlignmentX(CENTER_ALIGNMENT);
      label.setAlignmentY(TOP_ALIGNMENT);
      statusLine.add(label);
    }

    int halfLine = messageLabel.getPreferredSize().height / 2;
    statusLine.setBorder(BorderFactory.createEmptyBorder(halfLine, 0, 0, 0));
    return statusLine;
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

  /**
   * Sets what shows the Rolled Dice menu after Roll Dice is pressed.
   *
   * @param opener the callback that shows the menu over the game window
   */
  public void setRolledDiceOpener(Consumer<Window> opener) {
    this.rolledDiceOpener = Objects.requireNonNull(opener, "opener");
  }

  /**
   * Sets what is asked before Roll Dice, Shop and End Turn do anything. While a building is being
   * placed it says no, and those buttons do nothing.
   *
   * @param guard returns true if the action may go ahead
   */
  public void setActionGuard(BooleanSupplier guard) {
    this.actionGuard = Objects.requireNonNull(guard, "guard");
  }

  /**
   * Changes how the player is asked before ending a turn in which they can still build. Tests use
   * it because the real Yes/No dialog would wait for a player.
   *
   * @param confirm given the game window (or null) and the question, returns true to end the turn
   */
  public void setEndTurnConfirm(BiPredicate<Window, String> confirm) {
    this.endTurnConfirm = Objects.requireNonNull(confirm, "confirm");
  }

  /**
   * Connects the Build button to the Build menu. Pressing Build again closes the menu.
   *
   * @param opener the callback that opens the Build menu over the game window
   */
  public void setBuildMenuOpener(Consumer<Window> opener) {
    this.buildMenuOpener = Objects.requireNonNull(opener, "opener");
    buildButton.setEnabled(true);
  }

  /** Opens the Build menu over the current game window. */
  private void openBuildMenu() {
    if (buildMenuOpener != null) {
      buildMenuOpener.accept(SwingUtilities.getWindowAncestor(this));
    }
  }

  /** Opens the resource shop over the current game window. */
  private void openResourceShop() {
    if (viewModel.refuseDuringSetup()) {
      return;
    }
    if (resourceShopOpener != null && actionGuard.getAsBoolean()) {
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
    if (GameViewModel.END_TURN_QUESTION.equals(event.getPropertyName())) {
      SwingThread.run(() -> askBeforeEndTurn((String) event.getNewValue()));
    } else {
      SwingThread.run(this::refresh);
    }
  }

  private void askBeforeEndTurn(String question) {
    if (endTurnConfirm.test(SwingUtilities.getWindowAncestor(this), question)) {
      endTurnController.confirmEndTurn();
    }
  }

  private static boolean askYesOrNo(Window owner, String question) {
    int answer =
        JOptionPane.showConfirmDialog(owner, question, "End Turn", JOptionPane.YES_NO_OPTION);
    return answer == JOptionPane.YES_OPTION;
  }

  private void refresh() {
    String current = viewModel.getCurrentPlayerName();
    turnLabel.setText(current.isEmpty() ? " " : "Current turn: " + current);
    instructionLabel.setText(orSpace(viewModel.getInstruction()));
    showPreviousAction(viewModel.getPreviousAction());
    messageLabel.setText(orSpace(viewModel.getMessage()));
    errorLabel.setText(orSpace(viewModel.getErrorMessage()));

    // Both share one spot under the buttons, so only one shows: the error if there is one.
    boolean error = !viewModel.getErrorMessage().isEmpty();
    errorLabel.setVisible(error);
    messageLabel.setVisible(!error);
  }

  /**
   * Rebuilds the previous action line, with each resource's symbol in front of its amount. Each
   * word gets a label so a long line wraps between words; an amount and its symbol stay together.
   */
  private void showPreviousAction(List<ActionPart> parts) {
    previousLine.removePartsFrom(1);
    Set<JLabel> rowStarts = new HashSet<>();
    for (JLabel label : wordLabels(parts, rowStarts)) {
      if (rowStarts.contains(label)) {
        previousLine.startNewRow();
      }
      previousLine.addPart(label, Font.PLAIN, LINE_SIZE);
    }
    previousLine.revalidate();
  }

  /**
   * Keeps room under "Previous action" for the longest roll there can be: four players with
   * 20-character names, each getting two kinds of resource. A dice number is on two tiles at most,
   * so nobody gets more than two kinds from one roll. That way the text never has to shrink, and
   * the board never moves when a long roll comes up.
   */
  private void reserveRoomForTheLongestRoll() {
    String name = "m".repeat(GameSetupPanel.MAX_NAME_LENGTH);
    List<ActionPart> roll = new ArrayList<>();
    roll.add(ActionPart.words(name + " rolled an 11."));
    roll.add(ActionPart.lineBreak());
    for (int player = 0; player < GameSetupPanel.MAX_PLAYERS; player++) {
      roll.add(ActionPart.words((player == 0 ? "" : ", ") + name + " got "));
      roll.add(ActionPart.resource("8 Lumber", "LUMBER"));
      roll.add(ActionPart.words(" "));
      roll.add(ActionPart.resource("8 Grain", "GRAIN"));
    }
    roll.add(ActionPart.words("."));

    JLabel heading = new JLabel("Previous action: ");
    heading.setFont(heading.getFont().deriveFont(Font.BOLD, LINE_SIZE));
    List<JLabel> longest = new ArrayList<>(List.of(heading));
    Set<JLabel> rowStarts = new HashSet<>();
    for (JLabel label : wordLabels(roll, rowStarts)) {
      label.setFont(label.getFont().deriveFont(Font.PLAIN, LINE_SIZE));
      longest.add(label);
    }
    previousLine.reserveRoomFor(longest, rowStarts);
  }

  /**
   * Turns the pieces of an action into labels: one per word, and one per amount with its
   * resource's symbol.
   *
   * @param parts the pieces
   * @param rowStarts filled with the labels that come right after a line break
   * @return the labels, in order
   */
  private static List<JLabel> wordLabels(List<ActionPart> parts, Set<JLabel> rowStarts) {
    List<JLabel> labels = new ArrayList<>();
    JLabel last = null;
    boolean newRow = false;
    for (ActionPart part : parts) {
      if (part.isLineBreak()) {
        newRow = true;
        last = null;
        continue;
      }
      List<JLabel> made = new ArrayList<>();
      if (part.isResource()) {
        last = new JLabel(part.text(), new ResourceIcon(part.resource()), SwingConstants.LEFT);
        last.setIconTextGap(3);
        made.add(last);
      } else {
        for (String word : part.text().split("(?<= )")) {
          if (word.isBlank() && last != null) {
            // A space on its own stays at the end of the word before it, not at the start of a row.
            last.setText(last.getText() + word);
          } else {
            last = new JLabel(word);
            made.add(last);
          }
        }
      }
      if (newRow && !made.isEmpty()) {
        rowStarts.add(made.get(0));
        newRow = false;
      }
      labels.addAll(made);
    }
    return labels;
  }

  private static String orSpace(String text) {
    return text.isEmpty() ? " " : text;
  }
}
