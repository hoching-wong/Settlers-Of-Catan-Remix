package catan.interfaceadapter.viewmodel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** What the game screen shows about the current turn. */
public class GameViewModel extends ViewModel {
  public static final String PLAYERS = "players";
  public static final String TURN = "turn";
  public static final String MESSAGE = "message";
  public static final String ERROR = "error";
  public static final String WEATHER = "weather";

  /** The error shown when a button is used before the starting placements are finished. */
  public static final String SETUP_NOT_FINISHED =
      "Finish placing the starting settlements and roads first.";

  private String weatherText = "";
  private String bonusText = "";
  private List<String> playerNames = List.of();
  private String currentPlayerName = "";
  private String instruction = "";
  private String message = "";
  private String errorMessage = "";
  private boolean placingStartingPieces;

  public List<String> getPlayerNames() {
    return playerNames;
  }

  /** The player whose turn it is, for the "Current turn" label. */
  public String getCurrentPlayerName() {
    return currentPlayerName;
  }

  /** What the current player should do next, for example "Place a settlement". */
  public String getInstruction() {
    return instruction;
  }

  /** A note about what just happened, or an empty string. */
  public String getMessage() {
    return message;
  }

  /** The reason the last action was refused, or an empty string. */
  public String getErrorMessage() {
    return errorMessage;
  }

  /** The weather of the game, for example "Weather in Toronto: Sunny". Fixed for the whole game. */
  public String getWeatherText() {
    return weatherText;
  }

  /** The resource bonus the weather gives, for example "Bonus: Lumber x2". */
  public String getBonusText() {
    return bonusText;
  }

  /** Sets the weather and bonus lines shown during the game. */
  public void setWeather(String weatherText, String bonusText) {
    this.weatherText = weatherText;
    this.bonusText = bonusText;
    firePropertyChanged(WEATHER, weatherText);
  }

  /**
   * Returns true while the players are placing their starting settlements and roads. The buttons
   * under the board do nothing until they are finished.
   */
  public boolean isPlacingStartingPieces() {
    return placingStartingPieces;
  }

  /**
   * Says whether the players are still placing their starting settlements and roads.
   *
   * @param placing true until the last starting road is placed
   */
  public void setPlacingStartingPieces(boolean placing) {
    this.placingStartingPieces = placing;
  }

  /**
   * Refuses a button while the starting placements are not finished, and shows why.
   *
   * @return true if the button was refused
   */
  public boolean refuseDuringSetup() {
    if (!placingStartingPieces) {
      return false;
    }
    setError(SETUP_NOT_FINISHED);
    return true;
  }

  /** A new game has begun: the players start by placing their settlements and roads. */
  public void startGame(List<String> playerNames, String firstPlayerName, String instruction) {
    this.playerNames = Collections.unmodifiableList(new ArrayList<>(playerNames));
    this.placingStartingPieces = true;
    this.message = "";
    this.errorMessage = "";
    firePropertyChanged(PLAYERS, this.playerNames);
    setTurn(firstPlayerName, instruction);
  }

  /** Whose turn it is and what they should do. Clears the old error. */
  public void setTurn(String currentPlayerName, String instruction) {
    this.currentPlayerName = currentPlayerName;
    this.instruction = instruction;
    this.errorMessage = "";
    firePropertyChanged(TURN, currentPlayerName);
  }

  /** Sets the latest event message; null clears it. */
  public void setMessage(String message) {
    this.message = orEmpty(message);
    firePropertyChanged(MESSAGE, this.message);
  }

  /** Sets the error to show; null clears it. */
  public void setError(String message) {
    this.errorMessage = orEmpty(message);
    firePropertyChanged(ERROR, errorMessage);
  }

  /** Back to an empty screen for the next game. */
  public void reset() {
    playerNames = List.of();
    currentPlayerName = "";
    instruction = "";
    message = "";
    errorMessage = "";
    weatherText = "";
    bonusText = "";
    placingStartingPieces = false;
    firePropertyChanged(PLAYERS, playerNames);
    firePropertyChanged(TURN, currentPlayerName);
    firePropertyChanged(MESSAGE, message);
    firePropertyChanged(ERROR, errorMessage);
    firePropertyChanged(WEATHER, weatherText);
  }
}
