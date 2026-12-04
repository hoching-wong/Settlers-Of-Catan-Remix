package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.viewmodel.BoardPoint;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.EdgeView;
import catan.interfaceadapter.viewmodel.VertexView;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Players can be told apart by number, on the board and in the player panel. */
class PlayerBadgeTest {

  private static BufferedImage paintIcon(int playerIndex) {
    PlayerBadge badge = new PlayerBadge(playerIndex);
    BufferedImage picture =
        new BufferedImage(badge.getIconWidth(), badge.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = picture.createGraphics();
    badge.paintIcon(null, g, 0, 0);
    g.dispose();
    return picture;
  }

  /** Where the picture is dark, so the colours themselves do not count. */
  private static boolean[] darkPixels(BufferedImage picture) {
    boolean[] dark = new boolean[picture.getWidth() * picture.getHeight()];
    for (int i = 0; i < dark.length; i++) {
      Color c = new Color(picture.getRGB(i % picture.getWidth(), i / picture.getWidth()), true);
      dark[i] = c.getAlpha() > 200 && c.getRed() + c.getGreen() + c.getBlue() < 150;
    }
    return dark;
  }

  private static double luminance(Color c) {
    double[] parts = {c.getRed() / 255.0, c.getGreen() / 255.0, c.getBlue() / 255.0};
    for (int i = 0; i < 3; i++) {
      parts[i] = parts[i] <= 0.03928 ? parts[i] / 12.92 : Math.pow((parts[i] + 0.055) / 1.055, 2.4);
    }
    return 0.2126 * parts[0] + 0.7152 * parts[1] + 0.0722 * parts[2];
  }

  /** The board with one road, settlement or city on it and no tiles, in black and clear only. */
  private static boolean[] paintPiece(String building, int owner) {
    BoardViewModel viewModel = new BoardViewModel();
    BoardPoint left = new BoardPoint(-0.5, 0);
    BoardPoint right = new BoardPoint(0.5, 0);
    if (building == null) {
      viewModel.getState().setEdges(List.of(new EdgeView(0, left, right, owner)));
    } else {
      viewModel
          .getState()
          .setVertices(List.of(new VertexView(0, new BoardPoint(0, 0), building, owner)));
    }
    BoardPanel panel = new BoardPanel(viewModel);
    panel.setSize(800, 700);
    BufferedImage picture = new BufferedImage(800, 700, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = picture.createGraphics();
    panel.paint(g);
    g.dispose();
    return darkPixels(picture);
  }

  @Test
  void numbersFollowTheTurnOrder() {
    assertEquals("1", PlayerBadge.number(0));
    assertEquals("4", PlayerBadge.number(3));
  }

  @Test
  void theNumberIsEasyToReadOnEveryPlayerColour() {
    for (int player = 0; player < 4; player++) {
      double light = luminance(UiStyle.playerColor(player)) + 0.05;
      double dark = luminance(PlayerBadge.NUMBER_COLOR) + 0.05;
      // 4.5 to 1 is what the WCAG accessibility guidelines ask for.
      assertTrue(light / dark >= 4.5, "player " + (player + 1) + ": " + light / dark);
    }
  }

  @Test
  void everyBadgeLooksDifferentWithoutItsColour() {
    for (int a = 0; a < 4; a++) {
      for (int b = a + 1; b < 4; b++) {
        assertFalse(
            Arrays.equals(darkPixels(paintIcon(a)), darkPixels(paintIcon(b))), a + " and " + b);
      }
    }
  }

  @Test
  void everyPieceLooksDifferentForEachPlayerWithoutItsColour() {
    for (String building : new String[] {null, "SETTLEMENT", "CITY"}) {
      for (int a = 0; a < 4; a++) {
        for (int b = a + 1; b < 4; b++) {
          assertFalse(
              Arrays.equals(paintPiece(building, a), paintPiece(building, b)),
              (building == null ? "ROAD" : building) + " of " + a + " and " + b);
        }
      }
    }
  }
}
