package interface_adapter.gamestatus;

import interface_adapter.shared.ViewModel;
import java.util.List;
import java.util.Map;

/** Stores the current game status displayed by the GUI. */
public class GameStatusViewModel extends ViewModel {

  /** Property name used when the game status changes. */
  public static final String STATUS = "status";

  /** Property name used when an error occurs. */
  public static final String ERROR = "error";

  private List<PlayerStatus> players = List.of();
  private String currentPlayerName = "";
  private String weatherText = "";
  private String bonusText = "";
  private String errorMessage = "";

  /**
   * Returns the status of all players in game order.
   *
   * @return the unmodifiable list of player statuses
   */
  public List<PlayerStatus> getPlayers() {
    return players;
  }

  /**
   * Returns the name of the player whose turn it is.
   *
   * @return the current player's name
   */
  public String getCurrentPlayerName() {
    return currentPlayerName;
  }

  /**
   * Returns the formatted weather condition.
   *
   * @return the weather text displayed by the GUI
   */
  public String getWeatherText() {
    return weatherText;
  }

  /**
   * Returns the formatted weather bonus.
   *
   * @return the bonus text displayed by the GUI
   */
  public String getBonusText() {
    return bonusText;
  }

  /**
   * Returns the current error message.
   *
   * @return the error message, or an empty string if there is no error
   */
  public String getErrorMessage() {
    return errorMessage;
  }

  /**
   * Updates the game status, clears the previous error, and notifies listeners.
   *
   * @param players the status of all players in game order
   * @param currentPlayerName the name of the player whose turn it is
   * @param weatherText the formatted weather condition
   * @param bonusText the formatted weather-based resource bonus
   * @throws NullPointerException if the player list or any of its elements is null
   */
  public void setStatus(
      List<PlayerStatus> players, String currentPlayerName, String weatherText, String bonusText) {
    this.players = List.copyOf(players);
    this.currentPlayerName = currentPlayerName;
    this.weatherText = weatherText;
    this.bonusText = bonusText;
    this.errorMessage = "";

    firePropertyChanged(STATUS, this.players);
  }

  /**
   * Updates the error message and notifies listeners without changing the game status.
   *
   * @param message the error message to display
   */
  public void setError(String message) {
    this.errorMessage = message;

    firePropertyChanged(ERROR, message);
  }

  /**
   * Contains the displayable status of one player.
   *
   * @param playerName the player's name
   * @param victoryPoints the player's total victory points
   * @param resources the resource counts indexed by resource name
   */
  public record PlayerStatus(String playerName, int victoryPoints, Map<String, Integer> resources) {

    /**
     * Creates a player status with an unmodifiable copy of the resource map.
     *
     * @throws NullPointerException if the resource map or any of its keys or values is null
     */
    public PlayerStatus {
      resources = Map.copyOf(resources);
    }
  }
}
