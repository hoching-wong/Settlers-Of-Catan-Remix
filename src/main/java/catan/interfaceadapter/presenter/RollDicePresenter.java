package catan.interfaceadapter.presenter;

import catan.interfaceadapter.viewmodel.ActionPart;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import catan.usecase.rolldice.RollDiceOutputBoundary;
import catan.usecase.rolldice.RollDiceOutputData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Shows the roll and what each player received, and tells the player what to do next. */
public class RollDicePresenter implements RollDiceOutputBoundary {
  private final GameViewModel game;
  private final Runnable refreshGameStatus;
  private final RolledDiceViewModel rolledDice;

  /**
   * Creates a presenter that does nothing extra after a roll.
   *
   * @param game the view model to update
   */
  public RollDicePresenter(GameViewModel game) {
    this(game, () -> {});
  }

  /**
   * Creates a presenter that runs a callback after a successful roll.
   *
   * @param game the view model to update
   * @param refreshGameStatus run after a successful roll, for example to refresh the Game Status
   *     panel. It is not run when the roll fails.
   */
  public RollDicePresenter(GameViewModel game, Runnable refreshGameStatus) {
    this(game, refreshGameStatus, null);
  }

  /**
   * Creates a presenter that shows each roll in the Rolled Dice menu instead of in a line on the
   * game screen.
   *
   * @param game the view model to update
   * @param refreshGameStatus run after a successful roll
   * @param rolledDice the Rolled Dice menu, or null for none
   */
  public RollDicePresenter(
      GameViewModel game, Runnable refreshGameStatus, RolledDiceViewModel rolledDice) {
    this.game = Objects.requireNonNull(game, "game");
    this.refreshGameStatus = Objects.requireNonNull(refreshGameStatus, "refreshGameStatus");
    this.rolledDice = rolledDice;
  }

  @Override
  public void presentRolled(RollDiceOutputData out) {
    game.setTurn(out.playerName(), Text.BUILD_TRADE_OR_END_TURN);
    // The roll is shown at the top as the previous action, so it is not repeated under the board.
    game.setMessage("");
    game.setPreviousAction(describe(out));
    game.setTurn(out.playerName(), Text.BUILD_OR_END_TURN);
    if (rolledDice == null) {
      game.setMessage(describe(out));
    } else {
      // The Rolled Dice menu shows the roll, so the line under the buttons is cleared.
      game.setMessage("");
      rolledDice.setRoll(out.dieOne(), out.dieTwo(), out.total(), out.gains());
    }
    refreshGameStatus.run();
  }

  @Override
  public void presentError(String message) {
    game.setError(message);
  }

  /**
   * "Ann rolled an 8." and then, on the line under it, who got what, such as "Ann got 1 Lumber 2
   * Grain, Bob got 1 Ore.", or "No resources were distributed." Only players who received something
   * are named.
   */
  private static List<ActionPart> describe(RollDiceOutputData out) {
    List<ActionPart> parts = new ArrayList<>();
    parts.add(
        ActionPart.words(out.playerName() + " rolled " + Text.withArticle(out.total()) + "."));
    parts.add(ActionPart.lineBreak());
    if (out.gains().isEmpty()) {
      parts.add(ActionPart.words("No resources were distributed."));
      return parts;
    }
    String before = "";
    for (Map.Entry<String, Map<String, Integer>> player : out.gains().entrySet()) {
      parts.add(ActionPart.words(before + player.getKey() + " got "));
      String gap = "";
      for (Map.Entry<String, Integer> resource : player.getValue().entrySet()) {
        if (!gap.isEmpty()) {
          parts.add(ActionPart.words(gap));
        }
        parts.add(Text.amount(resource.getValue(), resource.getKey()));
        gap = " ";
      }
      before = ", ";
    }
    parts.add(ActionPart.words("."));
    return parts;
  }
}
