package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.framework.ui.swing.RulesContent.Chip;
import catan.framework.ui.swing.RulesContent.Rule;
import catan.framework.ui.swing.RulesContent.Section;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import org.junit.jupiter.api.Test;

/** Builds the rules panel without a window and looks inside it. */
class RulesPanelTest {

  private final RulesPanel panel = new RulesPanel("Game Rules", RulesContent.SECTIONS);

  @Test
  void showsTheTitleInBoldAtTheTop() {
    JLabel heading = find(panel, "rulesTitle", JLabel.class);

    assertEquals("Game Rules", heading.getText());
    assertTrue(heading.getFont().isBold());
  }

  @Test
  void showsOneCardPerSectionWithBoldHeading() {
    for (Section section : RulesContent.SECTIONS) {
      JPanel card = find(panel, "rules-section-" + section.title(), JPanel.class);
      assertNotNull(card, section.title());

      JLabel heading = label(card, section.title());
      assertNotNull(heading, section.title());
      assertTrue(heading.getFont().isBold(), section.title());
    }
  }

  @Test
  void showsEveryRule() {
    List<String> shown = new ArrayList<>();
    collectText(panel, shown);
    String all = String.join("\n", shown);

    for (Section section : RulesContent.SECTIONS) {
      for (Rule rule : section.rules()) {
        if (rule.hasLabel()) {
          assertTrue(shown.contains(rule.label() + ":"), rule.label());
          for (Chip chip : rule.chips()) {
            assertTrue(shown.contains(chip.text()), chip.text());
          }
        }
        if (!rule.text().isEmpty()) {
          assertTrue(all.contains(rule.text()), rule.text());
        }
      }
    }
  }

  @Test
  void numberedSectionsShowStepNumbers() {
    for (Section section : RulesContent.SECTIONS) {
      if (section.numbered()) {
        JPanel card = find(panel, "rules-section-" + section.title(), JPanel.class);
        for (int i = 1; i <= section.rules().size(); i++) {
          assertNotNull(label(card, i + "."), section.title() + " step " + i);
        }
      }
    }
  }

  @Test
  void onlyListItemsHaveBullets() {
    for (Section section : RulesContent.SECTIONS) {
      JPanel card = find(panel, "rules-section-" + section.title(), JPanel.class);
      long items =
          section.numbered() ? 0 : section.rules().stream().filter(Rule::isListItem).count();

      assertEquals(items, countLabels(card, "•"), section.title());
    }
  }

  @Test
  void rulesTextCannotBeEdited() {
    List<JTextArea> areas = new ArrayList<>();
    collectTextAreas(panel, areas);

    assertFalse(areas.isEmpty());
    for (JTextArea area : areas) {
      assertFalse(area.isEditable());
      assertFalse(area.isFocusable());
    }
  }

  @Test
  void longRulesWrapOntoMoreLinesInsideTheCard() {
    List<JTextArea> areas = new ArrayList<>();
    collectTextAreas(panel, areas);
    JTextArea first = areas.get(0);
    int oneLine = first.getFontMetrics(first.getFont()).getHeight();

    boolean someWrap = false;
    for (JTextArea rule : areas) {
      assertTrue(rule.getPreferredSize().width <= RulesPanel.CARD_WIDTH);
      someWrap |= rule.getPreferredSize().height > oneLine;
    }
    assertTrue(someWrap, "at least one long rule should take two lines");
  }

  @Test
  void costsShowResourceChips() {
    JPanel costs = find(panel, "rules-section-Building Costs", JPanel.class);

    assertNotNull(find(costs, "chip-LUMBER", JPanel.class));
    assertNotNull(find(costs, "chip-ORE", JPanel.class));
  }

  @Test
  void scrollsDownButNeverSideways() {
    JScrollPane scroll = find(panel, "rulesScroll", JScrollPane.class);

    assertEquals(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER, scroll.getHorizontalScrollBarPolicy());
    assertEquals(RulesPanel.VISIBLE_HEIGHT, scroll.getPreferredSize().height);
    assertTrue(
        find(panel, "rulesCards", JPanel.class).getPreferredSize().height
            > RulesPanel.VISIBLE_HEIGHT);
  }

  private static JLabel label(Container root, String text) {
    for (Component child : root.getComponents()) {
      if (child instanceof JLabel found && text.equals(found.getText())) {
        return found;
      }
      if (child instanceof Container container) {
        JLabel result = label(container, text);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }

  private static void collectText(Container root, List<String> texts) {
    for (Component child : root.getComponents()) {
      if (child instanceof JLabel found) {
        texts.add(found.getText());
      } else if (child instanceof JTextArea area) {
        texts.add(area.getText());
      }
      if (child instanceof Container container) {
        collectText(container, texts);
      }
    }
  }

  private static void collectTextAreas(Container root, List<JTextArea> areas) {
    for (Component child : root.getComponents()) {
      if (child instanceof JTextArea area) {
        areas.add(area);
      } else if (child instanceof Container container) {
        collectTextAreas(container, areas);
      }
    }
  }

  private static int countLabels(Container root, String text) {
    int count = 0;
    for (Component child : root.getComponents()) {
      if (child instanceof JLabel found && text.equals(found.getText())) {
        count++;
      }
      if (child instanceof Container container) {
        count += countLabels(container, text);
      }
    }
    return count;
  }
}
