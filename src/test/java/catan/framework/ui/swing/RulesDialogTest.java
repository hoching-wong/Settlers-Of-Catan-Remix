package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import javax.swing.JButton;
import javax.swing.JTextArea;
import org.junit.jupiter.api.Test;

/** Builds the dialog but never opens it. Tests that need a display are skipped without one. */
class RulesDialogTest {

  @Test
  void rulesCoverEveryPartOfTheGame() {
    for (String section :
        new String[] {
          "SETUP", "YOUR TURN", "BUILDING", "WEATHER BONUS", "LONGEST ROAD", "WINNING"
        }) {
      assertTrue(RulesDialog.RULES.contains(section), section);
    }
  }

  @Test
  void rulesMatchTheGame() {
    String rules = RulesDialog.RULES;
    assertTrue(rules.contains("Road: 1 Lumber + 1 Brick"));
    assertTrue(rules.contains("Settlement: 1 Lumber + 1 Brick + 1 Wool + 1 Grain"));
    assertTrue(rules.contains("City: 2 Grain + 3 Ore"));
    assertTrue(rules.contains("A roll of 7 produces nothing"));
    assertTrue(rules.contains("at least 2 edges"));
    assertTrue(rules.contains("at least 5 segments"));
    assertTrue(rules.contains("10 points"));
  }

  @Test
  void isModalDialogShowingTheRulesReadOnly() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    RulesDialog dialog = new RulesDialog(null);

    assertEquals("Game Rules", dialog.getTitle());
    assertTrue(dialog.isModal());
    JTextArea text = find(dialog.getContentPane(), "rulesText", JTextArea.class);
    assertNotNull(text);
    assertEquals(RulesDialog.RULES, text.getText());
    assertFalse(text.isEditable());
    dialog.dispose();
  }

  @Test
  void theCloseButtonDisposesTheDialog() {
    assumeFalse(GraphicsEnvironment.isHeadless());
    RulesDialog dialog = new RulesDialog(null);
    JButton close = find(dialog.getContentPane(), "close", JButton.class);

    assertNotNull(close);
    close.doClick();

    assertFalse(dialog.isDisplayable());
  }
}
