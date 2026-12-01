package catan.entity;

/** A settlement worth 1 victory point that produces 1 resource per roll. */
public class Settlement extends Building {
  /** Creates a settlement owned by a player on a vertex. */
  public Settlement(Player owner, Vertex location) {
    super(owner, location);
  }

  @Override
  public int getVictoryPoints() {
    return 1;
  }
}
