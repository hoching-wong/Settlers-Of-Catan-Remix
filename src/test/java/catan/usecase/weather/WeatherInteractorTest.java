package catan.usecase.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.CityLocation;
import catan.entity.ResourceType;
import catan.entity.WeatherType;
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

    assertNotNull(outputData);
    assertEquals(1, dataAccess.callCount);
    assertSame(dataAccess.lastRequestedCity, outputData.getCity());
    assertEquals("Paris", outputData.getCity().getName());
    assertEquals(WeatherType.STORMY, outputData.getWeather().getCondition());
    assertEquals(ResourceType.ORE, outputData.getWeather().getBonusResource());
    assertEquals(2, outputData.getWeather().getMultiplier());
    assertTrue(outputData.getWeather().hasBonus());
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

    assertNotNull(outputData);
    assertEquals(1, dataAccess.callCount);
    assertSame(dataAccess.lastRequestedCity, outputData.getCity());
    assertEquals("Toronto", outputData.getCity().getName());
    assertFalse(outputData.isWeatherAvailable());
    assertNull(outputData.getWeather().getCondition());
    assertNull(outputData.getWeather().getBonusResource());
    assertFalse(outputData.getWeather().hasBonus());
    assertEquals(1, outputData.getWeather().getMultiplier());
  }

  @Test
  void recognizedWeatherProvidesBonus() {
    WeatherInteractor interactor = new WeatherInteractor(new FakeWeatherDataAccessObject(0));

    final WeatherOutputData outputData = interactor.execute(new WeatherInputData("Sydney"));

    assertTrue(outputData.isWeatherAvailable());
    assertEquals(WeatherType.SUNNY, outputData.getWeather().getCondition());
    assertEquals(ResourceType.LUMBER, outputData.getWeather().getBonusResource());
    assertTrue(outputData.getWeather().hasBonus());
    assertEquals(2, outputData.getWeather().getMultiplier());
  }

  @Test
  void fogWeatherHasNoBonus() {
    WeatherInteractor interactor = new WeatherInteractor(new FakeWeatherDataAccessObject(45));

    final WeatherOutputData outputData = interactor.execute(new WeatherInputData("London"));

    assertTrue(outputData.isWeatherAvailable());
    assertEquals(WeatherType.FOG, outputData.getWeather().getCondition());
    assertNull(outputData.getWeather().getBonusResource());
    assertFalse(outputData.getWeather().hasBonus());
    assertEquals(1, outputData.getWeather().getMultiplier());
  }

  @Test
  void unknownWeatherCodeHasNoBonus() {
    WeatherInteractor interactor = new WeatherInteractor(new FakeWeatherDataAccessObject(1000));

    final WeatherOutputData outputData = interactor.execute(new WeatherInputData("Toronto"));

    assertTrue(outputData.isWeatherAvailable());
    assertNull(outputData.getWeather().getCondition());
    assertNull(outputData.getWeather().getBonusResource());
    assertFalse(outputData.getWeather().hasBonus());
    assertEquals(1, outputData.getWeather().getMultiplier());
  }

  @Test
  void cityMatchingIgnoresCaseAndSpaces() {
    final FakeWeatherDataAccessObject dataAccess = new FakeWeatherDataAccessObject(0);
    WeatherInteractor interactor = new WeatherInteractor(dataAccess);

    WeatherOutputData outputData = interactor.execute(new WeatherInputData("  toronto "));

    assertEquals("Toronto", outputData.getCity().getName());
    assertSame(dataAccess.lastRequestedCity, outputData.getCity());
    assertEquals(1, dataAccess.callCount);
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
