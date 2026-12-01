package catan.interfaceadapter.controller;

import catan.usecase.startgame.StartGameInputBoundary;
import catan.usecase.startgame.StartGameInputData;
import java.util.List;
import java.util.Objects;

/** Passes the start menu form to the start game use case. */
public class StartGameController {
  private final StartGameInputBoundary startGame;

  /** Creates the controller for the given use case. */
  public StartGameController(StartGameInputBoundary startGame) {
    this.startGame = Objects.requireNonNull(startGame, "startGame");
  }

  /** Called when the Start Game button is pressed. */
  public void startGame(List<String> playerNames, String cityName) {
    startGame.startGame(new StartGameInputData(playerNames, cityName));
  }
}
