package catan.entity;

import java.util.Objects;

/** A road a player has built on an edge. */
public class Road {
  private final Player owner;
  private final Edge location;

  /** Creates a road owned by a player on an edge. */
  public Road(Player owner, Edge location) {
    this.owner = Objects.requireNonNull(owner, "owner");
    this.location = Objects.requireNonNull(location, "location");
  }

  public Player getOwner() {
    return owner;
  }

  public Edge getLocation() {
    return location;
  }
}
