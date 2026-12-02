package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.controller.GenerateBoardController;
import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.usecase.startgame.StartGameInputData;
import catan.usecase.startgame.StartGameInteractor;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.junit.jupiter.api.Test;

/** Drives the real Swing components without showing a window. */
class StartMenuViewTest {
  private final StartMenuViewModel viewModel =
      new StartMenuViewModel(List.of("Toronto", "London", "Tokyo", "New York"));
  private final List<StartGameInputData> started = new ArrayList<>();
  private final StartGameController controller = new StartGameController(started::add);
  private final StartMenuView view = new StartMenuView(viewModel, controller, Runnable::run);

  // ---- helpers ----

  private JTextField nameField(int playerNumber) {
    return find(view, "name" + playerNumber, JTextField.class);
  }

  @SuppressWarnings("unchecked")
  private JComboBox<Integer> playerCount() {
    return find(view, "playerCount", JComboBox.class);
  }

  @SuppressWarnings("unchecked")
  private JComboBox<String> cityBox() {
    return find(view, "city", JComboBox.class);
  }

  private JButton startButton() {
    return find(view, "start", JButton.class);
  }

  private JLabel errorLabel() {
    return find(view, "startMenuError", JLabel.class);
  }

  /** Waits for everything queued on the Swing thread. */
  private void fill(String city, String... names) {
    playerCount().setSelectedItem(names.length);
    for (int i = 0; i < names.length; i++) {
      nameField(i + 1).setText(names[i]);
    }
    cityBox().setSelectedItem(city);
  }

  // ---- what the player sees at the start ----

  @Test
  void startsWithTwoNameFieldsAndNoCityChosen() {
    assertEquals(2, playerCount().getSelectedItem());
    assertTrue(nameField(1).isVisible());
    assertTrue(nameField(2).isVisible());
    assertFalse(nameField(3).isVisible());
    assertFalse(nameField(4).isVisible());
    assertNull(view.getSelectedCity());
    assertEquals("Start Game", startButton().getText());
    assertTrue(startButton().isEnabled());
    assertEquals(" ", errorLabel().getText());
  }

  @Test
  void offersTwoToFourPlayers() {
    JComboBox<Integer> box = playerCount();
    assertEquals(3, box.getItemCount());
    assertEquals(2, box.getItemAt(0));
    assertEquals(4, box.getItemAt(2));
  }

  @Test
  void offersTheCitiesFromTheViewModel() {
    JComboBox<String> box = cityBox();
    assertEquals(4, box.getItemCount());
    assertEquals("Toronto", box.getItemAt(0));
    assertEquals("New York", box.getItemAt(3));
  }

  @Test
  void thePlayerCountControlsHowManyNameFieldsShow() {
    playerCount().setSelectedItem(4);
    for (int i = 1; i <= 4; i++) {
      assertTrue(nameField(i).isVisible(), "field " + i);
    }
    playerCount().setSelectedItem(3);
    assertTrue(nameField(3).isVisible());
    assertFalse(nameField(4).isVisible());
    playerCount().setSelectedItem(2);
    assertFalse(nameField(3).isVisible());
  }

  // ---- starting a game ----

  @Test
  void startSendsTheNamesAndCityToTheController() {
    fill("Toronto", "Ann", "Bob", "Cat");
    startButton().doClick();

    assertEquals(1, started.size());
    assertEquals(List.of("Ann", "Bob", "Cat"), started.get(0).playerNames());
    assertEquals("Toronto", started.get(0).cityName());
  }

  @Test
  void namesTypedInHiddenFieldsAreIgnored() {
    playerCount().setSelectedItem(4);
    nameField(3).setText("Hidden");
    nameField(4).setText("Hidden too");
    playerCount().setSelectedItem(2);
    nameField(1).setText("Ann");
    nameField(2).setText("Bob");
    cityBox().setSelectedItem("London");
    startButton().doClick();

    assertEquals(List.of("Ann", "Bob"), started.get(0).playerNames());
  }

  @Test
  void noCityChosenSendsNullSoTheUseCaseCanComplain() {
    nameField(1).setText("Ann");
    nameField(2).setText("Bob");
    startButton().doClick();

    assertNull(started.get(0).cityName());
    assertEquals(List.of("Ann", "Bob"), started.get(0).playerNames());
  }

