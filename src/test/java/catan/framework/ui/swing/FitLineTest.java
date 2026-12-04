package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Font;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;

class FitLineTest {
  private final FitLine oneRow = new FitLine(1);
  private final FitLine twoRows = new FitLine(2);

  private static JLabel add(FitLine line, String text) {
    JLabel label = new JLabel(text);
    line.addPart(label, Font.PLAIN, 16f);
    return label;
  }

  /** Gives the line a width and lays it out, as its parent would. */
  private static void layOut(FitLine line, int width) {
    line.setSize(width, line.getPreferredSize().height);
    line.doLayout();
  }

  private static void assertInside(FitLine line, JLabel... labels) {
    for (JLabel label : labels) {
      Rectangle bounds = label.getBounds();
      assertTrue(bounds.x + bounds.width <= line.getWidth(), label.getText());
      assertTrue(bounds.y + bounds.height <= line.getHeight(), label.getText());
    }
  }

  @Test
  void wordsThatFitKeepTheirSize() {
    JLabel label = add(oneRow, "Current turn: Ann");

    layOut(oneRow, 1000);

    assertEquals(1f, oneRow.getScale());
    assertEquals(16f, label.getFont().getSize2D());
  }

  @Test
  void oneRowLineShrinksInsteadOfWrapping() {
    JLabel first = add(oneRow, "Current turn: ");
    JLabel second = add(oneRow, "WWWWWWWWWWWWWWWWWWWW");
    int natural = first.getPreferredSize().width + second.getPreferredSize().width;

    layOut(oneRow, natural * 8 / 10);

    assertTrue(oneRow.getScale() < 1f);
    assertEquals(first.getY(), second.getY(), "still on one row");
    assertInside(oneRow, first, second);
  }

  @Test
  void everyLabelShrinksByTheSameAmount() {
    JLabel bold = new JLabel("Previous action: ");
    oneRow.addPart(bold, Font.BOLD, 20f);
    JLabel plain = add(oneRow, "Ann rolled an 8. Bob got 2 Lumber.");

    layOut(oneRow, bold.getPreferredSize().width + plain.getPreferredSize().width - 40);

    assertEquals(20f * oneRow.getScale(), bold.getFont().getSize2D(), 0.01);
    assertEquals(16f * oneRow.getScale(), plain.getFont().getSize2D(), 0.01);
    assertTrue(bold.getFont().isBold(), "the style is kept");
  }

  @Test
  void twoRowLineWrapsAtFullSizeBeforeItShrinks() {
    JLabel first = add(twoRows, "Ann rolled an 8. ");
    JLabel second = add(twoRows, "Bob got 2 Lumber.");

    layOut(twoRows, second.getPreferredSize().width + 10);

    assertEquals(1f, twoRows.getScale());
    assertTrue(second.getY() > first.getY());
    assertEquals(0, second.getX());
  }

  @Test
  void whenTheRowsAreNotEnoughTheWordsShrinkToFitThem() {
    JLabel first = add(twoRows, "Ann rolled an 8. ");
    JLabel second = add(twoRows, "Bob got 2 Lumber 1 Ore 3 Grain, ");
    JLabel third = add(twoRows, "Cat got 1 Wool.");

    // At full size each label needs a row of its own, which is three rows.
    layOut(twoRows, second.getPreferredSize().width + 10);

    assertTrue(twoRows.getScale() < 1f);
    assertInside(twoRows, first, second, third);
  }

  @Test
  void theHeightStaysTheSameWhateverTheLineSays() {
    JLabel heading = add(twoRows, "Previous action: ");
    layOut(twoRows, 400);
    int height = twoRows.getPreferredSize().height;
    assertEquals(2 * heading.getPreferredSize().height, height, "room for two rows");

    add(twoRows, "Ann placed a settlement.");
    twoRows.startNewRow();
    add(twoRows, "Ann got 1 Lumber 2 Grain.");
    layOut(twoRows, 400);
    assertEquals(height, twoRows.getPreferredSize().height, "with a second row");

    twoRows.removePartsFrom(1);
    add(twoRows, "W".repeat(60));
    layOut(twoRows, 400);
    assertEquals(height, twoRows.getPreferredSize().height, "with words that must shrink");
  }

