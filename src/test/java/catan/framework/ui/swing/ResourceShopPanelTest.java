package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.controller.ResourceShopController;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.GameStatusViewModel.PlayerStatus;
import catan.interfaceadapter.viewmodel.ResourceShopViewModel;
import catan.usecase.resourceshop.ResourceShopInputData;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the resource shop panel and its responses to view model updates. */
class ResourceShopPanelTest {

  private final List<ResourceShopInputData> receivedInputs = new ArrayList<>();

  private final ResourceShopController controller = new ResourceShopController(receivedInputs::add);

  private final ResourceShopViewModel viewModel = new ResourceShopViewModel(4, 1);

  private final GameStatusViewModel statusViewModel = new GameStatusViewModel();

  private final PlayerStatus alice = new PlayerStatus("Alice", 2, Map.of("BRICK", 8, "LUMBER", 1));

  private final PlayerStatus bob = new PlayerStatus("Bob", 2, Map.of("GRAIN", 5, "ORE", 3));

  private ResourceShopPanel panel;

  @BeforeEach
  void setUp() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      statusViewModel.setStatus(List.of(alice, bob), "Alice", "", "");

      panel = new ResourceShopPanel(controller, viewModel, statusViewModel);
    });
  }

  @Test
  void displaysShopTitleAndExchangeRate() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      assertNotNull(findLabel(panel, "Resource Shop"));
      assertNotNull(findLabel(panel, "Exchange Rate: 4 : 1"));
      assertNotNull(findLabel(panel, "Give (4)"));
      assertNotNull(findLabel(panel, "Receive (1)"));
    });
  }

  @Test
  void displaysCurrentPlayerAndResourceCounts() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      assertNotNull(findLabel(panel, "Current Player: Alice"));

      assertEquals("1", resourceCount("Lumber"));
      assertEquals("8", resourceCount("Brick"));
      assertEquals("0", resourceCount("Grain"));
      assertEquals("0", resourceCount("Wool"));
      assertEquals("0", resourceCount("Ore"));
    });
  }

  @Test
  void displaysIconsForAllResources() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      for (String resource : List.of("Lumber", "Brick", "Grain", "Wool", "Ore")) {
        JPanel card = findResourceCard(resource);

        final BorderLayout layout = (BorderLayout) card.getLayout();

        JLabel iconLabel = (JLabel) layout.getLayoutComponent(BorderLayout.NORTH);

        assertNotNull(iconLabel);
        assertNotNull(iconLabel.getIcon());
      }
    });
  }

  @Test
  void displaysIconsInBothResourceSelectionBoxes() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JComboBox<?> offeredBox = findComboBox("offeredResource");
      JComboBox<?> requestedBox = findComboBox("requestedResource");

      assertResourceRenderer(offeredBox);
      assertResourceRenderer(requestedBox);
    });
  }

  @Test
  void sendsSelectedResourcesToController() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      findComboBox("offeredResource").setSelectedItem("BRICK");
      findComboBox("requestedResource").setSelectedItem("LUMBER");

      exchangeButton().doClick();

      assertEquals(List.of(new ResourceShopInputData("BRICK", "LUMBER")), receivedInputs);
    });
  }

  @Test
  void displaysSuccessfulExchangeMessage() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      viewModel.setSuccess("Successfully exchanged 4 Brick for 1 Lumber.");

      assertNotNull(findLabel(panel, "Successfully exchanged 4 Brick for 1 Lumber."));
    });
  }

  @Test
  void displaysFailedExchangeMessage() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      viewModel.setError("Insufficient resources.");

      assertNotNull(findLabel(panel, "Insufficient resources."));
    });
  }

  @Test
  void longMessageWrapsWithoutWideningTheShop() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final int width = panel.getPreferredSize().width;
      final String message =
          "You do not have enough resources for this exchange. Collect more and try again.";

      viewModel.setError(message);

      JLabel label = findLabelContaining(panel, message);
      assertNotNull(label);
      assertTrue(label.getText().startsWith("<html>"));
      assertEquals(width, panel.getPreferredSize().width);
    });
  }

  @Test
  void notEnoughResourcesMessageFitsInTheShop() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final String message = "You do not have enough resources for this exchange.";
      final int width = panel.getPreferredSize().width;
      viewModel.setError(message);
      panel.setSize(panel.getPreferredSize());
      layOutAll(panel);

      JLabel label = findLabelContaining(panel, message);
      assertNotNull(label);
      assertEquals(width, panel.getPreferredSize().width);
      assertTrue(label.getWidth() >= label.getPreferredSize().width, "the message is cut off");
    });
  }

  @Test
  void clearingTheMessageLeavesTheLabelEmpty() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      viewModel.setError("You do not have enough resources for this exchange. Collect more.");
      viewModel.reset();

      assertNull(findLabelContaining(panel, "enough resources"));
    });
  }

  @Test
  void exchangeButtonIsOnlyAsWideAsItsText() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      panel.setSize(panel.getPreferredSize());
      layOutAll(panel);

      JButton button = (JButton) findNamed(panel, "exchangeResources");
      assertEquals(button.getPreferredSize().width, button.getWidth());
      assertTrue(button.getWidth() < button.getParent().getWidth(), "not stretched");

      int middle = button.getParent().getWidth() / 2;
      assertTrue(Math.abs(button.getX() + button.getWidth() / 2 - middle) <= 1, "centred");
    });
  }

  @Test
  void replacesPreviousMessageAfterAnotherExchange() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      viewModel.setError("Insufficient resources.");
      viewModel.setSuccess("Exchange successful.");

      assertNull(findLabel(panel, "Insufficient resources."));
      assertNotNull(findLabel(panel, "Exchange successful."));

      viewModel.setError("Invalid exchange.");

      assertNull(findLabel(panel, "Exchange successful."));
      assertNotNull(findLabel(panel, "Invalid exchange."));
    });
  }

  @Test
  void updatesResourceCountsAfterExchange() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      PlayerStatus updatedAlice = new PlayerStatus("Alice", 2, Map.of("BRICK", 4, "LUMBER", 2));

      statusViewModel.setStatus(List.of(updatedAlice, bob), "Alice", "", "");

      assertEquals("4", resourceCount("Brick"));
      assertEquals("2", resourceCount("Lumber"));
    });
  }

  @Test
  void displaysNextPlayersResourcesWhenTurnChanges() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      statusViewModel.setStatus(List.of(alice, bob), "Bob", "", "");

      assertNotNull(findLabel(panel, "Current Player: Bob"));
      assertNull(findLabel(panel, "Current Player: Alice"));

      assertEquals("0", resourceCount("Brick"));
      assertEquals("0", resourceCount("Lumber"));
      assertEquals("5", resourceCount("Grain"));
      assertEquals("3", resourceCount("Ore"));
    });
  }

  @Test
  void displaysZeroResourcesWhenNoCurrentPlayerExists() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      statusViewModel.setStatus(List.of(), "", "", "");

      for (String resource : List.of("Lumber", "Brick", "Grain", "Wool", "Ore")) {
        assertEquals("0", resourceCount(resource));
      }
    });
  }

  @Test
  void clearsPreviousMessageBeforeOpeningShop() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      viewModel.setSuccess("Exchange successful.");

      panel.prepareForDisplay();

      assertNull(findLabel(panel, "Exchange successful."));
      assertEquals("", viewModel.getSuccessMessage());
      assertEquals("", viewModel.getErrorMessage());
    });
  }

  @Test
  void ignoresUnrelatedPropertyChanges() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final JPanel originalCard = findResourceCard("Brick");

      panel.propertyChange(new PropertyChangeEvent(viewModel, "unrelated", null, null));

      assertSame(originalCard, findResourceCard("Brick"));
    });
  }

  @Test
  void refreshesAfterUpdateOutsideSwingThread() throws Exception {
    statusViewModel.setStatus(List.of(alice, bob), "Bob", "", "");

    SwingUtilities.invokeAndWait(() -> {
      assertNotNull(findLabel(panel, "Current Player: Bob"));
      assertEquals("5", resourceCount("Grain"));
    });
  }

  private String resourceCount(String resource) {
    JPanel card = findResourceCard(resource);

    final BorderLayout layout = (BorderLayout) card.getLayout();

    JLabel countLabel = (JLabel) layout.getLayoutComponent(BorderLayout.SOUTH);

    assertNotNull(countLabel);

    return countLabel.getText();
  }

  private JPanel findResourceCard(String resource) {
    JLabel label = findLabel(panel, resource);

    assertNotNull(label);

    return (JPanel) label.getParent();
  }

  private JComboBox<?> findComboBox(String name) {
    Component component = findNamed(panel, name);

    assertNotNull(component);

    return (JComboBox<?>) component;
  }

  private JButton exchangeButton() {
    Component component = findNamed(panel, "exchangeResources");

    assertNotNull(component);

    return (JButton) component;
  }

  private static <T> void assertResourceRenderer(JComboBox<T> comboBox) {
    assertEquals(5, comboBox.getItemCount());

    for (int index = 0; index < comboBox.getItemCount(); index++) {
      final T resource = comboBox.getItemAt(index);

      JLabel label =
          (JLabel)
              comboBox
                  .getRenderer()
                  .getListCellRendererComponent(new JList<T>(), resource, index, false, false);

      assertNotNull(label.getIcon());
    }
  }

  private static JLabel findLabel(Component component, String text) {
    if (component instanceof JLabel label && text.equals(label.getText())) {
      return label;
    }

    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        JLabel result = findLabel(child, text);

        if (result != null) {
          return result;
        }
      }
    }

    return null;
  }

  private static Component findNamed(Component component, String name) {
    if (name.equals(component.getName())) {
      return component;
    }

    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        Component result = findNamed(child, name);

        if (result != null) {
          return result;
        }
      }
    }

    return null;
  }

  @Test
  void displaysExchangeRateFromViewModel() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      ResourceShopViewModel customViewModel = new ResourceShopViewModel(3, 2);

      ResourceShopPanel customPanel =
          new ResourceShopPanel(controller, customViewModel, statusViewModel);

      assertNotNull(findLabel(customPanel, "Exchange Rate: 3 : 2"));
      assertNotNull(findLabel(customPanel, "Give (3)"));
      assertNotNull(findLabel(customPanel, "Receive (2)"));
    });
  }

  private static JLabel findLabelContaining(Component component, String text) {
    if (component instanceof JLabel label
        && label.getText() != null
        && label.getText().contains(text)) {
      return label;
    }
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        JLabel result = findLabelContaining(child, text);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }

  private static void layOutAll(Container container) {
    container.doLayout();
    for (Component child : container.getComponents()) {
      if (child instanceof Container childContainer) {
        layOutAll(childContainer);
      }
    }
  }
}
