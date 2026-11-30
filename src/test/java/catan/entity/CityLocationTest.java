package catan.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests city coordinates, validation, and predefined weather locations. */
class CityLocationTest {

  @Test
  void testValidCityLocation() {
    CityLocation city = new CityLocation("Toronto", 43.6532, -79.3832);

    assertEquals("Toronto", city.getName());
    assertEquals(43.6532, city.getLatitude());
    assertEquals(-79.3832, city.getLongitude());
  }

  @Test
  void testNullCityName() {
    assertThrows(IllegalArgumentException.class, () -> new CityLocation(null, 0.0, 0.0));
  }

  @Test
  void testBlankCityName() {
    assertThrows(IllegalArgumentException.class, () -> new CityLocation("", 0.0, 0.0));
    assertThrows(IllegalArgumentException.class, () -> new CityLocation("   ", 0.0, 0.0));
  }

  @Test
  void testInvalidLatitude() {
    assertThrows(IllegalArgumentException.class, () -> new CityLocation("City", 91.0, 0.0));
    assertThrows(IllegalArgumentException.class, () -> new CityLocation("City", -91.0, 0.0));
  }

  @Test
  void testInvalidLongitude() {
    assertThrows(IllegalArgumentException.class, () -> new CityLocation("City", 0.0, 181.0));
    assertThrows(IllegalArgumentException.class, () -> new CityLocation("City", 0.0, -181.0));
  }

  @Test
  void testNonFiniteCoordinates() {
    for (double coordinate :
        List.of(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
      assertThrows(IllegalArgumentException.class, () -> new CityLocation("City", coordinate, 0.0));
      assertThrows(IllegalArgumentException.class, () -> new CityLocation("City", 0.0, coordinate));
    }
  }

  @Test
  void testBoundaryCoordinates() {
    CityLocation north = new CityLocation("North", 90.0, -180.0);
    assertEquals(90.0, north.getLatitude());
    assertEquals(-180.0, north.getLongitude());

    CityLocation south = new CityLocation("South", -90.0, 180.0);
    assertEquals(-90.0, south.getLatitude());
    assertEquals(180.0, south.getLongitude());
  }

  @Test
  void testDefaultCities() {
    List<String> names = CityLocation.defaults().stream().map(CityLocation::getName).toList();

    assertEquals(List.of("Toronto", "London", "Tokyo", "New York", "Paris", "Sydney"), names);
  }

  @Test
  void testDefaultCitiesCannotBeModified() {
    List<CityLocation> cities = CityLocation.defaults();

    assertThrows(UnsupportedOperationException.class, cities::clear);
  }
}
