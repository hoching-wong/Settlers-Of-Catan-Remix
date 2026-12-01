package catan.interfaceadapter.controller;

import catan.entity.StructureType;
import catan.usecase.build.BuildInputBoundary;
import catan.usecase.build.BuildInputData;

/** Called when the player clicks a corner or edge while building. */
public class BuildController {
  private final BuildInputBoundary interactor;

  /** Creates a controller that sends build requests to this interactor. */
  public BuildController(BuildInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Asks the interactor to build a structure at the clicked spot.
   *
   * @param structure  "ROAD", "SETTLEMENT" or "CITY"
   * @param locationId the clicked vertex id (settlement, city) or edge id (road)
   */
  public void execute(String structure, int locationId) {
    interactor.execute(new BuildInputData(StructureType.valueOf(structure), locationId));
  }
}