  @Test
  void emptyNamesAreSentAsTheyAreForTheUseCaseToJudge() {
    cityBox().setSelectedItem("Toronto");
    startButton().doClick();
    assertEquals(List.of("", ""), started.get(0).playerNames());
  }

  // ---- name length ----

  @Test
  void theNameLimitMatchesTheUseCase() {
    assertEquals(StartGameInteractor.MAX_NAME_LENGTH, StartMenuView.MAX_NAME_LENGTH);
  }

  @Test
  void everyNameFieldStopsAtTwentyCharacters() {
    playerCount().setSelectedItem(4);
    for (int i = 1; i <= 4; i++) {
      nameField(i).setText("abcdefghijklmnopqrstuvwxyz");
      assertEquals("abcdefghijklmnopqrst", nameField(i).getText(), "field " + i);
    }
  }

  @Test
  void spacesCountTowardsTheTwentyCharacters() {
    nameField(1).setText("     Ann Annabelle Smith");
    assertEquals(20, nameField(1).getText().length());
    assertEquals("     Ann Annabelle S", nameField(1).getText());
  }

  @Test
  void fullLengthNameIsSentWithItsSpacesForTheUseCaseToTrim() {
    fill("Toronto", " Annabelle Smithson ", "Bob");
    startButton().doClick();
    assertEquals(List.of(" Annabelle Smithson ", "Bob"), started.get(0).playerNames());
  }

  @Test
  void theNameFieldsAreWideEnoughForTwentyCharacters() {
    assertEquals(StartMenuView.MAX_NAME_LENGTH, nameField(1).getColumns());
  }

  // ---- long errors ----

  private static final String LONG_ERROR =
      "Player names must be different: \"WWWWWWWWWWWWWWWWWWWW\" is used twice.";

  private void showError(String message) {
    viewModel.setError(message);
    flush();
  }

  private void layOut() {
    view.setSize(1200, 800);
    view.doLayout();
  }

  @Test
  void longErrorDoesNotStretchTheButtonsOrFields() {
    layOut();
    final int buttonWidth = startButton().getWidth();
    final int fieldWidth = nameField(1).getWidth();
    final int formWidth = view.getPreferredSize().width;

    showError(LONG_ERROR);
    layOut();

    assertTrue(errorLabel().getText().contains(LONG_ERROR), "the error is shown");
    assertEquals(buttonWidth, startButton().getWidth());
    assertEquals(buttonWidth, find(view, "rules", JButton.class).getWidth());
    assertEquals(fieldWidth, nameField(1).getWidth());
    assertEquals(formWidth, view.getPreferredSize().width);
  }

  @Test
  void longErrorWrapsButStillShowsTheWholeMessage() {
    showError("Player 2 needs a name.");
    final int oneLineHeight = errorLabel().getPreferredSize().height;

    showError(LONG_ERROR);

    String text = errorLabel().getText();
    assertTrue(text.startsWith("<html>"));
    assertTrue(text.contains(LONG_ERROR));
    assertTrue(errorLabel().getPreferredSize().height > oneLineHeight);
  }

  @Test
  void shortErrorIsShownAsPlainText() {
    showError("Player 2 needs a name.");
    assertEquals("Player 2 needs a name.", errorLabel().getText());
  }

  @Test
  void htmlInWrappedErrorIsShownAsText() {
    showError(LONG_ERROR + " <b>Bold & big</b>");
    String text = errorLabel().getText();
    assertTrue(text.contains("&lt;b&gt;Bold &amp; big&lt;/b&gt;"));
    assertFalse(text.contains("<b>"));
  }

  @Test
  void theButtonIsDisabledWhileTheGameStartsAndComesBack() {
    List<Runnable> queued = new ArrayList<>();
    Executor holding = queued::add;
    StartMenuView slow = new StartMenuView(viewModel, controller, holding);
    JButton button = find(slow, "start", JButton.class);

    button.doClick();
    assertFalse(button.isEnabled());
    assertEquals("Starting...", button.getText());
    assertTrue(started.isEmpty(), "nothing has run yet");

    queued.get(0).run();
    flush();
    assertEquals(1, started.size());
    assertTrue(button.isEnabled());
    assertEquals("Start Game", button.getText());
  }

