package catan.framework.ui.swing;

import catan.interfaceadapter.controller.LeaderboardController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * The first screen: the game's title in large gold letters near the top, where the photo behind the
 * menu is red sky, and three buttons stacked in the middle. Play opens the game setup form, Rules
 * opens the rules and Leaderboard opens the leaderboard, each in its own window. It never touches
 * the use cases or entities.
 */
public class StartMenuView extends JPanel {

  /** The size of each menu button, so the three line up as one column. */
  static final Dimension BUTTON_SIZE = new Dimension(220, 44);

  /** The game's name, shown at the top. */
  static final String TITLE = "Catan Remix";

  /** The title's colour: a sunny gold that stands out against the red sky. */
  static final Color TITLE_COLOR = new Color(0xFFE066);

  /** The size of the title's letters. */
  static final float TITLE_SIZE = 64f;

  /** The photo behind the menu, packaged with the program. */
  public static final String BACKGROUND_IMAGE =
      "/images/catan_home_screen_background_by_sergsev_reddit_u-sergsev.png";

  /** Credits the artist of the photo behind the menu. */
  public static final String BACKGROUND_CREDIT = "Background art by sergsev (u/sergsev on Reddit)";

  private static final int BUTTON_GAP = 12;
  private static final int TITLE_TOP_GAP = 40;

  private static final Color TITLE_SHADOW_COLOR = new Color(0x5C, 0x0F, 0x14, 170);
  private static final Color CREDIT_TEXT_COLOR = new Color(0x555555);
  private static final Color CREDIT_BACKGROUND = new Color(0xF7, 0xF5, 0xF0, 215);

  private final JButton playButton = new JButton("Play");
  private final JButton rulesButton = new JButton("Rules");
  private final JButton leaderboardButton = new JButton("Leaderboard");
  private final JPanel credit = createCredit();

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

  /**
   * Puts the title near the top, the Play, Rules and Leaderboard buttons in one column in the
   * middle of the space below it, and the photo credit, once it is shown, in the bottom right
   * corner. The menu is see-through, so a photo painted behind it shows.
   */
  private void buildLayout() {
    setOpaque(false);
    setLayout(new GridBagLayout());
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    JLabel title = new TitleLabel(TITLE);
    title.setName("menuTitle");
    title.setForeground(TITLE_COLOR);
    title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_SIZE));

    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0;
    c.gridy = 0;
    c.weightx = 1;
    c.insets = new Insets(TITLE_TOP_GAP, 0, 0, 0);
    add(title, c);

    // Empty rows above and below the buttons share the spare height, so the column is centred.
    c.gridy++;
    c.weighty = 1;
    c.insets = new Insets(0, 0, 0, 0);
    add(Box.createVerticalStrut(2 * BUTTON_GAP), c);

    c.weighty = 0;
    c.insets = new Insets(BUTTON_GAP / 2, 0, BUTTON_GAP / 2, 0);
    for (JButton button : new JButton[] {playButton, rulesButton, leaderboardButton}) {
      button.setFont(button.getFont().deriveFont(Font.BOLD, 16f));
      button.setPreferredSize(BUTTON_SIZE);
      c.gridy++;
      add(button, c);
    }

    c.gridy++;
    c.weighty = 1;
    c.insets = new Insets(0, 0, 0, 0);
    add(Box.createVerticalStrut(2 * BUTTON_GAP), c);

    c.gridy++;
    c.weighty = 0;
    c.anchor = GridBagConstraints.LAST_LINE_END;
    add(credit, c);
  }

  /** The photo credit: small text on a light rounded chip. It is hidden until it is shown. */
  private static JPanel createCredit() {
    final RoundedPanel chip = new RoundedPanel(10, null);
    chip.setName("backgroundCredit");
    chip.setLayout(new BorderLayout());
    chip.setBackground(CREDIT_BACKGROUND);
    chip.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

    JLabel text = new JLabel(BACKGROUND_CREDIT);
    text.setName("backgroundCreditText");
    UiStyle.styleLabel(text, CREDIT_TEXT_COLOR, Font.PLAIN, 12f);
    chip.add(text, BorderLayout.CENTER);

    chip.setVisible(false);
    return chip;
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

  /** Shows the credit for the photo behind the menu. Call it once the photo is showing. */
  public void showBackgroundCredit() {
    credit.setVisible(true);
  }

  private void showLeaderboard() {
    leaderboardController.show();
    openLeaderboard.accept(windowAround());
  }

  /** The title's text with a soft dark shadow under it, so it is easy to read on the photo. */
  private static final class TitleLabel extends JLabel {
    private static final int SHADOW_OFFSET = 3;

    TitleLabel(String text) {
      super(text, SwingConstants.CENTER);
      // Room for the shadow on every side, so the text stays centred.
      setBorder(
          BorderFactory.createEmptyBorder(
              SHADOW_OFFSET, SHADOW_OFFSET, SHADOW_OFFSET, SHADOW_OFFSET));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
      Graphics2D drawing = (Graphics2D) graphics.create();
      drawing.setRenderingHint(
          RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      drawing.setFont(getFont());

      FontMetrics metrics = drawing.getFontMetrics();
      Insets insets = getInsets();
      int innerWidth = getWidth() - insets.left - insets.right;
      int innerHeight = getHeight() - insets.top - insets.bottom;
      int x = insets.left + (innerWidth - metrics.stringWidth(getText())) / 2;
      int y = insets.top + (innerHeight - metrics.getHeight()) / 2 + metrics.getAscent();

      drawing.setColor(TITLE_SHADOW_COLOR);
      drawing.drawString(getText(), x + SHADOW_OFFSET / 2, y + SHADOW_OFFSET);
      drawing.setColor(getForeground());
      drawing.drawString(getText(), x, y);
      drawing.dispose();
    }
  }
}
