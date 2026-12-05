package interface_adapter.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import interface_adapter.endturn.EndTurnController;
import interface_adapter.placeinitial.PlaceInitialController;
import interface_adapter.restartgame.RestartGameController;
import interface_adapter.rolldice.RollDiceController;
import interface_adapter.startgame.StartGameController;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.endturn.EndTurnInputBoundary;
import use_case.endturn.EndTurnInputData;
import use_case.placeinitial.PlaceInitialInputBoundary;
import use_case.placeinitial.PlaceInitialInputData;
import use_case.restartgame.RestartGameInputBoundary;
import use_case.restartgame.RestartGameInputData;
import use_case.rolldice.RollDiceInputBoundary;
import use_case.rolldice.RollDiceInputData;
import use_case.startgame.StartGameInputBoundary;
import use_case.startgame.StartGameInputData;

/** Each controller turns a click into the input data for its use case. */
class ControllersTest {

  @Test
  void startGameControllerPassesNamesAndCity() {
    List<StartGameInputData> received = new ArrayList<>();
    StartGameInputBoundary boundary = received::add;

    new StartGameController(boundary).startGame(List.of("Ann", "Bob"), "Toronto");

    assertEquals(1, received.size());
    assertEquals(List.of("Ann", "Bob"), received.get(0).playerNames());
    assertEquals("Toronto", received.get(0).cityName());
  }

  @Test
  void startGameControllerPassesMissingCityOn() {
    List<StartGameInputData> received = new ArrayList<>();
    new StartGameController(received::add).startGame(List.of("Ann", "Bob"), null);
    assertNull(received.get(0).cityName());
  }

  @Test
  void placeInitialControllerPassesTheClickedId() {
    List<PlaceInitialInputData> received = new ArrayList<>();
    PlaceInitialInputBoundary boundary = received::add;

    PlaceInitialController controller = new PlaceInitialController(boundary);
    controller.place(17);
    controller.place(0);

    assertEquals(List.of(new PlaceInitialInputData(17), new PlaceInitialInputData(0)), received);
  }

  @Test
  void endTurnControllerCallsTheUseCase() {
    List<EndTurnInputData> received = new ArrayList<>();
    EndTurnInputBoundary boundary = received::add;

    new EndTurnController(boundary).endTurn();

    assertEquals(1, received.size());
  }

  @Test
  void endTurnIsOnlyConfirmedAfterThePlayerSaysYes() {
    List<EndTurnInputData> received = new ArrayList<>();
    EndTurnController controller = new EndTurnController(received::add);

    controller.endTurn();
    controller.confirmEndTurn();

    assertEquals(List.of(new EndTurnInputData(false), new EndTurnInputData(true)), received);
  }

  @Test
  void rollDiceControllerCallsTheUseCaseEachTimeItIsPressed() {
    List<RollDiceInputData> received = new ArrayList<>();
    RollDiceInputBoundary boundary = received::add;

    RollDiceController controller = new RollDiceController(boundary);
    controller.rollDice();
    assertEquals(1, received.size());

    controller.rollDice();
    assertEquals(List.of(new RollDiceInputData(), new RollDiceInputData()), received);
  }

  @Test
  void restartControllerCallsTheUseCase() {
    List<RestartGameInputData> received = new ArrayList<>();
    RestartGameInputBoundary boundary = received::add;

    new RestartGameController(boundary).returnToMenu();

    assertEquals(List.of(new RestartGameInputData()), received);
  }

  @Test
  void controllersRejectNullUseCase() {
    assertThrows(NullPointerException.class, () -> new StartGameController(null));
    assertThrows(NullPointerException.class, () -> new PlaceInitialController(null));
    assertThrows(NullPointerException.class, () -> new EndTurnController(null));
    assertThrows(NullPointerException.class, () -> new RollDiceController(null));
    assertThrows(NullPointerException.class, () -> new RestartGameController(null));
  }
}
