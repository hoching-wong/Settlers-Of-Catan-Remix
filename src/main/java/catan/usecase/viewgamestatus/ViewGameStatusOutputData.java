package catan.usecase.viewgamestatus;

import catan.entity.ResourceType;
import catan.entity.WeatherType;
import java.util.List;
import java.util.Map;

/**
 * Contains a snapshot of the current game status for the presenter.
 *
 * @param players the status of each player in game order
 * @param currentPlayerName the name of the player whose turn it is
 * @param weatherCondition the classified weather condition, or null if unclassified
 * @param bonusResource the resource receiving a weather bonus, or null if none applies
 * @param multiplier the resource production multiplier
 */
public record ViewGameStatusOutputData(
    List<PlayerStatus> players,
    String currentPlayerName,
    WeatherType weatherCondition,
    ResourceType bonusResource,
    int multiplier) {

  /**
   * Creates a snapshot with an unmodifiable copy of the player list.
   *
   * @throws NullPointerException if the player list or any of its elements is null
   */
  public ViewGameStatusOutputData {
    players = List.copyOf(players);
  }

  /**
   * Contains a snapshot of one player's score and resources.
   *
   * @param playerName the player's name
   * @param victoryPoints the player's total victory points
   * @param resources the player's resource counts by resource type
   */
  public record PlayerStatus(
      String playerName, int victoryPoints, Map<ResourceType, Integer> resources) {

    /**
     * Creates a snapshot with an unmodifiable copy of the resource map.
     *
     * @throws NullPointerException if the resource map or any of its keys or values is null
     */
    public PlayerStatus {
      resources = Map.copyOf(resources);
    }
  }
}
