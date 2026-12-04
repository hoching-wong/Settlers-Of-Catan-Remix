package catan.usecase.endturn;

/** Implemented by the presenter. */
public interface EndTurnOutputBoundary {

  /** The turn passed to the next player. */
  void presentTurnEnded(EndTurnOutputData outputData);

  /**
   * The player can still build something, so the turn has not ended yet. Nothing changed. Ask them,
   * and if they are sure, send the request again as confirmed.
   */
  void presentCanStillBuild();

  /** The turn could not be ended. Nothing changed. */
  void presentError(String message);
}
