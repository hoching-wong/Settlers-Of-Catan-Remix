package use_case.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.CityLocation;
import entity.ResourceType;
import entity.WeatherData;
import entity.WeatherType;
import org.junit.jupiter.api.Test;

/** Tests weather retrieval, city validation, and fallback behavior. */
class WeatherInteractorTest {

  @Test
  void rejectsNullDataAccessObject() {
    assertThrows(NullPointerException.class, () -> new WeatherInteractor(null));
  }

  @Test
  void validCityRetrievesWeather() {
    final FakeWeatherDataAccessObject dataAccess = new FakeWeatherDataAccessObject(95);
    WeatherInteractor interactor = new WeatherInteractor(dataAccess);

    final WeatherOutputData outputData = interactor.execute(new WeatherInputData("Paris"));
    assertEquals(95, outputData.getWeatherCode());

    assertNotNull(outputData);
    assertEquals(1, dataAccess.callCount);
    assertEquals(dataAccess.lastRequestedCity.getName(), outputData.getCityName());
    assertEquals(dataAccess.lastRequestedCity.getLatitude(), outputData.getLatitude());
    assertEquals(dataAccess.lastRequestedCity.getLongitude(), outputData.getLongitude());
    assertEquals("Paris", outputData.getCityName());
    assertEquals(WeatherType.STORMY, weatherFrom(outputData).getCondition());
    assertEquals(ResourceType.ORE, weatherFrom(outputData).getBonusResource());
    assertEquals(2, weatherFrom(outputData).getMultiplier());
    assertTrue(weatherFrom(outputData).hasBonus());
    assertTrue(outputData.isWeatherAvailable());
  }

  @Test
  void nullInputShowsError() {
    assertRejected(null, "Please select a city.");
  }

  @Test
  void blankCityShowsError() {
    assertRejected(new WeatherInputData(""), "Please select a city.");
  }

  @Test
  void nullCityNameShowsError() {
    assertRejected(new WeatherInputData(null), "Please select a city.");
  }

  @Test
  void whitespaceCityShowsError() {
    assertRejected(new WeatherInputData("   "), "Please select a city.");
  }

  @Test
  void unknownCityShowsError() {
    assertRejected(new WeatherInputData("Berlin"), "Unknown city: Berlin.");
  }

  @Test
  void apiFailureContinuesWithoutBonus() {
    final FakeWeatherDataAccessObject dataAccess = new FakeWeatherDataAccessObject(null);
    WeatherInteractor interactor = new WeatherInteractor(dataAccess);

    final WeatherOutputData outputData = interactor.execute(new WeatherInputData("Toronto"));
    assertNull(outputData.getWeatherCode());

    assertNotNull(outputData);
    assertEquals(1, dataAccess.callCount);
    assertEquals(dataAccess.lastRequestedCity.getName(), outputData.getCityName());
    assertEquals(dataAccess.lastRequestedCity.getLatitude(), outputData.getLatitude());
    assertEquals(dataAccess.lastRequestedCity.getLongitude(), outputData.getLongitude());
    assertEquals("Toronto", outputData.getCityName());
    assertFalse(outputData.isWeatherAvailable());
    assertNull(weatherFrom(outputData).getCondition());
    assertNull(weatherFrom(outputData).getBonusResource());
    assertFalse(weatherFrom(outputData).hasBonus());
    assertEquals(1, weatherFrom(outputData).getMultiplier());
  }

  @Test
  void recognizedWeatherProvidesBonus() {
    WeatherInteractor interactor = new WeatherInteractor(new FakeWeatherDataAccessObject(0));

    final WeatherOutputData outputData = interactor.execute(new WeatherInputData("Sydney"));
    assertEquals(0, outputData.getWeatherCode());

    assertTrue(outputData.isWeatherAvailable());
    assertEquals(WeatherType.SUNNY, weatherFrom(outputData).getCondition());
    assertEquals(ResourceType.LUMBER, weatherFrom(outputData).getBonusResource());
    assertTrue(weatherFrom(outputData).hasBonus());
    assertEquals(2, weatherFrom(outputData).getMultiplier());
  }

  @Test
  void fogWeatherHasNoBonus() {
    WeatherInteractor interactor = new WeatherInteractor(new FakeWeatherDataAccessObject(45));

    final WeatherOutputData outputData = interactor.execute(new WeatherInputData("London"));
    assertEquals(45, outputData.getWeatherCode());

    assertTrue(outputData.isWeatherAvailable());
    assertEquals(WeatherType.FOG, weatherFrom(outputData).getCondition());
    assertNull(weatherFrom(outputData).getBonusResource());
    assertFalse(weatherFrom(outputData).hasBonus());
    assertEquals(1, weatherFrom(outputData).getMultiplier());
  }

  @Test
  void unknownWeatherCodeHasNoBonus() {
    WeatherInteractor interactor = new WeatherInteractor(new FakeWeatherDataAccessObject(1000));

    final WeatherOutputData outputData = interactor.execute(new WeatherInputData("Toronto"));
    assertEquals(1000, outputData.getWeatherCode());

    assertTrue(outputData.isWeatherAvailable());
    assertNull(weatherFrom(outputData).getCondition());
    assertNull(weatherFrom(outputData).getBonusResource());
    assertFalse(weatherFrom(outputData).hasBonus());
    assertEquals(1, weatherFrom(outputData).getMultiplier());
  }

  @Test
  void cityMatchingIgnoresCaseAndSpaces() {
    final FakeWeatherDataAccessObject dataAccess = new FakeWeatherDataAccessObject(0);
    WeatherInteractor interactor = new WeatherInteractor(dataAccess);

    WeatherOutputData outputData = interactor.execute(new WeatherInputData("  toronto "));

    assertEquals("Toronto", outputData.getCityName());
    assertEquals(dataAccess.lastRequestedCity.getName(), outputData.getCityName());
    assertEquals(dataAccess.lastRequestedCity.getLatitude(), outputData.getLatitude());
    assertEquals(dataAccess.lastRequestedCity.getLongitude(), outputData.getLongitude());
    assertEquals(1, dataAccess.callCount);
  }

  private static WeatherData weatherFrom(WeatherOutputData outputData) {
    return outputData.isWeatherAvailable()
        ? WeatherData.fromWmoCode(outputData.getWeatherCode())
        : WeatherData.none();
  }

  private static void assertRejected(WeatherInputData inputData, String expectedMessage) {
    final FakeWeatherDataAccessObject dataAccess = new FakeWeatherDataAccessObject(0);
    WeatherInteractor interactor = new WeatherInteractor(dataAccess);

    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> interactor.execute(inputData));

    assertEquals(expectedMessage, exception.getMessage());
    assertEquals(0, dataAccess.callCount);
    assertNull(dataAccess.lastRequestedCity);
  }

  /** Provides predefined weather codes without accessing the network. */
  private static final class FakeWeatherDataAccessObject implements WeatherDataAccessInterface {
    private final Integer weatherCode;
    private CityLocation lastRequestedCity;
    private int callCount;

    FakeWeatherDataAccessObject(Integer weatherCode) {
      this.weatherCode = weatherCode;
    }

    @Override
    public int fetchWeatherCode(CityLocation city) throws WeatherUnavailableException {
      lastRequestedCity = city;
      callCount++;

      if (weatherCode == null) {
        throw new WeatherUnavailableException("Weather service unavailable");
      }
      return weatherCode;
    }
  }
}
