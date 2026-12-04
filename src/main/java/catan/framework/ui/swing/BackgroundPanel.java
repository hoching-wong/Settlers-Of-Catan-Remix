package catan.framework.ui.swing;

import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel.Screen;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Holds the window's content and paints a photo behind it while one screen is showing, such as the
 * start menu. The photo keeps its shape: it is scaled until it covers the whole window and centred,
 * so a little is cut off at two edges instead of it being stretched. On every other screen the
 * panel is plain.
 */
public class BackgroundPanel extends JPanel implements PropertyChangeListener {
  private final ViewManagerModel viewManager;
  private final Screen screen;
  private final BufferedImage image;

  /**
   * Creates the panel with a {@link BorderLayout}.
   *
   * @param viewManager tells which screen is showing
   * @param screen the screen the photo is shown behind
   * @param image the photo, or null to show none
   */
  public BackgroundPanel(ViewManagerModel viewManager, Screen screen, BufferedImage image) {
    super(new BorderLayout());
    this.viewManager = Objects.requireNonNull(viewManager, "viewManager");
    this.screen = Objects.requireNonNull(screen, "screen");
    this.image = image;
    viewManager.addPropertyChangeListener(this);
  }

  /**
   * Loads an image that is packaged with the program.
   *
   * @param resource the image's path inside the program, such as {@code /images/photo.png}
   * @return the image, or null if it is missing or cannot be read
   */
  public static BufferedImage loadImage(String resource) {
    URL url = BackgroundPanel.class.getResource(Objects.requireNonNull(resource, "resource"));
    if (url == null) {
      return null;
    }
    try {
      return ImageIO.read(url);
    } catch (IOException e) {
      return null;
    }
  }

  /** Returns true while the photo is painted, that is while its screen is showing. */
  public boolean isShowingImage() {
    return image != null && viewManager.getActiveScreen() == screen;
  }

  /**
   * Where to draw an image so it covers an area without changing shape: as small as it can be while
   * still filling the area, and centred.
   *
   * @param imageWidth the image's width
   * @param imageHeight the image's height
   * @param width the area's width
   * @param height the area's height
   * @return the image's position and size; it may reach past the area's edges
   */
  static Rectangle coverBounds(int imageWidth, int imageHeight, int width, int height) {
    double scale = Math.max((double) width / imageWidth, (double) height / imageHeight);
    int scaledWidth = (int) Math.ceil(imageWidth * scale);
    int scaledHeight = (int) Math.ceil(imageHeight * scale);
    return new Rectangle(
        (width - scaledWidth) / 2, (height - scaledHeight) / 2, scaledWidth, scaledHeight);
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);
    if (!isShowingImage()) {
      return;
    }

    Rectangle bounds = coverBounds(image.getWidth(), image.getHeight(), getWidth(), getHeight());
    Graphics2D drawing = (Graphics2D) graphics.create();
    drawing.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    drawing.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    drawing.drawImage(image, bounds.x, bounds.y, bounds.width, bounds.height, null);
    drawing.dispose();
  }

  /**
   * Returns false, because the panel's children may overlap, such as the Quit button laid over the
   * screens. Swing then repaints whatever is under a child that changes.
   */
  @Override
  public boolean isOptimizedDrawingEnabled() {
    return false;
  }

  /** Repaints when the screen changes, so the photo appears and disappears with its screen. */
  @Override
  public void propertyChange(PropertyChangeEvent event) {
    SwingThread.run(this::repaint);
  }
}
