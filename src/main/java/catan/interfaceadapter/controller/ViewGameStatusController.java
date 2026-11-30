package catan.interfaceadapter.controller;

import catan.usecase.viewgamestatus.ViewGameStatusInputBoundary;
import java.util.Objects;

/** Controller for requesting the current game status. */
public class ViewGameStatusController {
  private final ViewGameStatusInputBoundary interactor;

  /**
   * Creates a controller for requesting game status updates.
   *
   * @param interactor the input boundary for viewing game status
   * @throws NullPointerException if interactor is null
   */
  public ViewGameStatusController(ViewGameStatusInputBoundary interactor) {
    this.interactor = Objects.requireNonNull(interactor);
  }

  /** Requests the latest game status through the input boundary. */
  public void execute() {
    interactor.viewGameStatus();
  }
}
