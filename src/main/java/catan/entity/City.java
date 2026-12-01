package catan.entity;

/** An upgraded settlement worth 2 victory points that produces 2 resources per roll. */
public class City extends Building {
  /** Creates a city owned by a player on a vertex. */
  public City(Player owner, Vertex location) {
    super(owner, location);
  }

  @Override
  public int getVictoryPoints() {
    return 2;
  }
}
