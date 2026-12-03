package catan.interfaceadapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.usecase.endturn.EndTurnOutputData;
import java.util.List;
import org.junit.jupiter.api.Test;

class EndTurnPresenterTest {
  private final GameViewModel game = new GameViewModel();
  private final EndTurnPresenter presenter = new EndTurnPresenter(game);

  @Test
  void theNextPlayerIsToldToRoll() {
    presenter.presentTurnEnded(new EndTurnOutputData("Ann", "Bob"));
    assertEquals("Bob", game.getCurrentPlayerName());
    assertEquals("Roll Dice", game.getInstruction());
    assertEquals(List.of(ActionPart.words("Ann ended their turn.")), game.getPreviousAction());
    assertEquals("", game.getMessage(), "it is shown at the top, not under the board");
  }

  @Test
  void refusalShowsTheReasonAndKeepsTheTurn() {
    game.setTurn("Ann", "Roll Dice");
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
}