  @Test
  void theButtonComesBackEvenIfStartingFails() {
    StartGameController failing =
        new StartGameController(
            data -> {
              throw new IllegalStateException("boom");
            });
    StartMenuView broken =
        new StartMenuView(
            viewModel,
            failing,
            command -> {
              try {
                command.run();
              } catch (IllegalStateException expected) {
                // the executor's thread would report this; the button must still come back
              }
            });
    JButton button = find(broken, "start", JButton.class);
    button.doClick();
    flush();
    assertTrue(button.isEnabled());
    assertEquals("Start Game", button.getText());
  }

  // ---- generating the board (UC8) ----

  @Test
  void startGameGeneratesTheBoardFirstAndThenStartsTheGame() {
    List<String> calls = new ArrayList<>();
    StartMenuView withBoard =
        new StartMenuView(
            viewModel, new StartGameController(data -> calls.add("start")), Runnable::run);
    withBoard.setGenerateBoardController(
        new GenerateBoardController(
            data -> {
              assertNull(data.seed(), "a different board every game");
              calls.add("generate");
            }));
    find(withBoard, "city", JComboBox.class).setSelectedItem("Toronto");
    find(withBoard, "start", JButton.class).doClick();
    assertEquals(List.of("generate", "start"), calls);
  }

  @Test
  void eachPressGeneratesNewBoard() {
    int[] generated = {0};
    view.setGenerateBoardController(new GenerateBoardController(data -> generated[0]++));
    startButton().doClick();
    flush(); // the button comes back on the Swing thread
    startButton().doClick();
    assertEquals(2, generated[0]);
    assertEquals(2, started.size());
  }

  @Test
  void withoutBoardControllerTheGameStillStarts() {
    cityBox().setSelectedItem("Toronto");
    startButton().doClick();
    assertEquals(1, started.size());
  }

  // ---- reacting to the view model ----

  @Test
  void anErrorFromThePresenterIsShown() {
    viewModel.setError("Please select a city.");
    flush();
    assertEquals("Please select a city.", errorLabel().getText());
  }

  @Test
  void theErrorIsClearedWhenTheViewModelClearsIt() {
    viewModel.setError("Please select a city.");
    flush();
    viewModel.setError("");
    flush();
    assertEquals(" ", errorLabel().getText());
  }

  @Test
  void updatesFromBackgroundThreadAreShown() throws InterruptedException {
    Thread worker = new Thread(() -> viewModel.setError("Player 2 needs a name."));
    worker.start();
    worker.join();
    flush();
    assertEquals("Player 2 needs a name.", errorLabel().getText());
  }

  @Test
  void successfulStartKeepsWhatWasTyped() {
    fill("Toronto", "Ann", "Bob");
    viewModel.setGameStarted(List.of("Ann", "Bob"), "Toronto", "w", "b");
    flush();
    assertEquals("Ann", nameField(1).getText());
    assertEquals("Toronto", view.getSelectedCity());
  }

  @Test
  void resettingTheMenuForNewGameClearsTheForm() {
    fill("London", "Ann", "Bob", "Cat", "Dan");
    viewModel.setGameStarted(List.of("Ann", "Bob", "Cat", "Dan"), "London", "w", "b");
    viewModel.reset();
    flush();

    assertEquals(2, playerCount().getSelectedItem());
    for (int i = 1; i <= 4; i++) {
      assertEquals("", nameField(i).getText(), "field " + i);
    }
    assertNull(view.getSelectedCity());
    assertFalse(nameField(3).isVisible());
    assertEquals(" ", errorLabel().getText());
  }

  // ---- construction ----

  @Test
  void constructorRejectsNulls() {
    assertThrows(
        NullPointerException.class, () -> new StartMenuView(null, controller, Runnable::run));
    assertThrows(
        NullPointerException.class, () -> new StartMenuView(viewModel, null, Runnable::run));
    assertThrows(NullPointerException.class, () -> new StartMenuView(viewModel, controller, null));
  }
}
