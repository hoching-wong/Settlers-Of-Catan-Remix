package catan.usecase.build;

import catan.entity.StructureType;

/**
 * The structure the player wants to build and where.
 *
 * @param structure  what to build
 * @param locationId the vertex id (settlement, city) or edge id (road)
 */
public record BuildInputData(StructureType structure, int locationId) {}
