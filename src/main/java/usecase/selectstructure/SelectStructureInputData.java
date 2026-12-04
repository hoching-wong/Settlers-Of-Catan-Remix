package usecase.selectstructure;

import entity.StructureType;

/**
 * The structure the player picked from the build menu.
 *
 * @param structure the structure the player wants to build next
 */
public record SelectStructureInputData(StructureType structure) {}
