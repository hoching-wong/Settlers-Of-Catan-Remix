package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The resource icons: one colour each, darker than their chip, and drawn in that colour. */
class ResourceIconTest {
  private static final List<String> RESOURCES = List.of("LUMBER", "BRICK", "GRAIN", "WOOL", "ORE");

  private static int brightness(Color colour) {
    return colour.getRed() + colour.getGreen() + colour.getBlue();
  }

  @Test
  void eachIconIsDarkerThanItsChip() {
    for (String resource : RESOURCES) {
      assertTrue(
          brightness(ResourceIcon.color(resource)) < brightness(UiStyle.resourceColor(resource)),
          resource);
    }
  }

  @Test
  void anUnknownResourceIsDarkGrey() {
    assertEquals(new Color(0x333333), ResourceIcon.color("GOLD"));
    assertNotEquals(ResourceIcon.color("GOLD"), ResourceIcon.color("ORE"));
  }

  @Test
  void eachIconIsDrawnInItsColour() {
    for (String resource : RESOURCES) {
      ResourceIcon icon = new ResourceIcon(resource);
      BufferedImage picture = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
      icon.paintIcon(null, picture.getGraphics(), 0, 0);

      boolean found = false;
      for (int x = 0; x < 16 && !found; x++) {
        for (int y = 0; y < 16 && !found; y++) {
          Color pixel = new Color(picture.getRGB(x, y), true);
          found =
              pixel.getAlpha() == 255 && pixel.getRGB() == ResourceIcon.color(resource).getRGB();
        }
      }
      assertTrue(found, resource + " is drawn in its colour");
    }
  }
}
