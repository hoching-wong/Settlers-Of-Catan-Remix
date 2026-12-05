package use_case;

import entity.Board;
import entity.Game;
import use_case.port.BoardRepository;
import use_case.port.GameRepository;

/** Keeps the board and game in fields so tests can set them up and check them directly. */
public class FakeGameRepository implements GameRepository, BoardRepository {
  public Board board;
  public Game game;
  public int gameSaves;

  @Override
  public void saveBoard(Board board) {
    this.board = board;
  }

  @Override
  public Board getBoard() {
    return board;
  }

  @Override
  public void save(Game game) {
    this.game = game;
    gameSaves++;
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
