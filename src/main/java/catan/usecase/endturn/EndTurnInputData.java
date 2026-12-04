package catan.usecase.endturn;

/**
 * Ending a turn always applies to the current player of the current game.
 *
 * @param confirmed true if the player was already told they can still build, and wants to end the
 *     turn anyway
 */
public record EndTurnInputData(boolean confirmed) {

  /** A first request to end the turn, not confirmed yet. */
  public EndTurnInputData() {
    this(false);
  }
}
