package catan.interfaceadapter.viewmodel;

import java.util.List;

/** What the game screen shows about the current turn. */
public class GameViewModel extends ViewModel {
  public static final String TURN = "turn";
  public static final String MESSAGE = "message";
  public static final String ERROR = "error";
  public static final String PREVIOUS_ACTION = "previousAction";

  private String currentPlayerName = "";
  private String instruction = "";
  private String message = "";
  private String errorMessage = "";
  private List<ActionPart> previousAction = List.of();

  /** The player whose turn it is, for the "Current turn" label. */
  public String getCurrentPlayerName() {
    return currentPlayerName;
  }

  /** What the current player can do next, for example "Build, Trade, End Turn". */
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

  /**
   * What the last player did, in pieces, for example "Ann rolled an 8." and then "Ann got" and an
   * amount of a resource.
   *
   * @return the pieces, or an empty list before anything has happened
   */
  public List<ActionPart> getPreviousAction() {
    return previousAction;
  }

  /**
   * Sets what the last player did.
   *
   * @param parts the pieces, in order
   */
  public void setPreviousAction(List<ActionPart> parts) {
    this.previousAction = List.copyOf(parts);
    firePropertyChanged(PREVIOUS_ACTION, this.previousAction);
  }

  /**
   * A new game has begun: clears the old message, error and previous action, and shows the first
   * turn.
   *
   * @param firstPlayerName the player who goes first
   * @param instruction what they should do, for example "Place a settlement"
   */
  public void startGame(String firstPlayerName, String instruction) {
    this.message = "";
    this.errorMessage = "";
    this.previousAction = List.of();
    firePropertyChanged(PREVIOUS_ACTION, this.previousAction);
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
    currentPlayerName = "";
    instruction = "";
    message = "";
    errorMessage = "";
    previousAction = List.of();
    firePropertyChanged(TURN, currentPlayerName);
    firePropertyChanged(MESSAGE, message);
    firePropertyChanged(ERROR, errorMessage);
    firePropertyChanged(PREVIOUS_ACTION, previousAction);
  }
}
