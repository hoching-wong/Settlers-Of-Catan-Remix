package catan.framework.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.CityLocation;
import catan.usecase.weather.WeatherUnavailableException;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Tests JSON parsing and HTTP communication in the weather data access object. */
class OpenMeteoWeatherDataAccessObjectTest {

  private static final int SUCCESS_STATUS = 200;
  private static final int SERVER_ERROR_STATUS = 500;
  private static final String SUNNY_JSON = "{\"current\":{\"weather_code\":0}}";

  private final CityLocation city = new CityLocation("Toronto", 43.6532, -79.3832);
  private final AtomicReference<String> requestedQuery = new AtomicReference<>();
  private HttpServer server;

  /** Stops the local HTTP server after each test. */
  @AfterEach
  void tearDown() {
    if (server != null) {
      server.stop(0);
    }
  }

  @Test
  void testNullHttpClient() {
    assertThrows(
        NullPointerException.class,
        () -> new OpenMeteoWeatherDataAccessObject(null, "http://127.0.0.1"));
  }

  @Test
  void testNullApiUrl() {
    assertThrows(
        NullPointerException.class,
        () -> new OpenMeteoWeatherDataAccessObject(HttpClient.newHttpClient(), null));
  }

  @Test
  void testSunnyWeatherCode() {
    OptionalInt result = OpenMeteoWeatherDataAccessObject.parseWeatherCode(SUNNY_JSON);

    assertTrue(result.isPresent());
    assertEquals(0, result.getAsInt());
  }

  @Test
  void testStormyWeatherCode() {
    String json = "{\"current\":{\"weather_code\":95}}";

    OptionalInt result = OpenMeteoWeatherDataAccessObject.parseWeatherCode(json);

    assertTrue(result.isPresent());
    assertEquals(95, result.getAsInt());
  }

  @Test
  void testMissingWeatherCode() {
    assertInvalidResponse("{\"current\":{}}");
  }

  @Test
  void testMissingCurrentObject() {
    assertInvalidResponse("{}");
  }

  @Test
  void testInvalidJson() {
    assertInvalidResponse("invalid json");
  }

  @Test
  void testInvalidWeatherCodeType() {
    assertInvalidResponse("{\"current\":{\"weather_code\":\"unknown\"}}");
  }

  @Test
  void testDecimalWeatherCode() {
    assertInvalidResponse("{\"current\":{\"weather_code\":2.5}}");
  }

  @Test
  void testNumericStringWeatherCode() {
    assertInvalidResponse("{\"current\":{\"weather_code\":\"95\"}}");
  }

  @Test
  void testNullWeatherCode() {
    assertInvalidResponse("{\"current\":{\"weather_code\":null}}");
  }

  @Test
  void testNullResponseBody() {
    assertInvalidResponse(null);
  }

  @Test
  void testSuccessfulWeatherRequest() throws IOException, WeatherUnavailableException {
    startFakeServer(SUCCESS_STATUS, SUNNY_JSON);

    OpenMeteoWeatherDataAccessObject dataAccess = createDataAccessObject();

    int result = dataAccess.fetchWeatherCode(city);

    assertEquals(0, result);
    assertTrue(requestedQuery.get().contains("latitude=43.6532"));
    assertTrue(requestedQuery.get().contains("longitude=-79.3832"));
    assertTrue(requestedQuery.get().contains("current=weather_code"));
  }

  @Test
  void testServerError() throws IOException {
    startFakeServer(SERVER_ERROR_STATUS, "{}");

    OpenMeteoWeatherDataAccessObject dataAccess = createDataAccessObject();

    WeatherUnavailableException exception =
        assertThrows(WeatherUnavailableException.class, () -> dataAccess.fetchWeatherCode(city));

    assertEquals("Weather API returned HTTP 500", exception.getMessage());
  }

  @Test
  void testInvalidApiResponse() throws IOException {
    assertFailedRequest("invalid json");
  }

  @Test
  void testMissingApiWeatherCode() throws IOException {
    assertFailedRequest("{\"current\":{}}");
  }

  @Test
  void testInvalidApiWeatherCode() throws IOException {
    assertFailedRequest("{\"current\":{\"weather_code\":2.5}}");
  }

  @Test
  void testConnectionFailure() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/forecast", exchange -> exchange.close());
    server.start();

    OpenMeteoWeatherDataAccessObject dataAccess = createDataAccessObject();

    WeatherUnavailableException exception =
        assertThrows(WeatherUnavailableException.class, () -> dataAccess.fetchWeatherCode(city));

    assertEquals("Failed to retrieve weather data", exception.getMessage());
    assertInstanceOf(IOException.class, exception.getCause());
  }

  @Test
  void testInvalidApiUrl() {
    OpenMeteoWeatherDataAccessObject dataAccess =
        new OpenMeteoWeatherDataAccessObject(HttpClient.newHttpClient(), "invalid url");

    WeatherUnavailableException exception =
        assertThrows(WeatherUnavailableException.class, () -> dataAccess.fetchWeatherCode(city));

    assertEquals("Failed to retrieve weather data", exception.getMessage());
    assertInstanceOf(IllegalArgumentException.class, exception.getCause());
  }

  @Test
  void testInterruptedRequest() throws IOException {
    startFakeServer(SUCCESS_STATUS, SUNNY_JSON);

    final OpenMeteoWeatherDataAccessObject dataAccess = createDataAccessObject();

    try {
      Thread.currentThread().interrupt();

      WeatherUnavailableException exception =
          assertThrows(WeatherUnavailableException.class, () -> dataAccess.fetchWeatherCode(city));

      assertEquals("Weather request interrupted", exception.getMessage());
      assertInstanceOf(InterruptedException.class, exception.getCause());
      assertTrue(Thread.currentThread().isInterrupted());
    } finally {
      Thread.interrupted();
    }
  }

  private static void assertInvalidResponse(String responseBody) {
    OptionalInt result = OpenMeteoWeatherDataAccessObject.parseWeatherCode(responseBody);

    assertTrue(result.isEmpty());
  }

  private void assertFailedRequest(String responseBody) throws IOException {
    startFakeServer(SUCCESS_STATUS, responseBody);

    OpenMeteoWeatherDataAccessObject dataAccess = createDataAccessObject();

    WeatherUnavailableException exception =
        assertThrows(WeatherUnavailableException.class, () -> dataAccess.fetchWeatherCode(city));

    assertEquals("Invalid weather API response", exception.getMessage());
  }

  /**
   * Starts a local server with a predefined response.
   *
   * @param statusCode the HTTP response status
   * @param responseBody the response content
   * @throws IOException if the server cannot start
   */
  private void startFakeServer(int statusCode, String responseBody) throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

    server.createContext(
        "/forecast",
        exchange -> {
          requestedQuery.set(exchange.getRequestURI().getRawQuery());

          byte[] response = responseBody.getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(statusCode, response.length);

          try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
          }
        });

    server.start();
  }

  /**
   * Creates a weather data access object pointing to the local test server.
   *
   * @return the weather data access object
   */
  private OpenMeteoWeatherDataAccessObject createDataAccessObject() {
    String apiUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/forecast";

    return new OpenMeteoWeatherDataAccessObject(HttpClient.newHttpClient(), apiUrl);
  }
}