  @Test
  void oneRowLineKeepsItsHeightWhenItsWordsShrink() {
    add(oneRow, "Current turn: Ann");
    layOut(oneRow, 1000);
    final int height = oneRow.getPreferredSize().height;

    oneRow.removePartsFrom(0);
    add(oneRow, "Current turn: WWWWWWWWWWWWWWWWWWWW");
    layOut(oneRow, 200);

    assertTrue(oneRow.getScale() < 1f);
    assertEquals(height, oneRow.getPreferredSize().height);
  }

  @Test
  void reservedRowHeightKeepsRoomForAnIconThatIsNotThereYet() {
    JLabel heading = add(oneRow, "Previous action: ");
    oneRow.reserveRowHeight(heading.getPreferredSize().height + 10);

    assertEquals(heading.getPreferredSize().height + 10, oneRow.getPreferredSize().height);
  }

  @Test
  void newRowCanBeStartedEvenWhenThereIsRoom() {
    final JLabel roll = add(twoRows, "Ann rolled an 8.");
    twoRows.startNewRow();
    JLabel gains = add(twoRows, "Bob got 2 Lumber.");

    layOut(twoRows, 1000);

    assertEquals(1f, twoRows.getScale(), "each row fits, so nothing shrinks");
    assertTrue(gains.getY() > roll.getY());
    assertEquals(0, gains.getX());
  }

  @Test
  void removingPartsKeepsTheOnesBeforeAndForgetsTheirNewRow() {
    final JLabel heading = add(twoRows, "Previous action: ");
    twoRows.startNewRow();
    add(twoRows, "Bob got 2 Lumber.");

    twoRows.removePartsFrom(1);
    JLabel next = add(twoRows, "Ann ended their turn.");
    layOut(twoRows, 1000);

    assertEquals(2, twoRows.getComponentCount());
    assertEquals(heading.getY(), next.getY());
  }

  @Test
  void growingWiderBringsTheFontBackToItsSize() {
    JLabel label = add(oneRow, "Current turn: WWWWWWWWWWWWWWWWWWWW");
    layOut(oneRow, label.getPreferredSize().width / 2);

    layOut(oneRow, 2000);

    assertEquals(1f, oneRow.getScale());
    assertEquals(16f, label.getFont().getSize2D());
  }

  @Test
  void needsAtLeastOneRow() {
    assertThrows(IllegalArgumentException.class, () -> new FitLine(0));
  }

  @Test
  void roomIsKeptForTheLongestTextSoItFitsAtFullSize() {
    JLabel heading = add(twoRows, "Previous action: ");
    // The longest text includes the heading, as the line will show it.
    JLabel sameHeading = new JLabel("Previous action: ");
    sameHeading.setFont(heading.getFont());
    List<JLabel> longest = new ArrayList<>(List.of(sameHeading));
    for (int i = 0; i < 12; i++) {
      JLabel word = new JLabel("mmmmmmmmmm ");
      word.setFont(word.getFont().deriveFont(Font.PLAIN, 16f));
      longest.add(word);
    }
    twoRows.reserveRoomFor(longest, Set.of());
    layOut(twoRows, 300);
    int height = twoRows.getPreferredSize().height;
    assertTrue(height > 2 * heading.getPreferredSize().height, "more than two rows");

    for (int i = 0; i < 12; i++) {
      add(twoRows, "mmmmmmmmmm ");
    }
    layOut(twoRows, 300);

    assertEquals(1f, twoRows.getScale(), "nothing shrinks");
    assertEquals(height, twoRows.getPreferredSize().height, "the height stays the same");
    assertInside(twoRows, (JLabel) twoRows.getComponent(twoRows.getComponentCount() - 1));
  }
}
