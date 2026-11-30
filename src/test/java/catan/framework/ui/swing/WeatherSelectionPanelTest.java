package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.awt.Component;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests city selection and reset behavior in the weather selection panel. */
class WeatherSelectionPanelTest {
  private static final List<String> CITIES =
      List.of("Toronto", "London", "Tokyo", "New York", "Paris", "Sydney");
  private WeatherSelectionPanel panel;

  @BeforeEach
  void setUp() throws Exception {
    SwingUtilities.invokeAndWait(() -> panel = new WeatherSelectionPanel(CITIES));
  }

  @Test
  void dropdownContainsSixCities() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final JComboBox<?> dropdown = findDropdown(panel);

      assertEquals("city", dropdown.getName());
      assertEquals(CITIES.size(), dropdown.getItemCount());
      for (int index = 0; index < CITIES.size(); index++) {
        assertEquals(CITIES.get(index), dropdown.getItemAt(index));
      }
      assertEquals(-1, dropdown.getSelectedIndex());
    });
  }

  @Test
  void noCitySelectedReturnsNull() throws Exception {
    SwingUtilities.invokeAndWait(() -> assertNull(panel.getSelectedCity()));
  }

  @Test
  void selectedCityIsReturnedCorrectly() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      findDropdown(panel).setSelectedItem("Paris");

      assertEquals("Paris", panel.getSelectedCity());
    });
  }

  @Test
  void clearSelectionRemovesSelectedCity() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final JComboBox<?> dropdown = findDropdown(panel);
      dropdown.setSelectedItem("Toronto");
      assertEquals("Toronto", panel.getSelectedCity());

      panel.clearSelection();

      assertNull(panel.getSelectedCity());
      assertEquals(-1, dropdown.getSelectedIndex());

      dropdown.setSelectedItem("London");
      assertEquals("London", panel.getSelectedCity());
    });
  }

  @Test
  void dropdownUsesProvidedCities() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final WeatherSelectionPanel customPanel =
          new WeatherSelectionPanel(List.of("Sydney", "Tokyo"));
      final JComboBox<?> dropdown = findDropdown(customPanel);

      assertEquals(2, dropdown.getItemCount());
      assertEquals("Sydney", dropdown.getItemAt(0));
      assertEquals("Tokyo", dropdown.getItemAt(1));
      assertNull(customPanel.getSelectedCity());
    });
  }

  private static JComboBox<?> findDropdown(WeatherSelectionPanel panel) {
    for (Component component : panel.getComponents()) {
      if (component instanceof JComboBox<?> dropdown) {
        return dropdown;
      }
    }
    throw new AssertionError("City dropdown not found");
  }
}
