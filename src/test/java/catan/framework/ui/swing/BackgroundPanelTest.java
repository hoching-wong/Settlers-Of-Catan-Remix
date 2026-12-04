package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel.Screen;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

/** The photo behind the start menu: when it shows and how it is scaled. No window is opened. */
class BackgroundPanelTest {
  private static final Color PHOTO_COLOR = new Color(0xC41E26);
  private static final Color PLAIN_COLOR = new Color(0x123456);

  private final ViewManagerModel viewManager = new ViewManagerModel();

  /** A photo in one colour, so a painted pixel shows whether the photo was drawn. */
  private static BufferedImage photo(int width, int height) {
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    Graphics2D drawing = image.createGraphics();
    drawing.setColor(PHOTO_COLOR);
    drawing.fillRect(0, 0, width, height);
    drawing.dispose();
    return image;
  }

  /** The colour of one pixel once the panel is painted at the given size. */
  private static Color paintedPixel(BackgroundPanel panel, int width, int height, int x, int y) {
    panel.setBackground(PLAIN_COLOR);
    panel.setSize(width, height);
    BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    Graphics2D drawing = canvas.createGraphics();
    panel.paint(drawing);
    drawing.dispose();
    return new Color(canvas.getRGB(x, y));
  }

  // ---- scaling ----

  @Test
  void aWiderAreaScalesThePhotoToItsWidthAndCutsTheTopAndBottom() {
    Rectangle bounds = BackgroundPanel.coverBounds(1920, 1080, 2400, 1000);

    assertEquals(new Rectangle(0, -175, 2400, 1350), bounds);
  }

  @Test
  void aTallerAreaScalesThePhotoToItsHeightAndCutsTheSides() {
    Rectangle bounds = BackgroundPanel.coverBounds(1920, 1080, 1200, 860);

    assertEquals(860, bounds.height);
    assertTrue(bounds.width >= 1200, "covers the whole width");
    assertEquals((1200 - bounds.width) / 2, bounds.x, "centred");
    assertEquals(0, bounds.y);
  }

  @Test
  void aSmallPhotoIsEnlargedToCoverABigWindow() {
    Rectangle bounds = BackgroundPanel.coverBounds(100, 50, 1000, 800);

    assertTrue(bounds.width >= 1000 && bounds.height >= 800, "covers the whole window");
    assertEquals(2.0, (double) bounds.width / bounds.height, 0.01, "keeps its shape");
  }

  @Test
  void anAreaTheSameShapeShowsAllOfThePhoto() {
    assertEquals(
        new Rectangle(0, 0, 1280, 720), BackgroundPanel.coverBounds(1920, 1080, 1280, 720));
  }

  // ---- when it shows ----

  @Test
  void theStartMenuShowsThePhoto() {
    BackgroundPanel panel = new BackgroundPanel(viewManager, Screen.START_MENU, photo(16, 9));

    assertTrue(panel.isShowingImage());
    assertEquals(PHOTO_COLOR, paintedPixel(panel, 200, 100, 5, 5));
  }

  @Test
  void otherScreensArePlain() {
    BackgroundPanel panel = new BackgroundPanel(viewManager, Screen.START_MENU, photo(16, 9));

    viewManager.setActiveScreen(Screen.GAME);

    assertFalse(panel.isShowingImage());
    assertEquals(PLAIN_COLOR, paintedPixel(panel, 200, 100, 5, 5));
  }

  @Test
  void thePhotoComesBackWithTheStartMenu() {
    BackgroundPanel panel = new BackgroundPanel(viewManager, Screen.START_MENU, photo(16, 9));

    viewManager.setActiveScreen(Screen.GAME);
    viewManager.setActiveScreen(Screen.START_MENU);

    assertTrue(panel.isShowingImage());
  }

  @Test
  void withoutAPhotoThePanelIsPlain() {
    BackgroundPanel panel = new BackgroundPanel(viewManager, Screen.START_MENU, null);

    assertFalse(panel.isShowingImage());
    assertEquals(PLAIN_COLOR, paintedPixel(panel, 200, 100, 5, 5));
  }

  @Test
  void thePhotoCoversEveryCorner() {
    BackgroundPanel panel = new BackgroundPanel(viewManager, Screen.START_MENU, photo(16, 9));

    assertEquals(PHOTO_COLOR, paintedPixel(panel, 300, 600, 0, 0));
    assertEquals(PHOTO_COLOR, paintedPixel(panel, 300, 600, 299, 599));
  }

  @Test
  void usesABorderLayout() {
    BackgroundPanel panel = new BackgroundPanel(viewManager, Screen.START_MENU, null);

    assertTrue(panel.getLayout() instanceof BorderLayout);
  }

  // ---- loading ----

  @Test
  void loadsTheStartMenuPhoto() {
    BufferedImage image = BackgroundPanel.loadImage(StartMenuView.BACKGROUND_IMAGE);

    assertNotNull(image);
    assertEquals(1920, image.getWidth());
    assertEquals(1080, image.getHeight());
  }

  @Test
  void aMissingImageLoadsAsNull() {
    assertNull(BackgroundPanel.loadImage("/images/no-such-image.png"));
  }

  @Test
  void rejectsNulls() {
    assertThrows(
        NullPointerException.class, () -> new BackgroundPanel(null, Screen.START_MENU, null));
    assertThrows(NullPointerException.class, () -> new BackgroundPanel(viewManager, null, null));
    assertThrows(NullPointerException.class, () -> BackgroundPanel.loadImage(null));
  }
}
