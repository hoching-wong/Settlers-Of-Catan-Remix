package catan.framework.ui.swing;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import javax.swing.SwingUtilities;

/** Helpers for tests that drive Swing components without showing a window. */
public final class SwingTestSupport {
  private SwingTestSupport() {}

  /** The component with this name below root, or null. */
  public static <T extends Component> T find(Container root, String name, Class<T> type) {
    for (Component c : root.getComponents()) {
      if (name.equals(c.getName()) && type.isInstance(c)) {
        return type.cast(c);
      }
      if (c instanceof Container inner) {
        T found = find(inner, name, type);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  /** Waits for everything already queued on the Swing thread. */
  public static void flush() {
    try {
      SwingUtilities.invokeAndWait(() -> {});
    } catch (InterruptedException | InvocationTargetException e) {
      throw new AssertionError(e);
    }
  }

  /** Presses and releases the left mouse button at one place on a component. */
  public static void click(Component target, int x, int y) {
    drag(target, x, y, x, y);
  }

  /** Presses the left mouse button at one place and releases it at another. */
  static void drag(Component target, int fromX, int fromY, int toX, int toY) {
    target.dispatchEvent(leftButton(target, MouseEvent.MOUSE_PRESSED, fromX, fromY));
    target.dispatchEvent(leftButton(target, MouseEvent.MOUSE_RELEASED, toX, toY));
  }

  private static MouseEvent leftButton(Component target, int event, int x, int y) {
    return new MouseEvent(
        target, event, System.currentTimeMillis(), 0, x, y, 1, false, MouseEvent.BUTTON1);
  }
}
