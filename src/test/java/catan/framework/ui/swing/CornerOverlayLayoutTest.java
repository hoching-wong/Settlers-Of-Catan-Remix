package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

/** One component fills the container and a small one sits over its top right corner. */
class CornerOverlayLayoutTest {
  private final CornerOverlayLayout layout = new CornerOverlayLayout();
  private final JPanel container = new JPanel(layout);
  private final JPanel screens = new JPanel();
  private final JButton quit = new JButton("Quit");

  {
    screens.setPreferredSize(new Dimension(500, 400));
    screens.setMinimumSize(new Dimension(300, 200));
    quit.setPreferredSize(new Dimension(80, 30));
    quit.setMinimumSize(new Dimension(80, 30));
    container.add(quit, CornerOverlayLayout.CORNER);
    container.add(screens, CornerOverlayLayout.FILL);
  }

  @Test
  void theFillComponentTakesTheWholeContainer() {
    container.setSize(1000, 700);
    container.doLayout();

    assertEquals(new Rectangle(0, 0, 1000, 700), screens.getBounds());
  }

  @Test
  void theCornerComponentSitsInTheTopRightCornerAtItsPreferredSize() {
    container.setSize(1000, 700);
    container.doLayout();

    assertEquals(new Rectangle(920, 0, 80, 30), quit.getBounds());
  }

  @Test
  void bothStayInsideTheBorder() {
    container.setBorder(BorderFactory.createEmptyBorder(5, 6, 7, 8));
    container.setSize(1000, 700);
    container.doLayout();

    assertEquals(new Rectangle(6, 5, 986, 688), screens.getBounds());
    assertEquals(new Rectangle(912, 5, 80, 30), quit.getBounds());
  }

  @Test
  void theCornerComponentNeverReachesPastTheContainer() {
    container.setSize(50, 20);
    container.doLayout();

    assertEquals(new Rectangle(0, 0, 50, 20), quit.getBounds());
  }

  @Test
  void sizesAreTheBiggerOfTheTwoBecauseTheyOverlap() {
    assertEquals(new Dimension(500, 400), layout.preferredLayoutSize(container));
    assertEquals(new Dimension(300, 200), layout.minimumLayoutSize(container));
  }

  @Test
  void theCornerComponentIsDrawnOnTopBecauseItWasAddedFirst() {
    assertSame(quit, container.getComponent(0));
  }

  @Test
  void findsEachComponentByItsConstraint() {
    assertSame(screens, layout.getLayoutComponent(CornerOverlayLayout.FILL));
    assertSame(quit, layout.getLayoutComponent(CornerOverlayLayout.CORNER));
    assertNull(layout.getLayoutComponent("middle"));
  }

  @Test
  void removingAComponentForgetsIt() {
    container.remove(quit);

    assertNull(layout.getLayoutComponent(CornerOverlayLayout.CORNER));
    assertEquals(new Dimension(500, 400), layout.preferredLayoutSize(container));
  }

  @Test
  void rejectsOtherConstraints() {
    assertThrows(IllegalArgumentException.class, () -> container.add(new JPanel(), "middle"));
  }
}
