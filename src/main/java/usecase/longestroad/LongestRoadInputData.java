package usecase.longestroad;

import entity.Game;

/**
 * Input data for recalculating the Longest Road.
 *
 * @param game the current game, or null if no game is in progress
 */
public record LongestRoadInputData(Game game) {}
