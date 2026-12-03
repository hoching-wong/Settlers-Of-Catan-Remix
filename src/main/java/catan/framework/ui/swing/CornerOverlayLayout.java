package catan.framework.ui.swing;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager2;

/**
 * Lays out two components on top of each other: one that fills the container, and a small one in
 * the top right corner over it, such as the Quit button over the screens. The corner component
 * must be added first, so it is drawn on top and gets the clicks. The container should return
 * false from {@code isOptimizedDrawingEnabled()}, because its children overlap.
 */
public class CornerOverlayLayout implements LayoutManager2 {
  /** The constraint for the component that fills the container. */
  public static final String FILL = "fill";

  /** The constraint for the small component in the top right corner. */
  public static final String CORNER = "corner";

  private Component fill;
  private Component corner;

  @Override
  public void addLayoutComponent(Component component, Object constraints) {
    if (FILL.equals(constraints)) {
      fill = component;
    } else if (CORNER.equals(constraints)) {
      corner = component;
    } else {
      throw new IllegalArgumentException(
          "Use CornerOverlayLayout.FILL or CornerOverlayLayout.CORNER, not " + constraints);
    }
  }

  @Override
  public void addLayoutComponent(String name, Component component) {
    addLayoutComponent(component, name);
  }

  @Override
  public void removeLayoutComponent(Component component) {
    if (component == fill) {
      fill = null;
    }
    if (component == corner) {
      corner = null;
    }
  }

  /**
   * Returns the component added with the given constraint.
   *
   * @param constraints {@link #FILL} or {@link #CORNER}
   * @return the component, or null if there is none
   */
  public Component getLayoutComponent(String constraints) {
    if (FILL.equals(constraints)) {
      return fill;
    }
    return CORNER.equals(constraints) ? corner : null;
  }

  @Override
  public Dimension preferredLayoutSize(Container parent) {
    return size(
        parent,
        fill == null ? null : fill.getPreferredSize(),
        corner == null ? null : corner.getPreferredSize());
  }

  @Override
  public Dimension minimumLayoutSize(Container parent) {
    return size(
        parent,
        fill == null ? null : fill.getMinimumSize(),
        corner == null ? null : corner.getMinimumSize());
  }

  @Override
  public Dimension maximumLayoutSize(Container parent) {
    return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
  }

  /** Big enough for whichever of the two is bigger, since they overlap, plus the insets. */
  private static Dimension size(Container parent, Dimension fillSize, Dimension cornerSize) {
    int width = 0;
    int height = 0;
    for (Dimension part : new Dimension[] {fillSize, cornerSize}) {
      if (part != null) {
        width = Math.max(width, part.width);
        height = Math.max(height, part.height);
      }
    }
    Insets insets = parent.getInsets();
    return new Dimension(
        width + insets.left + insets.right, height + insets.top + insets.bottom);
  }

  @Override
  public void layoutContainer(Container parent) {
    Insets insets = parent.getInsets();
    int width = Math.max(0, parent.getWidth() - insets.left - insets.right);
    int height = Math.max(0, parent.getHeight() - insets.top - insets.bottom);

    if (fill != null) {
      fill.setBounds(insets.left, insets.top, width, height);
    }
    if (corner != null) {
      Dimension size = corner.getPreferredSize();
      int cornerWidth = Math.min(size.width, width);
      int cornerHeight = Math.min(size.height, height);
      corner.setBounds(
          insets.left + width - cornerWidth, insets.top, cornerWidth, cornerHeight);
    }
  }

  @Override
  public float getLayoutAlignmentX(Container target) {
    return 0.5f;
  }

  @Override
  public float getLayoutAlignmentY(Container target) {
    return 0.5f;
  }

  @Override
  public void invalidateLayout(Container target) {
    // Nothing is cached.
  }
}
