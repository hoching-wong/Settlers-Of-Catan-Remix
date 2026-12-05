package use_case.weather;

/** Defines the input boundary for the weather use case. */
public interface WeatherInputBoundary {

  /**
   * Retrieves weather information for the selected city. If the request fails, returns a result
   * without a weather code so the game can continue without a resource bonus.
   *
   * @param inputData the weather use case input data
   * @return the result of the weather lookup
   * @throws IllegalArgumentException if the selected city is invalid
   */
  WeatherOutputData execute(WeatherInputData inputData);
}
