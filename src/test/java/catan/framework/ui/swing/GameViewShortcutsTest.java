package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.interfaceadapter.controller.EndTurnController;
import catan.interfaceadapter.controller.RollDiceController;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The keys that press the buttons under the board. */
class GameViewShortcutsTest {
  private final List<String> pressed = new ArrayList<>();
  private final GameViewModel viewModel = new GameViewModel();
  private final GameView view =
      new GameView(viewModel, new EndTurnController(input -> pressed.add("end turn")));

  @BeforeEach
  void connectButtons() {
    view.setRollDiceController(new RollDiceController(input -> pressed.add("roll")));
    view.setBuildMenuOpener(window -> pressed.add("build"));
    view.setResourceShopOpener(window -> pressed.add("shop"));
  }

  private Action actionFor(KeyStroke key) {
    Object name = view.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(key);
    return name == null ? null : view.getActionMap().get(name);
  }

  private void typeKey(int keyCode) {
    Action action = actionFor(KeyStroke.getKeyStroke(keyCode, 0, true));
    assertNotNull(action, KeyEvent.getKeyText(keyCode));
    action.actionPerformed(new ActionEvent(view, ActionEvent.ACTION_PERFORMED, ""));
  }

  @Test
  void everyKeyPressesItsButton() {
    typeKey(KeyEvent.VK_R);
    typeKey(KeyEvent.VK_B);
    typeKey(KeyEvent.VK_S);
    typeKey(KeyEvent.VK_E);
    assertEquals(List.of("roll", "build", "shop", "end turn"), pressed);
  }

  @Test
  void holdingKeyDownDoesNotRepeat() {
    assertNull(actionFor(KeyStroke.getKeyStroke(KeyEvent.VK_E, 0, false)));
  }

  @Test
  void keysAreRefusedDuringSetupLikeTheButtons() {
    viewModel.startGame("Ann", "Place your settlement");
    typeKey(KeyEvent.VK_R);
    typeKey(KeyEvent.VK_E);
    assertEquals(List.of(), pressed);
    assertEquals(GameViewModel.SETUP_NOT_FINISHED, viewModel.getErrorMessage());
  }

  @Test
  void keysRespectButtonsThatAreTurnedOff() {
    find(view, "build", JButton.class).setEnabled(false);
    typeKey(KeyEvent.VK_B);
    assertEquals(List.of(), pressed);
  }

  @Test
  void eachButtonShowsItsKey() {
    for (String[] expected :
        new String[][] {
          {"rollDice", "R"}, {"build", "B"}, {"resourceShop", "S"}, {"endTurn", "E"}
        }) {
      JButton button = find(view, expected[0], JButton.class);
      int underlined = button.getDisplayedMnemonicIndex();
      assertEquals(expected[1], button.getText().substring(underlined, underlined + 1));
      assertTrue(button.getToolTipText().endsWith("(" + expected[1] + ")"));
    }
  }

  @Test
  void theRolledDiceWindowLeavesTheKeyboardToTheGame() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    RolledDiceDialog dialog =
        new RolledDiceDialog(
            null, new RolledDicePanel(new RolledDiceViewModel(), new GameStatusViewModel()));
    assertFalse(dialog.isAutoRequestFocus());
    dialog.dispose();
  }
}
