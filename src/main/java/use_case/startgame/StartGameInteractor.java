package use_case.startgame;

import entity.Board;
import entity.BoardFactory;
import entity.Dice;
import entity.Game;
import entity.GamePhase;
import entity.Player;
import entity.WeatherData;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.StringJoiner;
import use_case.placeinitial.InitialPlacements;
import use_case.port.BoardRepository;
import use_case.port.GameRepository;
import use_case.weather.WeatherInputBoundary;
import use_case.weather.WeatherInputData;
import use_case.weather.WeatherOutputData;

/** Handles starting a new game, including retrieving weather data. */
public class StartGameInteractor implements StartGameInputBoundary {

  /**
   * The most characters a player name may have, counting spaces. Spaces at either end are removed
   * afterwards, so the saved name can be shorter.
   */
  public static final int MAX_NAME_LENGTH = 20;

  private final GameRepository gameRepository;
  private final WeatherInputBoundary weatherInteractor;
  private final StartGameOutputBoundary outputBoundary;
  private final Random random;
  private final BoardRepository boardRepository;

  /**
   * Without a board repository: every game gets a new random board made here.
   *
   * @param random used for the board layout and the dice; pass a seeded one in tests
   */
  public StartGameInteractor(
      GameRepository gameRepository,
      WeatherInputBoundary weatherInteractor,
      StartGameOutputBoundary outputBoundary,
      Random random) {
    this(gameRepository, weatherInteractor, outputBoundary, random, new NoGeneratedBoard());
  }

  /**
   * The game is played on the board the generate-board use case (UC8) stored in {@code
   * boardRepository}, so it is the same board the player sees. If none has been generated, a random
   * board is made here instead.
   *
   * @param random used for the dice, and for the board when none was generated
   */
  public StartGameInteractor(
      GameRepository gameRepository,
      WeatherInputBoundary weatherInteractor,
      StartGameOutputBoundary outputBoundary,
      Random random,
      BoardRepository boardRepository) {

    this.gameRepository = Objects.requireNonNull(gameRepository, "gameRepository");
    this.weatherInteractor = Objects.requireNonNull(weatherInteractor, "weatherInteractor");
    this.outputBoundary = Objects.requireNonNull(outputBoundary, "outputBoundary");
    this.random = Objects.requireNonNull(random, "random");
    this.boardRepository = Objects.requireNonNull(boardRepository, "boardRepository");
  }

  /**
   * Validates the input and starts a new game.
   *
   * @param inputData the information required to start a game
   */
  @Override
  public void startGame(StartGameInputData inputData) {
    Objects.requireNonNull(inputData, "inputData");

    // Never replace a game that is still being played.
    Game current = gameRepository.get();

    if (current != null && current.getPhase() != GamePhase.GAME_OVER) {
      outputBoundary.presentError("A game is already in progress.");
      return;
    }

    List<String> names = new ArrayList<>();
    String nameError = validateNames(inputData.playerNames(), names);

    if (nameError != null) {
      outputBoundary.presentError(nameError);
      return;
    }

    WeatherOutputData weatherOutputData;

    try {
      weatherOutputData = weatherInteractor.execute(new WeatherInputData(inputData.cityName()));
    } catch (IllegalArgumentException exception) {
      outputBoundary.presentError(exception.getMessage());
      return;
    }

    WeatherData weather =
        weatherOutputData.isWeatherAvailable()
            ? WeatherData.fromWmoCode(weatherOutputData.getWeatherCode())
            : WeatherData.none();

    List<Player> players = new ArrayList<>();

    for (String name : names) {
      players.add(new Player(name));
    }

    Board board = takeBoard();
    Game game = new Game(board, players, weather, new Dice(random));

    game.startGame();
    gameRepository.save(game);

    outputBoundary.presentGameStarted(
        new StartGameOutputData(
            List.copyOf(names),
            weatherOutputData.getCityName(),
            weatherOutputData.isWeatherAvailable(),
            weather.getCondition() == null ? null : weather.getCondition().name(),
            weather.getBonusResource() == null ? null : weather.getBonusResource().name(),
            weather.getMultiplier(),
            InitialPlacements.validLocations(game)));
  }

  /**
   * The generated board, which is then removed from the repository so the next game gets a new one.
   * A random board if none was generated.
   */
  private Board takeBoard() {
    Board generated = boardRepository.getBoard();
    if (generated == null) {
      return BoardFactory.createStandardBoard(random);
    }
    boardRepository.saveBoard(null);
    return generated;
  }

  /** Used when there is no generate-board use case: never has a board. */
  private static final class NoGeneratedBoard implements BoardRepository {
    @Override
    public void saveBoard(Board board) {
      // nothing is kept
    }

    @Override
    public Board getBoard() {
      return null;
    }
  }

  /**
   * Validates player names and stores the trimmed names.
   *
   * @param names the original player names
   * @param cleanNames the list used to store validated names
   * @return an error message, or null if the names are valid
   */
  private static String validateNames(List<String> names, List<String> cleanNames) {

    if (names.size() < Game.MIN_PLAYERS || names.size() > Game.MAX_PLAYERS) {

      return "Please choose " + Game.MIN_PLAYERS + " to " + Game.MAX_PLAYERS + " players.";
    }

    List<Integer> unnamedPlayers = new ArrayList<>();

    for (int i = 0; i < names.size(); i++) {
      String name = names.get(i);

      if (name == null || name.isBlank()) {
        unnamedPlayers.add(i + 1);
      } else {
        cleanNames.add(name.trim());
      }
    }

    if (!unnamedPlayers.isEmpty()) {
      return missingNamesMessage(unnamedPlayers);
    }

    Set<String> seen = new HashSet<>();

    for (String name : cleanNames) {
      if (!seen.add(name.toLowerCase(Locale.ROOT))) {
        return "Player names must be different: \"" + name + "\" is used twice.";
      }
    }

    for (int i = 0; i < cleanNames.size(); i++) {
      if (cleanNames.get(i).length() > MAX_NAME_LENGTH) {
        return "Player " + (i + 1) + "'s name can be at most " + MAX_NAME_LENGTH + " characters.";
      }
    }

    return null;
  }

  /**
   * Builds the message that lists every player who has no name.
   *
   * @param playerNumbers the numbers of the players without a name, in order; never empty
   * @return for example "Player 2 needs a name." or "Players 1, 3 and 4 need names."
   */
  private static String missingNamesMessage(List<Integer> playerNumbers) {
    if (playerNumbers.size() == 1) {
      return "Player " + playerNumbers.get(0) + " needs a name.";
    }

    int last = playerNumbers.size() - 1;
    StringJoiner leading = new StringJoiner(", ");

    for (int number : playerNumbers.subList(0, last)) {
      leading.add(String.valueOf(number));
    }

    return "Players " + leading + " and " + playerNumbers.get(last) + " need names.";
  }
}
