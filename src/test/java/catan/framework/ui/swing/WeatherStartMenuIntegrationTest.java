package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import catan.entity.CityLocation;
import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.usecase.startgame.StartGameInputData;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the connection between the start menu and weather selection panel. */
class WeatherStartMenuIntegrationTest {
  private final List<StartGameInputData> requests = new ArrayList<>();
  private final StartMenuViewModel viewModel =
      new StartMenuViewModel(CityLocation.defaults().stream().map(CityLocation::getName).toList());
  private GameSetupPanel startMenu;
  private WeatherSelectionPanel weatherPanel;

  @BeforeEach
  void setUp() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      StartGameController controller = new StartGameController(requests::add);
      startMenu = new GameSetupPanel(viewModel, controller, Runnable::run);
      weatherPanel = findComponent(startMenu, WeatherSelectionPanel.class);
      assertNotNull(weatherPanel);
    });
  }

  @Test
  void weatherPanelIsIntegratedIntoStartMenu() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final JComboBox<?> dropdown = findNamedComponent(weatherPanel, "city", JComboBox.class);
      assertNotNull(dropdown);
      assertNull(weatherPanel.getSelectedCity());
      dropdown.setSelectedItem("Paris");

      fillPlayerNames();
      clickStart();
    });

    assertEquals(1, requests.size());
    assertEquals("Paris", requests.getFirst().cityName());
    assertEquals(List.of("Alice", "Bob"), requests.getFirst().playerNames());
  }

  @Test
  void restartClearsWeatherSelection() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final JComboBox<?> dropdown = findNamedComponent(weatherPanel, "city", JComboBox.class);
      assertNotNull(dropdown);
      dropdown.setSelectedItem("Tokyo");
      assertEquals("Tokyo", weatherPanel.getSelectedCity());

      viewModel.setGameStarted(
          List.of("Alice", "Bob"), "Tokyo", "Weather in Tokyo: Sunny", "Bonus: Lumber x2");
      viewModel.reset();

      assertNull(weatherPanel.getSelectedCity());
      assertNull(startMenu.getSelectedCity());
      assertEquals(-1, dropdown.getSelectedIndex());

      dropdown.setSelectedItem("London");
      fillPlayerNames();
      clickStart();
    });

    assertEquals(1, requests.size());
    assertEquals("London", requests.getFirst().cityName());
  }

  private void fillPlayerNames() {
    JTextField player1 = findNamedComponent(startMenu, "name1", JTextField.class);
    assertNotNull(player1);
    player1.setText("Alice");

    JTextField player2 = findNamedComponent(startMenu, "name2", JTextField.class);
    assertNotNull(player2);
    player2.setText("Bob");
  }

  private void clickStart() {
    JButton button = findNamedComponent(startMenu, "start", JButton.class);
    assertNotNull(button);
    button.doClick();
  }

  private static <T extends Component> T findComponent(Component root, Class<T> type) {
    if (type.isInstance(root)) {
      return type.cast(root);
    }
    if (root instanceof Container container) {
      for (Component child : container.getComponents()) {
        T found = findComponent(child, type);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private static <T extends Component> T findNamedComponent(
      Component root, String name, Class<T> type) {
    if (name.equals(root.getName()) && type.isInstance(root)) {
      return type.cast(root);
    }
    if (root instanceof Container container) {
      for (Component child : container.getComponents()) {
        T found = findNamedComponent(child, name, type);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }
}
