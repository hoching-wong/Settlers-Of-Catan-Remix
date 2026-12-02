package catan.framework.ui.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/** A modal window that shows the game rules. Create one each time it is needed. */
public class RulesDialog extends JDialog {
  /** The window title. */
  public static final String TITLE = "Game Rules";

  /** The rules as shown to the players, summarised from the README. */
  public static final String RULES =
      """
      SETUP
      - 2 to 4 players, each with a different name.
      - Pick a city. Its current weather gives one resource a bonus for the whole game.
      - Players place one settlement and then one road next to it, in snake order:
        forward, then backward (for 3 players: P1, P2, P3, P3, P2, P1).
      - Setup placements are free. Your second settlement gives you 1 resource
        for each resource tile next to it.

      YOUR TURN
      1. Roll the dice.
      2. Every tile with the rolled number produces: 1 resource for each settlement
         and 2 for each city next to it. A roll of 7 produces nothing.
      3. Build as much as you can afford, then end your turn.

      BUILDING COSTS
      - Road: 1 Lumber + 1 Brick. It must connect to your roads or buildings.
      - Settlement: 1 Lumber + 1 Brick + 1 Grain + 1 Wool. It must touch your road.
      - City: 2 Grain + 3 Ore. Upgrades one of your own settlements.
      - A settlement or city must be at least 2 edges from every other one,
        whoever owns it.

      WEATHER BONUS
      - Sunny: Lumber x2. Cloudy: Brick x2. Rainy: Grain x2.
        Snowy: Wool x2. Stormy: Ore x2. Fog: no bonus.
      - The bonus doubles only that resource, and only when its tile is rolled.
      - If the weather cannot be loaded, production is normal.

      RESOURCE SHOP
      - On your turn, after rolling, trade 4 of one resource for 1 of a different resource.
      - You can trade as many times as you can afford. Weather does not change the rate.
      - Only the current player can trade, and not during setup or after the game ends.

      LONGEST ROAD
      - You need an unbroken road of at least 5 segments to get the bonus of 2 points.
      - Each road segment counts once. An opponent's settlement or city breaks a road.
      - A strictly longer road takes the bonus. A tie keeps it with the current holder.
      - If players tie for the longest road and none of them holds it, nobody gets it.
      - If nobody has a road of at least 5 segments, nobody holds the bonus.

      WINNING
      - Settlement = 1 point, city = 2 points, Longest Road = 2 points.
      - The first player to reach 10 points wins straight away.
      """;

  /**
   * Creates the dialog without showing it.
   *
   * @param owner the window it opens over, or null
   */
  public RulesDialog(Window owner) {
    super(owner, TITLE, ModalityType.APPLICATION_MODAL);

    // The same heading style as the leaderboard.
    JLabel heading = new JLabel(TITLE, SwingConstants.CENTER);
    heading.setName("rulesTitle");
    heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
    heading.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));

    JTextArea text = new JTextArea(RULES);
    text.setName("rulesText");
    text.setEditable(false);
    text.setLineWrap(true);
    text.setWrapStyleWord(true);
    text.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    text.setCaretPosition(0);
    JScrollPane scroll = new JScrollPane(text);
    scroll.setPreferredSize(new Dimension(620, 480));

    JButton close = new JButton("Close");
    close.setName("close");
    close.addActionListener(event -> dispose());
    JPanel buttons = new JPanel();
    buttons.add(close);

    setLayout(new BorderLayout());
    add(heading, BorderLayout.NORTH);
    add(scroll, BorderLayout.CENTER);
    add(buttons, BorderLayout.SOUTH);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    getRootPane().setDefaultButton(close);
    // A fixed size: no resizing from the edges and no zoom button.
    setResizable(false);
    pack();
    setLocationRelativeTo(owner);
  }

  /** Shows the dialog and waits until the player closes it. */
  public void open() {
    setVisible(true);
  }
}
