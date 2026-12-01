package catan.usecase.placeinitial;

/** Places the current player's initial settlement or road during setup, in snake order. */
public interface PlaceInitialInputBoundary {

  /** Places the next initial settlement or road at the clicked spot. */
  void placeInitial(PlaceInitialInputData inputData);
}
