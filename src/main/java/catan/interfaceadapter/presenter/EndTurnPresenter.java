package catan.interfaceadapter.presenter;

import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.usecase.endturn.EndTurnOutputBoundary;
import catan.usecase.endturn.EndTurnOutputData;
import java.util.List;
import java.util.Objects;

/** Shows the result of ending a turn on the game screen. */
public class EndTurnPresenter implements EndTurnOutputBoundary {
  private final GameViewModel game;
  private final Runnable refreshGameStatus;

  /** Creates a presenter that updates only the game screen. */
  public EndTurnPresenter(GameViewModel game) {
    this(game, () -> {});
  }

  /** Creates a presenter that also refreshes the game status panel after each turn. */
  public EndTurnPresenter(GameViewModel game, Runnable refreshGameStatus) {
    this.game = Objects.requireNonNull(game, "game");
    this.refreshGameStatus = Objects.requireNonNull(refreshGameStatus, "refreshGameStatus");
  }

  @Override
  public void presentTurnEnded(EndTurnOutputData out) {
    game.setTurn(out.nextPlayerName(), Text.ROLL_DICE);
    // Shown at the top as the previous action, so it is not repeated under the board.
    game.setMessage("");
    game.setPreviousAction(
        List.of(ActionPart.words(out.previousPlayerName() + " ended their turn.")));
    refreshGameStatus.run();
  }

  @Override
  public void presentError(String message) {
    game.setError(message);
  }
}
