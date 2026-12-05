package use_case.port;

import entity.Game;

/**
 * Where the one current game is kept between use case calls. Implemented in the framework layer.
 */
public interface GameRepository {

  /** Stores the game as the current one, replacing any earlier game. */
  void save(Game game);

  /**
   * The current live game, or null if there is none. Collaborating use cases work on the same
   * instance until it is replaced or cleared; the coordinating use case saves the changes.
   */
  Game get();

  /** Forgets the current game, for example when restarting. */
  void clear();
}
