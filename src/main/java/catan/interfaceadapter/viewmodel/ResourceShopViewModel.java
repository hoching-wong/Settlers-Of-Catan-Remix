package catan.interfaceadapter.viewmodel;

/** Stores the resource shop state displayed by the GUI. */
public class ResourceShopViewModel extends ViewModel {

  /** Property name used when an exchange succeeds. */
  public static final String SUCCESS = "success";

  /** Property name used when an exchange fails. */
  public static final String ERROR = "error";

  private String successMessage = "";
  private String errorMessage = "";

  /**
   * Returns the current success message.
   *
   * @return the success message, or an empty string if there is none
   */
  public String getSuccessMessage() {
    return successMessage;
  }

  /**
   * Returns the current error message.
   *
   * @return the error message, or an empty string if there is none
   */
  public String getErrorMessage() {
    return errorMessage;
  }

  /**
   * Updates the success message, clears the previous error, and notifies listeners.
   *
   * @param message the success message to display
   */
  public void setSuccess(String message) {
    this.successMessage = message;
    this.errorMessage = "";

    firePropertyChanged(SUCCESS, successMessage);
  }

  /**
   * Updates the error message, clears the previous success message, and notifies listeners.
   *
   * @param message the error message to display
   */
  public void setError(String message) {
    this.errorMessage = message;
    this.successMessage = "";

    firePropertyChanged(ERROR, errorMessage);
  }

  /** Clears the previous exchange messages and notifies listeners. */
  public void reset() {
    successMessage = "";
    errorMessage = "";

    firePropertyChanged(SUCCESS, successMessage);
    firePropertyChanged(ERROR, errorMessage);
  }
}
