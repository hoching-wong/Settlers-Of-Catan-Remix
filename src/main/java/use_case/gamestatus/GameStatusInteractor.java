package use_case.gamestatus;

import entity.Game;
import entity.Player;
import entity.ResourceType;
import entity.WeatherData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import use_case.port.GameRepository;

/** Retrieves the current game status for display. */
public class GameStatusInteractor implements GameStatusInputBoundary {
  private final GameRepository gameRepository;
  private final GameStatusOutputBoundary presenter;

  /**
   * Creates an interactor with the required dependencies.
   *
   * @param gameRepository the repository containing the current game
   * @param presenter the output boundary for displaying game status
   */
  public GameStatusInteractor(
      GameRepository gameRepository, GameStatusOutputBoundary presenter) {
    this.gameRepository = Objects.requireNonNull(gameRepository);
    this.presenter = Objects.requireNonNull(presenter);
  }

  @Override
  public void viewGameStatus() {
    Game game = gameRepository.get();

    if (game == null) {
      presenter.prepareFailView("No game is in progress.");
      return;
    }

    List<GameStatusOutputData.PlayerStatus> players = new ArrayList<>();

    for (Player player : game.getPlayers()) {
      Map<String, Integer> resources = new HashMap<>();

      for (ResourceType type : ResourceType.values()) {
        resources.put(type.name(), player.getResources().getResourceCount(type));
      }

      players.add(
          new GameStatusOutputData.PlayerStatus(
              player.getName(), player.getVictoryPoints(), resources));
    }

    WeatherData weather = game.getWeather();

    GameStatusOutputData outputData =
        new GameStatusOutputData(
            players,
            game.getCurrentPlayer().getName(),
            nameOrNull(weather.getCondition()),
            nameOrNull(weather.getBonusResource()),
            weather.getMultiplier());

    presenter.prepareSuccessView(outputData);
  }

  /** Returns an enum name, preserving null for unavailable values. */
  private static String nameOrNull(Enum<?> value) {
    if (value == null) {
      return null;
    }
    return value.name();
  }
}
