package catan.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import catan.framework.persistence.InMemoryGameRepository;
import catan.framework.ui.swing.QuitBar;
import catan.framework.ui.swing.ScreenSwitcher;
import catan.usecase.port.FakeWinRecordRepository;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComponent;
import org.junit.jupiter.api.Test;

/** The window content: the Quit bar on top of the screens, built without opening a window. */
class AppBuilderQuitTest {
  private int quits;
  private final JComponent content =
      new AppBuilder(
              new Random(5),
              city -> 0,
              new InMemoryGameRepository(),
              new FakeWinRecordRepository(),
              Runnable::run)
          .buildContent(() -> quits++);

  private static JButton findButton(Container root, String name) {
    for (Component c : root.getComponents()) {
      if (name.equals(c.getName()) && c instanceof JButton button) {
        return button;
      }
      if (c instanceof Container inner) {
        JButton found = findButton(inner, name);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  @Test
  void theQuitBarSitsAboveTheScreens() {
    BorderLayout layout = (BorderLayout) content.getLayout();

    assertNotNull(layout.getLayoutComponent(BorderLayout.NORTH));
    assertEquals(QuitBar.class, layout.getLayoutComponent(BorderLayout.NORTH).getClass());
    assertEquals(ScreenSwitcher.class, layout.getLayoutComponent(BorderLayout.CENTER).getClass());
  }

  @Test
  void quitOnTheStartMenuClosesTheProgram() {
    JButton quit = findButton(content, "quit");

    assertNotNull(quit);
    quit.doClick();

    assertEquals(1, quits);
  }
}
