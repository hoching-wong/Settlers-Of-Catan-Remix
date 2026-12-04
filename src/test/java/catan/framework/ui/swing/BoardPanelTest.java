package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.BoardFactory;
import catan.interfaceadapter.presenter.GenerateBoardPresenter;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.usecase.boardstate.BoardSnapshot;
import catan.usecase.generateboard.GenerateBoardOutputData;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** The board is drawn as just its tiles, with no background or sea around them. */
class BoardPanelTest {
  private static final int WIDTH = 800;
  private static final int HEIGHT = 700;

  private final BoardViewModel viewModel = new BoardViewModel();
  private final BoardPanel panel = new BoardPanel(viewModel);

  private void showABoard() {
    new GenerateBoardPresenter(viewModel)
        .prepareSuccessView(
            new GenerateBoardOutputData(
                BoardSnapshot.of(BoardFactory.createStandardBoard(new Random(3)), List.of())));
  }

  /** Paints the panel onto a see-through picture. */
  private BufferedImage paint() {
    panel.setSize(WIDTH, HEIGHT);
    BufferedImage picture = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
    Graphics2D drawing = picture.createGraphics();
    panel.paint(drawing);
    drawing.dispose();
    return picture;
  }

  private static boolean isClear(BufferedImage picture, int x, int y) {
    return (picture.getRGB(x, y) >>> 24) == 0;
  }

  @Test
  void theBoardIsSeeThrough() {
    assertFalse(panel.isOpaque());
  }

  @Test
  void withNoBoardNothingIsDrawn() {
    BufferedImage picture = paint();

    for (int x = 0; x < WIDTH; x += 20) {
      for (int y = 0; y < HEIGHT; y += 20) {
        assertTrue(isClear(picture, x, y), "nothing at " + x + ", " + y);
      }
    }
  }

  @Test
  void thereIsNoSeaOrBackgroundAroundTheTiles() {
    showABoard();
    BufferedImage picture = paint();

    // The corners of the panel are outside the tiles, where the sea used to be.
    assertTrue(isClear(picture, 2, 2));
    assertTrue(isClear(picture, WIDTH - 3, 2));
    assertTrue(isClear(picture, 2, HEIGHT - 3));
    assertTrue(isClear(picture, WIDTH - 3, HEIGHT - 3));
    // Beside the middle row of tiles, left of the board.
    assertTrue(isClear(picture, 40, HEIGHT / 2));
  }

  @Test
  void theTilesAreDrawnInTheMiddle() {
    showABoard();
    BufferedImage picture = paint();

    assertFalse(isClear(picture, WIDTH / 2, HEIGHT / 2));
  }

  @Test
  void theTilesNearlyFillTheHeight() {
    showABoard();
    BufferedImage picture = paint();

    int top = 0;
    while (top < HEIGHT && isClear(picture, WIDTH / 2, top)) {
      top++;
    }
    int bottom = HEIGHT - 1;
    while (bottom > 0 && isClear(picture, WIDTH / 2, bottom)) {
      bottom--;
    }

    int margin = HEIGHT / 20;
    assertTrue(top <= margin, "gap above the tiles: " + top);
    assertTrue(HEIGHT - 1 - bottom <= margin, "gap below the tiles: " + (HEIGHT - 1 - bottom));
    assertEquals(top, HEIGHT - 1 - bottom, 2, "centred");
  }

  /** How many pixels of the picture are exactly this colour. */
  private static int count(BufferedImage picture, Color colour) {
    int found = 0;
    for (int x = 0; x < picture.getWidth(); x++) {
      for (int y = 0; y < picture.getHeight(); y++) {
        if (picture.getRGB(x, y) == colour.getRGB()) {
          found++;
        }
      }
    }
    return found;
  }

  @Test
  void theTilesAreDrawnInTheirResourcesChipColours() {
    showABoard();
    BufferedImage picture = paint();

    for (String resource : List.of("LUMBER", "BRICK", "GRAIN", "WOOL", "ORE")) {
      assertTrue(count(picture, UiStyle.resourceColor(resource)) > 1000, resource);
    }
    assertTrue(count(picture, BoardColors.DESERT) > 1000, "the desert and the borders");
  }

  @Test
  void everyTileHasASandBorder() {
    showABoard();
    BufferedImage picture = paint();

    // The standard board has 4 forest tiles, so a quarter of the light green is about one tile.
    int oneTile = count(picture, UiStyle.resourceColor("LUMBER")) / 4;
    int sand = count(picture, BoardColors.HEX_BORDER);

    // The desert is only one tile, so the rest of the sand is the borders around every tile.
    assertTrue(sand > 2 * oneTile, sand + " sand pixels, one tile is about " + oneTile);
  }

  @Test
  void theOldBrightTerrainColoursAreGone() {
    showABoard();
    BufferedImage picture = paint();

    assertEquals(0, count(picture, new Color(0x2E7D32)), "old forest green");
    assertEquals(0, count(picture, new Color(0xC0562B)), "old hills red");
  }
}
