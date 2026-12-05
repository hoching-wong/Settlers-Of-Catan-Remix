package use_case.weather;

import entity.CityLocation;
import java.util.Objects;

/** Handles city selection and weather retrieval for the game. */
public class WeatherInteractor implements WeatherInputBoundary {
  private final WeatherDataAccessInterface weatherDataAccessObject;

  /**
   * Creates a weather interactor.
   *
   * @param weatherDataAccessObject the object used to retrieve weather data
   * @throws NullPointerException if the data access object is null
   */
  public WeatherInteractor(WeatherDataAccessInterface weatherDataAccessObject) {
    this.weatherDataAccessObject =
        Objects.requireNonNull(weatherDataAccessObject, "weatherDataAccessObject");
  }

  /**
   * Retrieves the weather code for the selected city. A failed request returns a result without a
   * code, allowing the start-game use case to continue without a weather bonus.
   *
   * @param inputData the selected city information
   * @return the result of the weather lookup
   * @throws IllegalArgumentException if the selected city is invalid
   */
  @Override
  public WeatherOutputData execute(WeatherInputData inputData) {
    if (inputData == null || inputData.getCityName() == null || inputData.getCityName().isBlank()) {
      throw new IllegalArgumentException("Please select a city.");
    }

    CityLocation selectedCity = findCity(inputData.getCityName().trim());

    try {
      int weatherCode = weatherDataAccessObject.fetchWeatherCode(selectedCity);
      return new WeatherOutputData(
          selectedCity.getName(), selectedCity.getLatitude(), selectedCity.getLongitude(),
          weatherCode);
    } catch (WeatherUnavailableException exception) {
      return new WeatherOutputData(
          selectedCity.getName(), selectedCity.getLatitude(), selectedCity.getLongitude(), null);
    }
  }

  /**
   * Finds a predefined city without considering letter case.
   *
   * @param cityName the trimmed city name
   * @return the matching city location
   * @throws IllegalArgumentException if no matching city exists
   */
  private static CityLocation findCity(String cityName) {
    for (CityLocation city : CityLocation.defaults()) {
      if (city.getName().equalsIgnoreCase(cityName)) {
        return city;
      }
    }
    throw new IllegalArgumentException("Unknown city: " + cityName + ".");
  }
}
