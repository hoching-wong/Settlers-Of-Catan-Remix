package catan.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests the weather conditions and resource bonuses in WeatherData. */
class WeatherDataTest {

  @Test
  void testSunnyWeather() {
    for (int code = 0; code <= 1; code++) {
      assertBonus(code, WeatherType.SUNNY, ResourceType.LUMBER);
    }
  }

  @Test
  void testCloudyWeather() {
    for (int code = 2; code <= 3; code++) {
      assertBonus(code, WeatherType.CLOUDY, ResourceType.BRICK);
    }
  }

  @Test
  void testRainyWeather() {
    for (int code = 51; code <= 67; code++) {
      assertBonus(code, WeatherType.RAINY, ResourceType.GRAIN);
    }
    for (int code = 80; code <= 82; code++) {
      assertBonus(code, WeatherType.RAINY, ResourceType.GRAIN);
    }
  }

  @Test
  void testSnowyWeather() {
    for (int code = 71; code <= 77; code++) {
      assertBonus(code, WeatherType.SNOWY, ResourceType.WOOL);
    }
    for (int code = 85; code <= 86; code++) {
      assertBonus(code, WeatherType.SNOWY, ResourceType.WOOL);
    }
  }

  @Test
  void testStormyWeather() {
    for (int code = 95; code <= 99; code++) {
      assertBonus(code, WeatherType.STORMY, ResourceType.ORE);
    }
  }

  @Test
  void testFogWeather() {
    assertNoBonus(WeatherData.fromWmoCode(45), WeatherType.FOG);
    assertNoBonus(WeatherData.fromWmoCode(48), WeatherType.FOG);
  }

  @Test
  void testUnknownWeatherCode() {
    int[] unknownCodes = {
      Integer.MIN_VALUE,
      -1,
      4,
      44,
      46,
      47,
      49,
      50,
      68,
      70,
      78,
      79,
      83,
      84,
      87,
      94,
      100,
      Integer.MAX_VALUE
    };

    for (int code : unknownCodes) {
      assertNoBonus(WeatherData.fromWmoCode(code), null);
    }
  }

  @Test
  void testNoWeatherData() {
    assertNoBonus(WeatherData.none(), null);
  }

  private static void assertBonus(
      int code, WeatherType expectedType, ResourceType expectedResource) {
    WeatherData weather = WeatherData.fromWmoCode(code);

    assertEquals(expectedType, weather.getCondition());
    assertEquals(expectedResource, weather.getBonusResource());
    assertEquals(2, weather.getMultiplier());
    assertTrue(weather.hasBonus());
  }

  private static void assertNoBonus(WeatherData weather, WeatherType expectedType) {
    assertEquals(expectedType, weather.getCondition());
    assertNull(weather.getBonusResource());
    assertEquals(1, weather.getMultiplier());
    assertFalse(weather.hasBonus());
  }
}
