package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.GameStatusViewModel.PlayerStatus;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** The Rolled Dice menu: the two dice, the total, and what each player received. */
class RolledDicePanelTest {
  private final RolledDiceViewModel viewModel = new RolledDiceViewModel();
  private final GameStatusViewModel status = new GameStatusViewModel();
  private final RolledDicePanel panel = new RolledDicePanel(viewModel, status);

  private void players(String... names) {
    List<PlayerStatus> list = new ArrayList<>();
    for (String name : names) {
      list.add(new PlayerStatus(name, 0, Map.of()));
    }
    status.setStatus(list, names[0], "Sunny", "Lumber x2");
    flush();
  }

  private String text(String name) {
    return find(panel, name, JLabel.class).getText();
  }

  private RolledDicePanel.DieFaceIcon face(String valueLabel) {
    return (RolledDicePanel.DieFaceIcon) find(panel, valueLabel, JLabel.class).getIcon();
  }

  private static void layOut(Container container) {
    container.doLayout();
    for (Component child : container.getComponents()) {
      if (child instanceof Container inner) {
        layOut(inner);
      }
    }
  }

  private Point onPanel(Component component) {
    return SwingUtilities.convertPoint(component.getParent(), component.getLocation(), panel);
  }

  private void roll(int one, int two, Map<String, Map<String, Integer>> gains) {
    viewModel.setRoll(one, two, one + two, gains);
    flush();
  }

  @Test
  void theHeadingIsRolledDice() {
    assertEquals("Rolled Dice", text("rolledDiceTitle"));
  }

  @Test
  void showsEachDieUnderItsNameAndTheTotal() {
    players("Ann", "Bob");
    roll(2, 5, Map.of());

    assertEquals("Die 1", text("dieOneTitle"));
    assertEquals("Die 2", text("dieTwoTitle"));
    assertEquals("2", text("dieOneValue"));
    assertEquals("5", text("dieTwoValue"));
    assertEquals("Total value rolled: 7", text("totalValue"));
  }

  @Test
  void dieOneIsOnTheLeftDieTwoOnTheRightAndTheTotalBelow() {
    players("Ann", "Bob");
    roll(2, 5, Map.of());
    panel.setSize(panel.getPreferredSize());
    layOut(panel);

    JLabel one = find(panel, "dieOneValue", JLabel.class);
    JLabel two = find(panel, "dieTwoValue", JLabel.class);
    JLabel total = find(panel, "totalValue", JLabel.class);
    JLabel title = find(panel, "dieOneTitle", JLabel.class);

    assertTrue(onPanel(one).x < onPanel(two).x);
    assertTrue(onPanel(title).y < onPanel(one).y, "the number is below the title");
    assertTrue(onPanel(total).y > onPanel(one).y);
    assertEquals(panel.getWidth() / 2.0, onPanel(total).x + total.getWidth() / 2.0, 2);
  }

  @Test
  void eachDieIsDrawnWithItsPips() {
    roll(3, 6, Map.of());

    assertEquals(3, face("dieOneValue").getValue());
    assertEquals(6, face("dieTwoValue").getValue());
  }

  @Test
  void listsEveryPlayerInThePlayerPanelOrder() {
    players("Cat", "Ann", "Bob");
    panel.setSize(panel.getPreferredSize());
    layOut(panel);

    int cat = onPanel(find(panel, "received-Cat", JLabel.class)).y;
    int ann = onPanel(find(panel, "received-Ann", JLabel.class)).y;
    int bob = onPanel(find(panel, "received-Bob", JLabel.class)).y;

    assertTrue(cat < ann && ann < bob);
    assertEquals("Cat received:", text("received-Cat"));
  }

  @Test
  void showsOnlyTheResourcesEachPlayerReceivedWithTheirIcons() {
    players("Ann", "Bob", "Cat");
    Map<String, Map<String, Integer>> gains = new LinkedHashMap<>();
    gains.put("Bob", Map.of("LUMBER", 2, "ORE", 1));
    gains.put("Ann", Map.of("GRAIN", 1));
    roll(4, 4, gains);

    JPanel bob = find(panel, "chips-Bob", JPanel.class);
    JPanel lumber = find(bob, "chip-LUMBER", JPanel.class);
    assertNotNull(lumber);
    assertEquals("2 Lumber", ((JLabel) lumber.getComponent(0)).getText());
    assertTrue(((JLabel) lumber.getComponent(0)).getIcon() instanceof ResourceIcon);
    assertNotNull(find(bob, "chip-ORE", JPanel.class));
    assertNull(find(bob, "chip-GRAIN", JPanel.class), "nothing Bob did not receive");

    assertNotNull(find(find(panel, "chips-Ann", JPanel.class), "chip-GRAIN", JPanel.class));
    assertEquals(0, chipCount("Cat"), "Cat received nothing, so nothing is listed");
  }

  private int chipCount(String player) {
    int count = 0;
    for (Component c : find(panel, "chips-" + player, JPanel.class).getComponents()) {
      if (c instanceof JPanel) {
        count++;
      }
    }
    return count;
  }

  @Test
  void endingTheTurnWipesTheDiceTheTotalAndWhatWasReceived() {
    players("Ann", "Bob");
    roll(6, 6, Map.of("Ann", Map.of("WOOL", 2)));

    viewModel.clear();
    flush();

    assertEquals(" ", text("dieOneValue"));
    assertEquals(" ", text("dieTwoValue"));
    assertEquals("Total value rolled: ", text("totalValue"));
    assertEquals(0, chipCount("Ann"));
    assertEquals("Ann received:", text("received-Ann"), "the labels stay");
    assertEquals(0, face("dieOneValue").getValue(), "a blank die");
  }

  @Test
  void growsTallerWithMorePlayersAndNeverScrolls() {
    players("Ann", "Bob");
    int twoPlayers = panel.getPreferredSize().height;

    players("Ann", "Bob", "Cat", "Dan");

    assertTrue(panel.getPreferredSize().height > twoPlayers);
    assertNull(findType(panel, JScrollPane.class));
  }

  @Test
  void keepsTheSameWidthWhenAFewResourcesAreReceived() {
    players("Ann", "Bob");
    int blank = panel.getPreferredSize().width;

    roll(1, 3, Map.of("Ann", Map.of("BRICK", 1)));

    assertEquals(blank, panel.getPreferredSize().width);
  }

  @Test
  void hasARollOnlyOnceTheDiceAreRolled() {
    assertFalse(panel.hasRoll());

    roll(1, 1, Map.of());

    assertTrue(panel.hasRoll());
  }

  @Test
  void aDieIsDrawnForEveryValue() {
    RolledDicePanel.DieFaceIcon face = new RolledDicePanel.DieFaceIcon();
    for (int value = 0; value <= 6; value++) {
      face.setValue(value);
      BufferedImage picture = new BufferedImage(34, 34, BufferedImage.TYPE_INT_ARGB);
      face.paintIcon(null, picture.getGraphics(), 0, 0);
      assertEquals(value, face.getValue());
    }
    face.setValue(9);
    assertEquals(0, face.getValue(), "not a die value");
  }

  @Test
  void rejectsNulls() {
    assertThrows(NullPointerException.class, () -> new RolledDicePanel(null, status));
    assertThrows(NullPointerException.class, () -> new RolledDicePanel(viewModel, null));
  }

  private static <T extends Component> T findType(Container root, Class<T> type) {
    for (Component c : root.getComponents()) {
      if (type.isInstance(c)) {
        return type.cast(c);
      }
      if (c instanceof Container inner) {
        T found = findType(inner, type);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }
}
