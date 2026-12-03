package catan.interfaceadapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import catan.usecase.rolldice.RollDiceOutputData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Checks what the presenter puts into the view model. How the view model handles the turn, message
 * and error is tested in GameViewModelTest.
 */
class RollDicePresenterTest {
  private final GameViewModel game = new GameViewModel();
  private final RollDicePresenter presenter = new RollDicePresenter(game);

  private static RollDiceOutputData rolled(
      String player, int dieOne, int dieTwo, Map<String, Map<String, Integer>> gains) {
    return new RollDiceOutputData(player, dieOne, dieTwo, dieOne + dieTwo, gains);
  }

  /** The previous action as text, with a line break written as a new line. */
  private String previousAction() {
    StringBuilder line = new StringBuilder();
    for (ActionPart part : game.getPreviousAction()) {
      line.append(part.text());
    }
    return line.toString();
  }

  // ---- a roll ----

  @Test
  void theRollIsShownAndThePlayerIsToldWhatToDoNext() {
    Map<String, Map<String, Integer>> gains = new LinkedHashMap<>();
    gains.put("Bob", Map.of("LUMBER", 2));
    gains.put("Ann", Map.of("GRAIN", 1));

    presenter.presentRolled(rolled("Ann", 3, 4, gains));

    assertEquals("Ann", game.getCurrentPlayerName());
    assertEquals("Build, Trade, End Turn", game.getInstruction());
    assertEquals("Ann rolled a 7.\nBob got 2 Lumber, Ann got 1 Grain.", previousAction());
  }

  @Test
  void theRollIsNotRepeatedUnderTheBoard() {
    game.setMessage("Bob ended their turn.");

    presenter.presentRolled(rolled("Ann", 3, 4, Map.of()));

    assertEquals("", game.getMessage());
  }

  @Test
  void eachAmountCarriesItsResourceSoTheViewCanDrawItsSymbol() {
    Map<String, Integer> bobsGains = new LinkedHashMap<>();
    bobsGains.put("LUMBER", 2);
    bobsGains.put("ORE", 1);
    Map<String, Map<String, Integer>> gains = new LinkedHashMap<>();
    gains.put("Bob", bobsGains);

    presenter.presentRolled(rolled("Ann", 4, 5, gains));

    assertEquals(
        List.of(
            ActionPart.words("Ann rolled a 9."),
            ActionPart.lineBreak(),
            ActionPart.words("Bob got "),
            ActionPart.resource("2 Lumber", "LUMBER"),
            ActionPart.words(" "),
            ActionPart.resource("1 Ore", "ORE"),
            ActionPart.words(".")),
        game.getPreviousAction());
  }

  @Test
  void playerWhoReceivesSeveralResourcesHasThemAllListed() {
    Map<String, Integer> bobsGains = new LinkedHashMap<>();
    bobsGains.put("LUMBER", 2);
    bobsGains.put("ORE", 1);
    Map<String, Map<String, Integer>> gains = new LinkedHashMap<>();
    gains.put("Bob", bobsGains);
    gains.put("Ann", Map.of("GRAIN", 1));

    presenter.presentRolled(rolled("Ann", 4, 4, gains));

    assertEquals("Ann rolled an 8.\nBob got 2 Lumber 1 Ore, Ann got 1 Grain.", previousAction());
  }

  @Test
  void elevenAndEightTakeAn() {
    presenter.presentRolled(rolled("Ann", 5, 6, Map.of()));
    assertEquals("Ann rolled an 11.\nNo resources were distributed.", previousAction());

    presenter.presentRolled(rolled("Ann", 1, 1, Map.of()));
    assertEquals("Ann rolled a 2.\nNo resources were distributed.", previousAction());
  }

  @Test
  void whenNobodyReceivesAnythingItSaysSo() {
    presenter.presentRolled(rolled("Ann", 4, 2, Map.of()));

    assertEquals("Ann rolled a 6.\nNo resources were distributed.", previousAction());
    assertEquals("Build, Trade, End Turn", game.getInstruction());
  }

