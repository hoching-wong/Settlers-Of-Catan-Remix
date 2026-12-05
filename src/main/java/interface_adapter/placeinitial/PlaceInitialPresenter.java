package interface_adapter.placeinitial;

import interface_adapter.boardstate.BoardState;
import interface_adapter.boardstate.BoardStateMapper;
import interface_adapter.boardstate.BoardViewModel;
import interface_adapter.shared.ActionPart;
import interface_adapter.shared.GameViewModel;
import interface_adapter.shared.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import use_case.placeinitial.PlaceInitialOutputBoundary;
import use_case.placeinitial.PlaceInitialOutputData;

/**
 * Shows whose placement turn it is on the game screen, and redraws the board with the new
 * settlement or road. It also tells the board whether the next click places a settlement (a corner)
 * or a road (an edge).
 */
public class PlaceInitialPresenter implements PlaceInitialOutputBoundary {
  private final GameViewModel game;
  private final BoardViewModel board;
  private final Runnable refreshGameStatus;

  /** For a screen without a board view. */
  public PlaceInitialPresenter(GameViewModel game) {
    this(game, new BoardViewModel());
  }

  /** Creates a presenter that also tells the board what the next click places. */
  public PlaceInitialPresenter(GameViewModel game, BoardViewModel board) {
    this(game, board, () -> {});
  }

  /** Creates a presenter that also refreshes the game status panel after each placement. */
  public PlaceInitialPresenter(
      GameViewModel game, BoardViewModel board, Runnable refreshGameStatus) {
    this.game = Objects.requireNonNull(game, "game");
    this.board = Objects.requireNonNull(board, "board");
    this.refreshGameStatus = Objects.requireNonNull(refreshGameStatus, "refreshGameStatus");
  }

  @Override
  public void presentPlacement(PlaceInitialOutputData out) {
    String instruction;
    if (out.setupComplete()) {
      instruction = Text.ROLL_DICE;
    } else if ("ROAD".equals(out.nextStep())) {
      instruction = Text.PLACE_ROAD;
    } else {
      instruction = Text.PLACE_SETTLEMENT;
    }
    game.setPlacingStartingPieces(!out.setupComplete());
    game.setTurn(out.nextPlayerName(), instruction);
    game.setMessage(message(out));
    game.setPreviousAction(previousAction(out));

    BoardState state = board.getState();
    BoardStateMapper.applySnapshot(state, out.board());
    state.expectSetupPiece(setupTarget(out), Set.copyOf(out.validLocations()));
    board.firePropertyChanged();
    refreshGameStatus.run();
  }

  /** What the next click on the board places, or null once regular play has begun. */
  private static String setupTarget(PlaceInitialOutputData out) {
    if (out.setupComplete()) {
      return null;
    }
    return "ROAD".equals(out.nextStep()) ? BoardState.EDGE : BoardState.VERTEX;
  }

  @Override
  public void presentError(String message) {
    game.setError(message);
  }

  /**
   * Describes the most recent initial placement. The second settlement also shows the resources
   * gained on a separate line.
   */
  private static List<ActionPart> previousAction(PlaceInitialOutputData out) {
    String placed = "ROAD".equals(out.placed()) ? "road" : "settlement";
    List<ActionPart> parts = new ArrayList<>();
    parts.add(ActionPart.words(out.playerName() + " placed a " + placed + "."));
    if (out.resourcesGained().isEmpty()) {
      return parts;
    }
    parts.add(ActionPart.lineBreak());
    parts.add(ActionPart.words(out.playerName() + " got "));
    String gap = "";
    for (Map.Entry<String, Integer> gained : out.resourcesGained().entrySet()) {
      if (!gap.isEmpty()) {
        parts.add(ActionPart.words(gap));
      }
      parts.add(Text.amount(gained.getValue(), gained.getKey()));
      gap = " ";
    }
    parts.add(ActionPart.words("."));
    return parts;
  }

  /**
   * The note under the buttons: "Setup complete." once the last road is placed, otherwise nothing.
   * The starting resources are not announced; the player panel already shows them.
   */
  private static String message(PlaceInitialOutputData out) {
    return out.setupComplete() ? "Setup complete." : "";
  }
}
