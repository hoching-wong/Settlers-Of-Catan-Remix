package interface_adapter.build;

import interface_adapter.shared.ViewModel;
import java.util.Locale;

/**
 * What the Build menu shows. While a structure is being placed, the menu says where to place it,
 * and every other game action is refused until it is placed or the building is cancelled. The menu
 * also shows why a structure cannot be built.
 */
public class BuildMenuViewModel extends ViewModel {

  /** Property name used whenever anything the menu shows changes. */
  public static final String STATE = "state";

  private String building = "";
  private String message = "";
  private boolean error;

  /**
   * Returns the structure being placed.
   *
   * @return the structure, such as "ROAD", or an empty string when nothing is being placed
   */
  public String getBuilding() {
    return building;
  }

  /** Returns true while a structure is being placed. */
  public boolean isBuilding() {
    return !building.isEmpty();
  }

  /**
   * Returns the message at the bottom of the menu.
   *
   * @return the message, or an empty string for none
   */
  public String getMessage() {
    return message;
  }

  /** Returns true if the message is an error. */
  public boolean isError() {
    return error;
  }

  /**
   * Starts placing a structure, and says where to place it.
   *
   * @param structure the structure, such as "ROAD"
   */
  public void setBuilding(String structure) {
    building = orEmpty(structure);
    message = placeMessage(building);
    error = false;
    firePropertyChanged(STATE, building);
  }

  /**
   * Shows why a structure cannot be built. Anything being placed stays as it is.
   *
   * @param errorMessage the reason, such as "Roll the dice before building."
   */
  public void setError(String errorMessage) {
    message = orEmpty(errorMessage);
    error = true;
    firePropertyChanged(STATE, building);
  }

  /**
   * Says that another action was refused because a structure is being placed. Does nothing when
   * nothing is being placed.
   */
  public void showActionRefused() {
    if (!isBuilding()) {
      return;
    }
    message = "Can not perform such action. " + placeMessage(building);
    error = true;
    firePropertyChanged(STATE, building);
  }

  /** Stops placing a structure, because it was placed or cancelled, and clears the message. */
  public void stopBuilding() {
    building = "";
    message = "";
    error = false;
    firePropertyChanged(STATE, building);
  }

  /** Clears the message, but keeps anything being placed. */
  public void clearMessage() {
    message = isBuilding() ? placeMessage(building) : "";
    error = false;
    firePropertyChanged(STATE, building);
  }

  private static String placeMessage(String structure) {
    return "Place the "
        + structure.toLowerCase(Locale.ROOT)
        + " on the valid highlighted locations.";
  }
}
