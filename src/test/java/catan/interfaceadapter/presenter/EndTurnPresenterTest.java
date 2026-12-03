package catan.interfaceadapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import catan.usecase.endturn.EndTurnOutputData;
import org.junit.jupiter.api.Test;

class EndTurnPresenterTest {
  private final GameViewModel game = new GameViewModel();
  private final EndTurnPresenter presenter = new EndTurnPresenter(game);

  @Test
  void theNextPlayerIsToldToRoll() {
    presenter.presentTurnEnded(new EndTurnOutputData("Ann", "Bob"));
    assertEquals("Bob", game.getCurrentPlayerName());
    assertEquals("Roll the dice", game.getInstruction());
    assertEquals("Ann ended their turn.", game.getMessage());
  }

  @Test
  void refusalShowsTheReasonAndKeepsTheTurn() {
    game.setTurn("Ann", "Roll the dice");
    presenter.presentError("Roll the dice before ending your turn.");
    assertEquals("Roll the dice before ending your turn.", game.getErrorMessage());
    assertEquals("Ann", game.getCurrentPlayerName());
  }

  @Test
  void successClearsTheEarlierError() {
    presenter.presentError("Roll the dice before ending your turn.");
    presenter.presentTurnEnded(new EndTurnOutputData("Ann", "Bob"));
    assertEquals("", game.getErrorMessage());
  }

  @Test
  void rejectsNullViewModel() {
    assertThrows(NullPointerException.class, () -> new EndTurnPresenter(null));
  }

  @Test
  void endingTheTurnClearsTheRolledDiceMenu() {
    RolledDiceViewModel menu = new RolledDiceViewModel();
    menu.setRoll(3, 3, 6, java.util.Map.of("Ann", java.util.Map.of("ORE", 1)));

    new EndTurnPresenter(game, () -> {}, menu)
        .presentTurnEnded(new EndTurnOutputData("Ann", "Bob"));

    assertEquals(0, menu.getTotal());
    assertEquals(java.util.Map.of(), menu.getReceived("Ann"));
  }

  @Test
  void aRefusedEndOfTurnKeepsTheRoll() {
    RolledDiceViewModel menu = new RolledDiceViewModel();
    menu.setRoll(3, 3, 6, java.util.Map.of());

    new EndTurnPresenter(game, () -> {}, menu).presentError("Roll the dice first.");

    assertEquals(6, menu.getTotal());
  }
}
