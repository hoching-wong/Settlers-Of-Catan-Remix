package catan.interfaceadapter.controller;

import catan.entity.StructureType;
import catan.usecase.selectstructure.SelectStructureInputBoundary;
import catan.usecase.selectstructure.SelectStructureInputData;

/** Called when the player picks Road, Settlement or City from the build menu. */
public class SelectStructureController {
  private final SelectStructureInputBoundary interactor;

  /** Creates a controller that sends the chosen structure to this interactor. */
  public SelectStructureController(SelectStructureInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Asks where the current player can build the chosen structure.
   *
   * @param structure "ROAD", "SETTLEMENT" or "CITY"
   */
  public void execute(String structure) {
    interactor.execute(new SelectStructureInputData(StructureType.valueOf(structure)));
  }
}
