package interface_adapter.rolldice;

import java.util.Objects;
import use_case.rolldice.RollDiceInputBoundary;
import use_case.rolldice.RollDiceInputData;

/** Passes the Roll Dice button press from the view to the use case. */
public class RollDiceController {
  private final RollDiceInputBoundary rollDice;

  /**
   * Creates the controller.
   *
   * @param rollDice the use case to call
   */
  public RollDiceController(RollDiceInputBoundary rollDice) {
    this.rollDice = Objects.requireNonNull(rollDice, "rollDice");
  }

  /** Called when the Roll Dice button is pressed. */
  public void rollDice() {
    rollDice.rollDice(new RollDiceInputData());
  }
}
