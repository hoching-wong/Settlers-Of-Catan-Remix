package catan.interfaceadapter.controller;

import catan.usecase.endturn.EndTurnInputBoundary;
import catan.usecase.endturn.EndTurnInputData;
import java.util.Objects;

/** Passes an End Turn click to the end turn use case. */
public class EndTurnController {
  private final EndTurnInputBoundary endTurn;

  /** Creates the controller for the given use case. */
  public EndTurnController(EndTurnInputBoundary endTurn) {
    this.endTurn = Objects.requireNonNull(endTurn, "endTurn");
  }

  /** Called when the End Turn button is pressed. */
  public void endTurn() {
    endTurn.endTurn(new EndTurnInputData());
  }

  /** Called when the player is asked whether to end their turn and says yes. */
  public void confirmEndTurn() {
    endTurn.endTurn(new EndTurnInputData(true));
  }
}
