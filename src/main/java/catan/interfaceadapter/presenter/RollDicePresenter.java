package catan.interfaceadapter.presenter;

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
  private static final int SEVEN = 7;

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

  private static String describe(RollDiceOutputData out) {
    if (out.total() == SEVEN) {
      return out.playerName() + " rolled 7. No resources are produced.";
    }
    String rolled =
        out.playerName()
            + " rolled "
            + out.dieOne()
            + " + "
            + out.dieTwo()
            + " = "
            + out.total()
            + ".";
    if (out.gains().isEmpty()) {
      return rolled + " No one received resources.";
    }
    List<String> players = new ArrayList<>();
    for (Map.Entry<String, Map<String, Integer>> player : out.gains().entrySet()) {
      List<String> resources = new ArrayList<>();
      for (Map.Entry<String, Integer> resource : player.getValue().entrySet()) {
        resources.add("+" + resource.getValue() + " " + Text.title(resource.getKey()));
      }
      players.add(player.getKey() + " " + String.join(" ", resources));
    }
    return rolled + " " + String.join(", ", players) + ".";
  }
}
