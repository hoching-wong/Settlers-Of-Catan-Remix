package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.usecase.startgame.StartGameInputData;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import org.junit.jupiter.api.Test;

/** The Rules button on the start menu. The dialog itself is replaced so nothing opens. */
class StartMenuRulesButtonTest {
  private final List<StartGameInputData> started = new ArrayList<>();
  private final StartMenuView view =
      new StartMenuView(
          new GameSetupPanel(
              new StartMenuViewModel(List.of("Toronto")),
              new StartGameController(started::add),
              Runnable::run));

  @Test
  void theRulesButtonIsAlwaysShown() {
    JButton rules = find(view, "rules", JButton.class);

    assertNotNull(rules);
    assertEquals("Rules", rules.getText());
    assertTrue(rules.isVisible());
  }

  @Test
  void pressingRulesOpensTheRulesOnceAndStartsNoGame() {
    List<Window> opened = new ArrayList<>();
    view.setRulesOpener(opened::add);

    find(view, "rules", JButton.class).doClick();

    assertEquals(1, opened.size());
    assertNull(opened.get(0), "the menu is not inside a window in this test");
    assertTrue(started.isEmpty());
  }

  @Test
  void eachPressOpensTheRulesAgain() {
    List<Window> opened = new ArrayList<>();
    view.setRulesOpener(opened::add);
    JButton rules = find(view, "rules", JButton.class);

    rules.doClick();
    rules.doClick();

    assertEquals(2, opened.size());
  }

  @Test
  void rejectsNullOpener() {
    assertThrows(NullPointerException.class, () -> view.setRulesOpener(null));
  }
}
