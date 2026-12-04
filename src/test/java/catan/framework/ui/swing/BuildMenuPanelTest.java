package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.StructureType;
import catan.interfaceadapter.controller.SelectStructureController;
import catan.interfaceadapter.viewmodel.BuildMenuViewModel;
import catan.usecase.selectstructure.SelectStructureInputData;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** The Build menu: its rows, costs and Build buttons, and the error at the bottom. */
class BuildMenuPanelTest {
  private final List<StructureType> chosen = new ArrayList<>();
  private final BuildMenuViewModel viewModel = new BuildMenuViewModel();
  private int cancels;
  private final BuildMenuPanel panel =
      new BuildMenuPanel(
          new SelectStructureController(
              (SelectStructureInputData data) -> chosen.add(data.structure())),
          viewModel,
          () -> cancels++);

  /** Lays out a container and everything inside it, as showing it in a window would. */
  private static void layOut(Container container) {
    container.doLayout();
    for (Component child : container.getComponents()) {
      if (child instanceof Container inner) {
        layOut(inner);
      }
    }
  }

  private void layOutPanel() {
    panel.setSize(panel.getPreferredSize());
    layOut(panel);
  }

  private Point onPanel(Component component) {
    return SwingUtilities.convertPoint(component.getParent(), component.getLocation(), panel);
  }

  private JLabel message() {
    return find(panel, "buildMessage", JLabel.class);
  }

  @Test
  void theHeadingIsBuild() {
    assertEquals("Build", find(panel, "buildTitle", JLabel.class).getText());
    assertEquals("Build", BuildMenuPanel.TITLE);
  }

  @Test
  void listsRoadSettlementAndCityInThatOrder() {
    layOutPanel();

    int road = onPanel(find(panel, "building-Road", JLabel.class)).y;
    int settlement = onPanel(find(panel, "building-Settlement", JLabel.class)).y;
    int city = onPanel(find(panel, "building-City", JLabel.class)).y;

    assertTrue(road < settlement && settlement < city);
  }

  @Test
  void eachRowHasTheBuildingThenItsCostThenABuildButton() {
    layOutPanel();

    for (String building : BuildMenuPanel.BUILDINGS) {
      int name = onPanel(find(panel, "building-" + building, JLabel.class)).x;
      int cost = onPanel(find(panel, "cost-" + building, JPanel.class)).x;
      JButton button = find(panel, "build-" + building, JButton.class);

      assertEquals("Build", button.getText());
      assertTrue(name < cost && cost < onPanel(button).x, building);
    }
  }

  @Test
  void theBuildButtonsLineUpOnTheRight() {
    layOutPanel();

    int roadButton = onPanel(find(panel, "build-Road", JButton.class)).x;

    assertEquals(roadButton, onPanel(find(panel, "build-Settlement", JButton.class)).x);
    assertEquals(roadButton, onPanel(find(panel, "build-City", JButton.class)).x);
  }

  @Test
  void theCostsAreTheOnesInTheRules() {
    for (String building : BuildMenuPanel.BUILDINGS) {
      JPanel cost = find(panel, "cost-" + building, JPanel.class);
      for (RulesContent.Chip chip : RulesContent.buildingCost(building)) {
        assertNotNull(find(cost, "chip-" + chip.resource(), JPanel.class), building);
      }
    }
    assertEquals(4, RulesContent.buildingCost("Settlement").size());
  }

  @Test
  void eachBuildButtonAsksForItsStructure() {
    find(panel, "build-Road", JButton.class).doClick();
    find(panel, "build-Settlement", JButton.class).doClick();
    find(panel, "build-City", JButton.class).doClick();

    assertEquals(List.of(StructureType.ROAD, StructureType.SETTLEMENT, StructureType.CITY), chosen);
  }

