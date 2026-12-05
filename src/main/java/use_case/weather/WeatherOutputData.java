package use_case.weather;

/** Contains the selected city and the result of its weather lookup. */
public class WeatherOutputData {
  private final String cityName;
  private final double latitude;
  private final double longitude;
  private final Integer weatherCode;

  /**
   * Creates the lookup result using plain data rather than entity objects.
   *
   * @param cityName the selected city name
   * @param latitude the city latitude
   * @param longitude the city longitude
   * @param weatherCode the WMO code, or null if the request failed
   */
  public WeatherOutputData(
      String cityName, double latitude, double longitude, Integer weatherCode) {
    this.cityName = cityName;
    this.latitude = latitude;
    this.longitude = longitude;
    this.weatherCode = weatherCode;
  }

  /** Returns the selected city name. */
  public String getCityName() {
    return cityName;
  }

  /** Returns the selected city latitude. */
  public double getLatitude() {
    return latitude;
  }

  /** Returns the selected city longitude. */
  public double getLongitude() {
    return longitude;
  }

  /** Returns the WMO weather code, or null if the request failed. */
  public Integer getWeatherCode() {
    return weatherCode;
  }

  /** Returns whether the weather request succeeded, even if no bonus applies. */
  public boolean isWeatherAvailable() {
    return weatherCode != null;
  }
}
