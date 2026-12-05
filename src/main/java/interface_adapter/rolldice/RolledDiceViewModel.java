package interface_adapter.rolldice;

import interface_adapter.shared.ViewModel;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What the Rolled Dice menu shows: the two dice of the last roll, their total, and the resources
 * each player received. It is cleared when the turn ends.
 */
public class RolledDiceViewModel extends ViewModel {

  /** Property name used whenever the roll changes or is cleared. */
  public static final String ROLL = "roll";

  private int dieOne;
  private int dieTwo;
  private int total;
  private Map<String, Map<String, Integer>> gains = Map.of();

  /**
   * Shows a roll.
   *
   * @param dieOne the first die
   * @param dieTwo the second die
   * @param total the two dice added together
   * @param gains what each player received, by player name and then resource name; players who
   *     received nothing may be left out
   */
  public void setRoll(int dieOne, int dieTwo, int total, Map<String, Map<String, Integer>> gains) {
    this.dieOne = dieOne;
    this.dieTwo = dieTwo;
    this.total = total;
    Map<String, Map<String, Integer>> copy = new LinkedHashMap<>();
    gains.forEach((name, resources) ->
        copy.put(name, Collections.unmodifiableMap(new LinkedHashMap<>(resources))));
    this.gains = Collections.unmodifiableMap(copy);
    firePropertyChanged(ROLL, total);
  }

  /** Clears the roll, so the dice, the total and what everyone received are blank. */
  public void clear() {
    dieOne = 0;
    dieTwo = 0;
    total = 0;
    gains = Map.of();
    firePropertyChanged(ROLL, 0);
  }

  /** Returns true if a roll is shown. */
  public boolean hasRoll() {
    return total > 0;
  }

  /** Returns the first die, or 0 when no roll is shown. */
  public int getDieOne() {
    return dieOne;
  }

  /** Returns the second die, or 0 when no roll is shown. */
  public int getDieTwo() {
    return dieTwo;
  }

  /** Returns the two dice added together, or 0 when no roll is shown. */
  public int getTotal() {
    return total;
  }

  /**
   * Returns what a player received from the roll.
   *
   * @param playerName the player
   * @return the count of each resource they received, by resource name; empty if none
   */
  public Map<String, Integer> getReceived(String playerName) {
    return gains.getOrDefault(playerName, Map.of());
  }
}
