package catan.usecase.endturn;

/** The current player ends their turn and play passes to the next player. */
public interface EndTurnInputBoundary {

  /** Ends the current player's turn. */
  void endTurn(EndTurnInputData inputData);
}
