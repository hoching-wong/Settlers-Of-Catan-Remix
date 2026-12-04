package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.presenter.LongestRoadPresenter;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import catan.usecase.longestroad.LongestRoadOutputData;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** Tests for LongestRoadPanel. */
class LongestRoadPanelTest {

  /**
   * Finds a named component recursively within the panel.
   *
   * @param component the component to inspect
   * @param name the expected component name
   * @return the matching component, or null if not found
   */
  private Component findNamedComponent(Component component, String name) {
    if (name.equals(component.getName())) {
      return component;
    }

    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        Component found = findNamedComponent(child, name);

        if (found != null) {
          return found;
        }
      }
    }

    return null;
  }

  /**
   * Finds a label recursively using its displayed text.
   *
   * @param component the component to inspect
   * @param text the expected label text
   * @return the matching label, or null if not found
   */
  private JLabel findLabelByText(Component component, String text) {
    if (component instanceof JLabel label && text.equals(label.getText())) {
      return label;
    }

    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        JLabel found = findLabelByText(child, text);

        if (found != null) {
          return found;
        }
      }
    }

    return null;
  }

  /**
   * Checks the text of a named label.
   *
   * @param panel the panel to inspect
   * @param name the expected component name
   * @param expected the expected label text
   */
  private void assertLabelValue(LongestRoadPanel panel, String name, String expected) {
    Component component = findNamedComponent(panel, name);

    assertNotNull(component);
    assertTrue(component instanceof JLabel);
    assertEquals(expected, ((JLabel) component).getText());
  }

  /**
   * Checks all displayed Longest Road information.
   *
   * @param panel the panel to inspect
   * @param holder the expected holder
   * @param length the expected road length
   * @param bonus the expected victory point bonus
   */
  private void assertLongestRoadStatus(
      LongestRoadPanel panel, String holder, String length, String bonus) {
    assertLabelValue(panel, "longest-road-holder", holder);
    assertLabelValue(panel, "longest-road-length", length);
    assertLabelValue(panel, "longest-road-bonus", bonus);
  }

  /**
   * Waits for pending Swing GUI updates to complete.
   *
   * @throws Exception if the event dispatch thread operation fails
   */
  private void flushSwingEvents() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      // Wait for pending GUI updates.
    });
  }

  @Test
  void initialStateShowsNoHolder() {
    LongestRoadPanel panel = new LongestRoadPanel(new LongestRoadViewModel());

    assertLongestRoadStatus(panel, "None", "-", "0 VP");
  }

  @Test
  void updateDisplaysHolderInformation() throws Exception {
    LongestRoadViewModel viewModel = new LongestRoadViewModel();
    LongestRoadPanel panel = new LongestRoadPanel(viewModel);

    viewModel.updateState("Alice", 6);
    flushSwingEvents();

    assertLongestRoadStatus(panel, "Alice", "6", "+2 VP");
  }

  @Test
  void updateWithNullHolderShowsNoHolder() throws Exception {
    LongestRoadViewModel viewModel = new LongestRoadViewModel();
    final LongestRoadPanel panel = new LongestRoadPanel(viewModel);

    viewModel.updateState("Alice", 6);
    flushSwingEvents();

    viewModel.updateState(null, 0);
    flushSwingEvents();

    assertLongestRoadStatus(panel, "None", "-", "0 VP");
  }

  @Test
  void updateReplacesPreviousHolder() throws Exception {
    LongestRoadViewModel viewModel = new LongestRoadViewModel();
    final LongestRoadPanel panel = new LongestRoadPanel(viewModel);

    viewModel.updateState("Alice", 5);
    flushSwingEvents();

    viewModel.updateState("Bob", 7);
    flushSwingEvents();

    assertLongestRoadStatus(panel, "Bob", "7", "+2 VP");
  }

  @Test
  void panelContainsRequiredLabels() {
    LongestRoadPanel panel = new LongestRoadPanel(new LongestRoadViewModel());

    assertTrue(findNamedComponent(panel, "longest-road-holder") instanceof JLabel);

    assertTrue(findNamedComponent(panel, "longest-road-length") instanceof JLabel);

    assertTrue(findNamedComponent(panel, "longest-road-bonus") instanceof JLabel);
  }

  @Test
  void panelDisplaysExistingViewModelState() {
    LongestRoadViewModel viewModel = new LongestRoadViewModel();

    viewModel.updateState("Alice", 6);

    LongestRoadPanel panel = new LongestRoadPanel(viewModel);

    assertLongestRoadStatus(panel, "Alice", "6", "+2 VP");
  }

  @Test
  void presenterUpdatesPanelThroughViewModel() throws Exception {
    LongestRoadViewModel viewModel = new LongestRoadViewModel();
    LongestRoadPresenter presenter = new LongestRoadPresenter(viewModel);
    LongestRoadPanel panel = new LongestRoadPanel(viewModel);

    presenter.present(new LongestRoadOutputData("Bob", 7));
    flushSwingEvents();

    assertLongestRoadStatus(panel, "Bob", "7", "+2 VP");
  }

  @Test
  void panelRejectsNullViewModel() {
    assertThrows(NullPointerException.class, () -> new LongestRoadPanel(null));
  }

  @Test
  void updatesImmediatelyOnEventDispatchThread() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      LongestRoadViewModel viewModel = new LongestRoadViewModel();
      LongestRoadPanel panel = new LongestRoadPanel(viewModel);

      viewModel.updateState("Alice", 6);

      assertLongestRoadStatus(panel, "Alice", "6", "+2 VP");

      viewModel.updateState(null, 0);

      assertLongestRoadStatus(panel, "None", "-", "0 VP");
    });
  }

  @Test
  void ignoresUnrelatedPropertyChangeEvents() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      AtomicInteger holderReads = new AtomicInteger();

      LongestRoadViewModel viewModel =
          new LongestRoadViewModel() {
            @Override
            public String getHolderName() {
              holderReads.incrementAndGet();
              return super.getHolderName();
            }
          };

      viewModel.updateState("Alice", 6);

      LongestRoadPanel panel = new LongestRoadPanel(viewModel);

      holderReads.set(0);

      panel.propertyChange(new PropertyChangeEvent(viewModel, "unrelated", null, "changed"));

      assertEquals(0, holderReads.get());
      assertLongestRoadStatus(panel, "Alice", "6", "+2 VP");
    });
  }

  @Test
  void paintsRoundedPanelBackground() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      LongestRoadPanel panel = new LongestRoadPanel(new LongestRoadViewModel());

      panel.setSize(320, 150);

      BufferedImage image = new BufferedImage(320, 150, BufferedImage.TYPE_INT_ARGB);

      Graphics2D graphics = image.createGraphics();

      try {
        panel.paintComponent(graphics);
      } finally {
        graphics.dispose();
      }

      assertEquals(Color.WHITE.getRGB(), image.getRGB(160, 75));
    });
  }

  @Test
  void chainIconHasCorrectSizeAndPaints() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      LongestRoadPanel panel = new LongestRoadPanel(new LongestRoadViewModel());

      JLabel title = findLabelByText(panel, "Longest Road");

      assertNotNull(title);

      Icon icon = title.getIcon();

      assertNotNull(icon);
      assertEquals(24, icon.getIconWidth());
      assertEquals(24, icon.getIconHeight());

      BufferedImage image = new BufferedImage(28, 28, BufferedImage.TYPE_INT_ARGB);

      Graphics2D graphics = image.createGraphics();

      try {
        icon.paintIcon(title, graphics, 2, 2);
      } finally {
        graphics.dispose();
      }

      int[] pixels = image.getRGB(0, 0, 28, 28, null, 0, 28);

      assertTrue(Arrays.stream(pixels).anyMatch(pixel -> (pixel >>> 24) != 0));
    });
  }

  @Test
  void reservingWidthMakesRoomForTheLongestName() throws Exception {
    LongestRoadViewModel viewModel = new LongestRoadViewModel();
    LongestRoadPanel panel = new LongestRoadPanel(viewModel);
    int widthWithNone = panel.getPreferredSize().width;

    panel.reserveWidthFor(List.of("Ann", "WWWWWWWWWWWWWWWWWWWW"));
    int reservedWidth = panel.getPreferredSize().width;
    assertTrue(reservedWidth > widthWithNone);

    for (String holder : Arrays.asList("WWWWWWWWWWWWWWWWWWWW", "Ann", null)) {
      viewModel.updateState(holder, 6);
      flushSwingEvents();
      assertEquals(holderOrNone(holder), holderText(panel));
      assertEquals(reservedWidth, panel.getPreferredSize().width, "holder " + holder);
    }
  }

  @Test
  void theWidthDoesNotChangeWhenShortNamesTakeLongestRoad() throws Exception {
    LongestRoadViewModel viewModel = new LongestRoadViewModel();
    LongestRoadPanel panel = new LongestRoadPanel(viewModel);
    panel.reserveWidthFor(List.of("Al", "Bo"));
    int width = panel.getPreferredSize().width;

    for (String holder : Arrays.asList("Al", "Bo", null)) {
      viewModel.updateState(holder, 5);
      flushSwingEvents();
      assertEquals(holderOrNone(holder), holderText(panel));
      assertEquals(width, panel.getPreferredSize().width, "holder " + holder);
    }
  }

  private static String holderOrNone(String holder) {
    return holder == null ? "None" : holder;
  }

  private String holderText(LongestRoadPanel panel) {
    return ((JLabel) findNamedComponent(panel, "longest-road-holder")).getText();
  }

  @Test
  void fixedSizeIsKeptWhateverIsReserved() {
    LongestRoadPanel panel = new LongestRoadPanel(new LongestRoadViewModel());
    panel.setPreferredSize(new Dimension(320, 150));

    panel.reserveWidthFor(List.of("WWWWWWWWWWWWWWWWWWWW"));

    assertEquals(new Dimension(320, 150), panel.getPreferredSize());
  }

  @Test
  void reservingRejectsNull() {
    LongestRoadPanel panel = new LongestRoadPanel(new LongestRoadViewModel());
    assertThrows(NullPointerException.class, () -> panel.reserveWidthFor(null));
    assertThrows(
        NullPointerException.class, () -> panel.reserveWidthFor(Arrays.asList("Ann", null)));
  }
}
