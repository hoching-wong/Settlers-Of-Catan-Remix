package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

/** Tests the shared label helpers. */
class UiStyleTest {

  private static final String LONG_TEXT =
      "You do not have enough resources for this exchange, so pick something else.";

  private final JLabel label = new JLabel();

  private int textWidth(String text) {
    return label.getFontMetrics(label.getFont()).stringWidth(text);
  }

  @Test
  void textThatFitsIsShownAsItIs() {
    UiStyle.setWrappedText(label, "Not enough.", 300);
    assertEquals("Not enough.", label.getText());
  }

  @Test
  void textExactlyAsWideAsTheLimitIsNotWrapped() {
    UiStyle.setWrappedText(label, "Not enough.", textWidth("Not enough."));
    assertEquals("Not enough.", label.getText());
  }

  @Test
  void textTooWideWrapsOntoMoreLinesWithinTheWidth() {
    final int width = textWidth(LONG_TEXT) / 2;
    label.setText("One line");
    final int oneLineHeight = label.getPreferredSize().height;

    UiStyle.setWrappedText(label, LONG_TEXT, width);

    assertTrue(label.getText().startsWith("<html>"));
    assertTrue(label.getText().contains(LONG_TEXT));
    assertTrue(label.getPreferredSize().width <= width);
    assertTrue(label.getPreferredSize().height > oneLineHeight);
  }

  @Test
  void htmlInWrappedTextIsShownAsText() {
    UiStyle.setWrappedText(label, LONG_TEXT + " <b>Bold & big</b>", 100);

    assertTrue(label.getText().contains("&lt;b&gt;Bold &amp; big&lt;/b&gt;"));
    assertFalse(label.getText().contains("<b>"));
  }

  @Test
  void eachPlayerHasTheirOwnColourAndALightVersionOfIt() {
    Set<Color> colours = new HashSet<>();
    for (int player = 0; player < 4; player++) {
      Color colour = UiStyle.playerColor(player);
      Color light = UiStyle.playerLightColor(player);
      colours.add(colour);
      assertTrue(
          light.getRed() + light.getGreen() + light.getBlue()
              > colour.getRed() + colour.getGreen() + colour.getBlue(),
          "player " + player + " light colour is lighter");
    }
    assertEquals(4, colours.size(), "four different colours");
  }

  @Test
  void playerColoursStartAgainAfterTheFourth() {
    assertEquals(UiStyle.playerColor(0), UiStyle.playerColor(4));
    assertEquals(UiStyle.playerLightColor(1), UiStyle.playerLightColor(5));
  }

  @Test
  void aResourceChipHasTheResourceColourIconAndText() {
    JPanel chip = UiStyle.createResourceChip("ORE", "3 Ore");
    JLabel label = (JLabel) chip.getComponent(0);

    assertEquals("chip-ORE", chip.getName());
    assertEquals(UiStyle.resourceColor("ORE"), chip.getBackground());
    assertEquals("3 Ore", label.getText());
    assertTrue(label.getIcon() instanceof ResourceIcon);
  }
}
