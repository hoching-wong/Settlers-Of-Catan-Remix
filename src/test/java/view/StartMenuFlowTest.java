package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.SwingTestSupport.find;
import static view.SwingTestSupport.flush;

import data_access.persistence.InMemoryGameRepository;
import entity.CityLocation;
import interface_adapter.longestroad.LongestRoadViewModel;
import interface_adapter.shared.GameViewModel;
import interface_adapter.shared.ViewManagerModel;
import interface_adapter.shared.ViewManagerModel.Screen;
import interface_adapter.startgame.StartGameController;
import interface_adapter.startgame.StartGamePresenter;
import interface_adapter.startgame.StartMenuViewModel;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.junit.jupiter.api.Test;
import use_case.startgame.StartGameInteractor;
import use_case.weather.WeatherDataAccessInterface;
import use_case.weather.WeatherInteractor;
import use_case.weather.WeatherUnavailableException;

/** The start menu wired to the real use case, as the application will wire it. */
class StartMenuFlowTest {
  private final InMemoryGameRepository repository = new InMemoryGameRepository();
  private final StartMenuViewModel startMenu =
      new StartMenuViewModel(CityLocation.defaults().stream().map(CityLocation::getName).toList());
  private final GameViewModel game = new GameViewModel();
  private final ViewManagerModel viewManager = new ViewManagerModel();
  private final LongestRoadViewModel longestRoadViewModel = new LongestRoadViewModel();
  private boolean weatherDown;

  private final WeatherDataAccessInterface weather =
      city -> {
        if (weatherDown) {
          throw new WeatherUnavailableException("offline");
        }
        return 0; // sunny
      };

  private final GameSetupPanel view =
      new GameSetupPanel(
          startMenu,
          new StartGameController(
              new StartGameInteractor(
                  repository,
                  new WeatherInteractor(weather),
                  new StartGamePresenter(startMenu, game, viewManager, longestRoadViewModel),
                  new Random(1))),
          Runnable::run);

  private void fill(String city, String... names) {
    find(view, "playerCount", JComboBox.class).setSelectedItem(names.length);
    for (int i = 0; i < names.length; i++) {
      find(view, "name" + (i + 1), JTextField.class).setText(names[i]);
    }
    find(view, "city", JComboBox.class).setSelectedItem(city);
  }

  private void clickStart() {
    find(view, "start", JButton.class).doClick();
    flush();
  }

  private String error() {
    return find(view, "startMenuError", JLabel.class).getText();
  }

  @Test
  void validFormStartsTheGameAndMovesToTheGameScreen() {
    fill("Toronto", "Ann", "Bob", "Cat");
    clickStart();

    assertEquals(Screen.GAME, viewManager.getActiveScreen());
    assertNotNull(repository.get());
    assertEquals(3, repository.get().getPlayers().size());
    assertEquals("Ann", game.getCurrentPlayerName());
    assertEquals("Place your settlement", game.getInstruction());
    assertEquals("Weather in Toronto: Sunny", startMenu.getWeatherText());
    assertEquals("Bonus: Lumber x2", startMenu.getBonusText());
    assertEquals(" ", error());
  }

  @Test
  void noCityShowsTheUseCasesMessageAndStaysOnTheMenu() {
    fill(null, "Ann", "Bob");
    clickStart();

    assertEquals("Please select a city.", error());
    assertEquals(Screen.START_MENU, viewManager.getActiveScreen());
    assertNull(repository.get());
  }

  @Test
  void anEmptyNameShowsWhichPlayerNeedsOne() {
    fill("Toronto", "Ann", "");
    clickStart();
    assertEquals("Player 2 needs a name.", error());
    assertEquals(Screen.START_MENU, viewManager.getActiveScreen());
  }

  @Test
  void severalEmptyNamesShowEveryPlayerWhoNeedsOne() {
    fill("Toronto", "", "Bob", "");
    clickStart();
    assertEquals("Players 1 and 3 need names.", error());
    assertEquals(Screen.START_MENU, viewManager.getActiveScreen());
    assertNull(repository.get());
  }

  @Test
  void duplicateNamesAreRefused() {
    fill("Toronto", "Ann", "ann");
    clickStart();
    assertTrue(error().startsWith("Player names must be different"));
    assertNull(repository.get());
  }

  @Test
  void theErrorGoesAwayOnceTheFormIsFixedAndStartedAgain() {
    fill(null, "Ann", "Bob");
    clickStart();
    assertEquals("Please select a city.", error());

    find(view, "city", JComboBox.class).setSelectedItem("London");
    clickStart();
    assertEquals(" ", error());
    assertEquals(Screen.GAME, viewManager.getActiveScreen());
  }

  @Test
  void weatherFailureStillStartsTheGame() {
    weatherDown = true;
    fill("Tokyo", "Ann", "Bob");
    clickStart();

    assertEquals(Screen.GAME, viewManager.getActiveScreen());
    assertEquals("Weather unavailable: normal resource production", startMenu.getWeatherText());
    assertEquals("Bonus: none", startMenu.getBonusText());
  }

  @Test
  void afterNewGameIsRequestedTheMenuIsEmptyAgain() {
    fill("Toronto", "Ann", "Bob");
    clickStart();
    assertEquals(Screen.GAME, viewManager.getActiveScreen());

    startMenu.reset(); // what the restart presenter does when the player leaves the victory screen
    flush();

    assertEquals("", find(view, "name1", JTextField.class).getText());
    assertNull(find(view, "city", JComboBox.class).getSelectedItem());
    assertEquals(List.of(), startMenu.getPlayerNames());
  }
}
