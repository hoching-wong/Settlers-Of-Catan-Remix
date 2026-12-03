package catan.framework.ui.swing;

import catan.interfaceadapter.controller.LeaderboardController;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * The first screen: the game's title and three buttons stacked in the middle. Play opens the game
 * setup form, Rules opens the rules and Leaderboard opens the leaderboard, each in its own window.
 * It never touches the use cases or entities.
 */
public class StartMenuView extends JPanel {

  /** The size of each menu button, so the three line up as one column. */
  static final Dimension BUTTON_SIZE = new Dimension(220, 44);

  private static final int BUTTON_GAP = 12;

  private final JButton playButton = new JButton("Play");
  private final JButton rulesButton = new JButton("Rules");
  private final JButton leaderboardButton = new JButton("Leaderboard");

  private Consumer<Window> openSetup;
  private Consumer<Window> openRules = window -> new RulesDialog(window).open();
  private LeaderboardController leaderboardController;
  private Consumer<Window> openLeaderboard;

  /**
   * Creates the menu.
   *
   * @param setupPanel the game setup form that Play opens
   */
  public StartMenuView(GameSetupPanel setupPanel) {
    Objects.requireNonNull(setupPanel, "setupPanel");
    openSetup = window -> new GameSetupDialog(window, setupPanel).open();

    playButton.setName("play");
    playButton.addActionListener(event -> openSetup.accept(windowAround()));

    rulesButton.setName("rules");
    rulesButton.addActionListener(event -> openRules.accept(windowAround()));

    leaderboardButton.setName("leaderboard");
    leaderboardButton.setVisible(false);
    leaderboardButton.addActionListener(event -> showLeaderboard());

    buildLayout();
  }

  /** Puts the title and the Play, Rules and Leaderboard buttons in one column in the middle. */
  private void buildLayout() {
    setLayout(new GridBagLayout());
    setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

    JLabel title = new JLabel("Settlers of Catan Remix", SwingConstants.CENTER);
    title.setName("menuTitle");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));

    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0;
    c.gridy = 0;
    c.insets = new Insets(0, 0, 2 * BUTTON_GAP, 0);
    add(title, c);

    c.insets = new Insets(BUTTON_GAP / 2, 0, BUTTON_GAP / 2, 0);
    for (JButton button : new JButton[] {playButton, rulesButton, leaderboardButton}) {
      button.setFont(button.getFont().deriveFont(Font.BOLD, 16f));
      button.setPreferredSize(BUTTON_SIZE);
      c.gridy++;
      add(button, c);
    }
  }

  /** Returns the window the menu is in, or null if it is not in one. */
  private Window windowAround() {
    return SwingUtilities.getWindowAncestor(this);
  }

  /**
   * Changes how the game setup form is opened. Tests use this so no modal window blocks them.
   *
   * @param openDialog opens the setup form over the given window (null if there is none)
   */
  public void setSetupOpener(Consumer<Window> openDialog) {
    this.openSetup = Objects.requireNonNull(openDialog, "openDialog");
  }

  /**
   * Changes how the rules dialog is opened. Tests use this so no modal window blocks them.
   *
   * @param openDialog opens the rules over the given window (null if there is none)
   */
  void setRulesOpener(Consumer<Window> openDialog) {
    this.openRules = Objects.requireNonNull(openDialog, "openDialog");
  }

  /**
   * Turns on the Leaderboard button. Pressing it loads the leaderboard first and then opens the
   * dialog.
   *
   * @param controller loads the leaderboard into its view model
   * @param openDialog opens the leaderboard dialog over the given window (null if there is none)
   */
  public void setLeaderboard(LeaderboardController controller, Consumer<Window> openDialog) {
    this.leaderboardController = Objects.requireNonNull(controller, "controller");
    this.openLeaderboard = Objects.requireNonNull(openDialog, "openDialog");
    leaderboardButton.setVisible(true);
  }

  private void showLeaderboard() {
    leaderboardController.show();
    openLeaderboard.accept(windowAround());
  }
}
