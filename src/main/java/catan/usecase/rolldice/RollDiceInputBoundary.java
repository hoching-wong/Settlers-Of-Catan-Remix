package catan.usecase.rolldice;

/** The current player rolls the dice and collects the resources it produces. */
public interface RollDiceInputBoundary {

  /**
   * Rolls the dice for the current player and hands out the resources.
   *
   * @param inputData the roll request
   */
  void rollDice(RollDiceInputData inputData);
}
