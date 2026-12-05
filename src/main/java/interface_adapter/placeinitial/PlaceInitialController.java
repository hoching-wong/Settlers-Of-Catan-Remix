package interface_adapter.placeinitial;

import java.util.Objects;
import use_case.placeinitial.PlaceInitialInputBoundary;
import use_case.placeinitial.PlaceInitialInputData;

/** Passes a board click during initial placement to the place initial use case. */
public class PlaceInitialController {
  private final PlaceInitialInputBoundary placeInitial;

  /** Creates the controller for the given use case. */
  public PlaceInitialController(PlaceInitialInputBoundary placeInitial) {
    this.placeInitial = Objects.requireNonNull(placeInitial, "placeInitial");
  }

  /** Called when the player clicks a vertex (settlement) or an edge (road) during setup. */
  public void place(int locationId) {
    placeInitial.placeInitial(new PlaceInitialInputData(locationId));
  }
}