  @Test
  void successClearsTheEarlierError() {
    presenter.presentError("You have already rolled this turn.");
    presenter.presentRolled(rolled("Ann", 4, 2, Map.of()));

    assertEquals("", game.getErrorMessage());
  }

  @Test
  void rollTellsTheViewTheTurnAndThePreviousActionChanged() {
    List<String> events = new ArrayList<>();
    game.addPropertyChangeListener(event -> events.add(event.getPropertyName()));

    presenter.presentRolled(rolled("Ann", 4, 2, Map.of()));

    assertTrue(events.contains(GameViewModel.TURN));
    assertTrue(events.contains(GameViewModel.PREVIOUS_ACTION));
  }

  @Test
  void rollRefreshesTheGameStatusOnce() {
    int[] refreshes = {0};
    RollDicePresenter withRefresh = new RollDicePresenter(game, () -> refreshes[0]++);

    withRefresh.presentRolled(rolled("Ann", 4, 2, Map.of()));

    assertEquals(1, refreshes[0]);
  }

  // ---- a refusal ----

  @Test
  void refusalShowsTheReasonAndChangesNothingElse() {
    game.setTurn("Ann", "Roll Dice");
    game.setMessage("Bob ended their turn.");

    presenter.presentError("You have already rolled this turn.");

    assertEquals("You have already rolled this turn.", game.getErrorMessage());
    assertEquals("Ann", game.getCurrentPlayerName());
    assertEquals("Roll Dice", game.getInstruction());
    assertEquals("Bob ended their turn.", game.getMessage());
  }

  @Test
  void refusalDoesNotRefreshTheGameStatus() {
    int[] refreshes = {0};
    RollDicePresenter withRefresh = new RollDicePresenter(game, () -> refreshes[0]++);

    withRefresh.presentError("You have already rolled this turn.");

    assertEquals(0, refreshes[0]);
  }

  // ---- construction ----

  @Test
  void rejectsNullViewModel() {
    assertThrows(NullPointerException.class, () -> new RollDicePresenter(null));
    assertThrows(NullPointerException.class, () -> new RollDicePresenter(null, () -> {}));
  }

  @Test
  void rejectsNullRefreshCallback() {
    assertThrows(NullPointerException.class, () -> new RollDicePresenter(game, null));
  }

  // ---- the Rolled Dice menu ----

  @Test
  void theRollAndWhatEachPlayerReceivedGoToTheRolledDiceMenu() {
    RolledDiceViewModel menu = new RolledDiceViewModel();
    Map<String, Map<String, Integer>> gains = new LinkedHashMap<>();
    gains.put("Bob", Map.of("LUMBER", 2));

    new RollDicePresenter(game, () -> {}, menu).presentRolled(rolled("Ann", 4, 2, gains));

    assertEquals(4, menu.getDieOne());
    assertEquals(2, menu.getDieTwo());
    assertEquals(6, menu.getTotal());
    assertEquals(Map.of("LUMBER", 2), menu.getReceived("Bob"));
  }

  @Test
  void withTheRolledDiceMenuTheRollIsNotRepeatedUnderTheButtons() {
    game.setMessage("Bob ended their turn.");

    new RollDicePresenter(game, () -> {}, new RolledDiceViewModel())
        .presentRolled(rolled("Ann", 4, 2, Map.of()));

    assertEquals("", game.getMessage());
    assertEquals("Build, Trade, End Turn", game.getInstruction());
  }

  @Test
  void aRefusedRollLeavesTheRolledDiceMenuAlone() {
    RolledDiceViewModel menu = new RolledDiceViewModel();

    new RollDicePresenter(game, () -> {}, menu).presentError("You have already rolled.");

    assertEquals(0, menu.getTotal());
  }
}
