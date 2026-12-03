package catan.interfaceadapter.viewmodel;

/**
 * What the Build menu shows: the error from the last structure the player tried to build, if any.
 * It also tells the menu when a structure was chosen, so the menu can close and the player can
 * click the board.
 */
public class BuildMenuViewModel extends ViewModel {

  /** Property name used when a structure cannot be built. */
  public static final String ERROR = "error";

  /** Property name used when a structure was chosen and its spots are highlighted. */
  public static final String CHOSEN = "chosen";

  /** Property name used when the error is cleared. */
  public static final String RESET = "reset";

  private String errorMessage = "";

  /**
   * Returns the error to show.
   *
   * @return the error, or an empty string if there is none
   */
  public String getErrorMessage() {
    return errorMessage;
  }

  /**
   * Shows why the structure cannot be built, and notifies listeners.
   *
   * @param message the error, such as "Roll the dice before building."
   */
  public void setError(String message) {
    errorMessage = orEmpty(message);
    firePropertyChanged(ERROR, errorMessage);
  }

  /**
   * Clears the error and tells listeners a structure was chosen.
   *
   * @param structure the structure, such as "ROAD"
   */
  public void setChosen(String structure) {
    errorMessage = "";
    firePropertyChanged(CHOSEN, structure);
  }

  /** Clears the error and notifies listeners. */
  public void reset() {
    errorMessage = "";
    firePropertyChanged(RESET, null);
  }
}