  @Test
  void showsWhyItCannotBeBuiltAtTheBottomInTheMiddle() {
    viewModel.setError("Roll the dice before building.");
    flush();
    layOutPanel();

    JLabel message = message();
    assertEquals("Roll the dice before building.", message.getText());
    assertEquals(JLabel.CENTER, message.getHorizontalAlignment());
    assertEquals(new Color(0xB00020), message.getForeground(), "red");
    assertTrue(onPanel(message).y > onPanel(find(panel, "build-City", JButton.class)).y);
  }

  @Test
  void whilePlacingTheBottomSaysWhereToPlaceIt() {
    viewModel.setBuilding("ROAD");
    flush();

    assertEquals("Place the road on the valid highlighted locations.", message().getText());
    assertFalse(new Color(0xB00020).equals(message().getForeground()), "not an error");
  }

  @Test
  void whilePlacingTheOtherBuildButtonsAreRefused() {
    viewModel.setBuilding("ROAD");

    find(panel, "build-City", JButton.class).doClick();
    find(panel, "build-Road", JButton.class).doClick();
    flush();

    assertTrue(chosen.isEmpty(), "nothing else is asked for");
    assertEquals(
        "Can not perform such action. Place the road on the valid highlighted locations.",
        message().getText());
  }

  @Test
  void otherActionsAreAllowedOnlyWhenNothingIsBeingPlaced() {
    assertTrue(panel.allowOtherAction());
    assertEquals(" ", message().getText());

    viewModel.setBuilding("SETTLEMENT");
    flush();

    assertFalse(panel.allowOtherAction());
    flush();
    assertEquals(
        "Can not perform such action. Place the settlement on the valid highlighted locations.",
        message().getText());
  }

  @Test
  void cancelGoesBackToNormalAndClearsTheBoard() {
    viewModel.setBuilding("CITY");

    panel.cancelBuilding();
    flush();

    assertEquals(1, cancels);
    assertFalse(viewModel.isBuilding());
    assertEquals(" ", message().getText());
    assertTrue(panel.allowOtherAction());
  }

  @Test
  void cancelDoesNothingWhenNothingIsBeingPlaced() {
    panel.cancelBuilding();

    assertEquals(0, cancels);
  }

  @Test
  void aLongErrorWrapsInsteadOfWideningTheMenu() {
    layOutPanel();
    int width = panel.getPreferredSize().width;
    int height = panel.getPreferredSize().height;

    viewModel.setError(
        "You do not have enough resources to build a settlement. You need 1 Lumber, 1 Brick,"
            + " 1 Grain and 1 Wool, so trade at the shop or wait for your next roll.");
    flush();

    assertTrue(message().getText().startsWith("<html>"), "wrapped");
    assertEquals(width, panel.getPreferredSize().width, "no wider");
    assertTrue(panel.getPreferredSize().height > height, "taller");
  }

  @Test
  void prepareForDisplayClearsTheOldError() {
    viewModel.setError("Roll the dice before building.");
    flush();

    panel.prepareForDisplay();
    flush();

    assertEquals(" ", message().getText());
  }

  @Test
  void eachBuildingHasAnIcon() {
    for (String building : BuildMenuPanel.BUILDINGS) {
      BuildMenuPanel.StructureIcon icon = new BuildMenuPanel.StructureIcon(building);
      BufferedImage picture = new BufferedImage(18, 18, BufferedImage.TYPE_INT_ARGB);
      icon.paintIcon(null, picture.getGraphics(), 0, 0);

      assertEquals(18, icon.getIconWidth());
      assertEquals(18, icon.getIconHeight());
      assertTrue((picture.getRGB(9, 10) >>> 24) > 0, building + " is drawn");
      assertNotNull(find(panel, "building-" + building, JLabel.class).getIcon());
    }
  }

  @Test
  void rejectsNulls() {
    SelectStructureController controller = new SelectStructureController(data -> {});
    assertThrows(
        NullPointerException.class, () -> new BuildMenuPanel(null, viewModel, () -> {}));
    assertThrows(
        NullPointerException.class, () -> new BuildMenuPanel(controller, null, () -> {}));
    assertThrows(
        NullPointerException.class, () -> new BuildMenuPanel(controller, viewModel, null));
  }
}
