package data_access.persistence;

import entity.Game;
import java.util.Objects;
import use_case.port.GameRepository;

/** Keeps the current game in memory. It is lost when the program closes. */
public class InMemoryGameRepository implements GameRepository {
  private Game game;

  @Override
  public void save(Game game) {
    this.game = Objects.requireNonNull(game, "game");
  }

  @Override
  public Game get() {
    return game;
  }

  @Override
  public void clear() {
    game = null;
  }
}
