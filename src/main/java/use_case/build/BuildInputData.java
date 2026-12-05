package use_case.build;

/**
 * The structure the player wants to build and where.
 *
 * @param structure what to build
 * @param locationId the vertex id (settlement, city) or edge id (road)
 */
public record BuildInputData(String structure, int locationId) {}
