package catan.app;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.Board;
import catan.entity.Edge;
import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.Player;
import catan.entity.ResourceType;
import catan.entity.Settlement;
import catan.entity.Tile;
import catan.entity.Vertex;
import catan.framework.persistence.InMemoryGameRepository;
import catan.framework.ui.swing.BoardPanel;
import catan.framework.ui.swing.BuildMenuPanel;
import catan.framework.ui.swing.GameSetupPanel;
import catan.framework.ui.swing.RolledDicePanel;
import catan.framework.ui.swing.ScreenSwitcher;
import catan.framework.ui.swing.SwingTestSupport;
import catan.interfaceadapter.viewmodel.BoardPoint;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.TileView;
import catan.usecase.port.FakeWinRecordRepository;
import catan.usecase.port.WinRecord;
import catan.usecase.weather.WeatherDataAccessInterface;
import catan.usecase.weather.WeatherUnavailableException;
import java.awt.Component;
import java.awt.Container;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.junit.jupiter.api.Test;

/** The whole application, built the way Main builds it, driven through its Swing components. */
class AppBuilderTest {
  private final InMemoryGameRepository repository = new InMemoryGameRepository();
  private final WeatherDataAccessInterface sunny = city -> 0;
  private final FakeWinRecordRepository winRecords = new FakeWinRecordRepository();
  private final AppBuilder builder =
      new AppBuilder(new Random(5), sunny, repository, winRecords, Runnable::run);
  /** The game setup form, handed over by the Play button instead of opening in a window. */
  private GameSetupPanel setup;
  /** The Build menu, handed over by the Build button instead of opening in a window. */
  private BuildMenuPanel buildMenu;
  /** The Rolled Dice menu, handed over after a roll instead of opening in a window. */
  private RolledDicePanel rolledDice;
  /** How many times the shop was opened; it is counted instead of opening a window. */
  private int shopsOpened;
  private final ScreenSwitcher app = buildWithoutSetupWindow(builder);

  // ---- helpers ----

  /** Builds the screens with Play handing over its form, since a window would wait for a click. */
  private ScreenSwitcher buildWithoutSetupWindow(AppBuilder appBuilder) {
    appBuilder.setGameSetupOpener((window, panel) -> setup = panel);
    appBuilder.setBuildMenuOpener((window, panel) -> buildMenu = panel);
    appBuilder.setRolledDiceOpener((window, panel) -> rolledDice = panel);
    appBuilder.setResourceShopOpener((window, panel) -> shopsOpened++);
    appBuilder.setEndTurnConfirm((window, question) -> true);
    return appBuilder.buildScreens();
  }

  private String label(String name) {
    return find(app, name, JLabel.class).getText();
  }

  /** The words after "Previous action: " at the top of the game screen. */
  private String previousAction() {
    Container line = find(app, "previousAction", Container.class);
    StringBuilder text = new StringBuilder();
    for (int i = 1; i < line.getComponentCount(); i++) {
      text.append(((JLabel) line.getComponent(i)).getText());
    }
    return text.toString();
  }

  private static int totalResources(Game game) {
    return game.getPlayers().stream().mapToInt(p -> p.getResources().getTotalResources()).sum();
  }

  private int resourcesShownOnTheStatusCard(String playerName) {
    return sumResourceCounts(find(app, "player-card-" + playerName, Container.class));
  }

  private static int sumResourceCounts(Container root) {
    int sum = 0;
    for (Component c : root.getComponents()) {
      if (c instanceof JLabel l && "resource-count".equals(l.getName())) {
        sum += Integer.parseInt(l.getText());
      } else if (c instanceof Container inner) {
        sum += sumResourceCounts(inner);
      }
    }
    return sum;
  }

  private void click(String name) {
    find(app, name, JButton.class).doClick();
    flush();
  }

  /** Visible all the way up to the switcher (the window itself is never shown in tests). */
  private boolean isVisibleChain(Component c) {
    for (Component x = c; x != null && x != app; x = x.getParent()) {
      if (!x.isVisible()) {
        return false;
      }
    }
    return true;
  }

  /** Opens the Build menu and presses Build next to a building, such as "Road". */
  private void build(String building) {
    click("build");
    find(buildMenu, "build-" + building, JButton.class).doClick();
    flush();
  }

  private void startNewGame(String city, String... names) {
    click("play");
    find(setup, "playerCount", JComboBox.class).setSelectedItem(names.length);
    for (int i = 0; i < names.length; i++) {
      find(setup, "name" + (i + 1), JTextField.class).setText(names[i]);
    }
    find(setup, "city", JComboBox.class).setSelectedItem(city);
    find(setup, "start", JButton.class).doClick();
    flush();
  }

  private static <T extends Component> T findType(Container root, Class<T> type) {
    for (Component c : root.getComponents()) {
      if (type.isInstance(c)) {
        return type.cast(c);
      }
      if (c instanceof Container inner) {
        T found = findType(inner, type);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private static AbstractButton buttonWithText(Container root, String text) {
    for (Component c : root.getComponents()) {
      if (c instanceof AbstractButton b && text.equals(b.getText())) {
        return b;
      }
      if (c instanceof Container inner) {
        AbstractButton found = buttonWithText(inner, text);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private BoardState board() {
    return builder.getBoardViewModel().getState();
  }

  /** Clicks the board panel at a board position, the way a mouse click would. */
  private void clickBoardAt(BoardPoint p) {
    BoardPanel panel = findType(app, BoardPanel.class);
    panel.setSize(720, 640);
    // the same scale BoardPanel uses to fit the board
    double scale = Math.min(720 / (2 * (Math.sqrt(3) * 2.5 + 0.4)), 640 / (2 * (4.0 + 0.4)));
    int x = (int) Math.round(360 + p.x() * scale);
    int y = (int) Math.round(320 + p.y() * scale);
    SwingTestSupport.click(panel, x, y);
    flush();
  }

  private void clickVertex(int id) {
    clickBoardAt(board().getVertices().get(id).position());
  }

  private void clickEdge(int id) {
    clickBoardAt(board().getEdges().get(id).midpoint());
  }

  private static Vertex firstValidSpot(Game game) {
    Player p = game.getCurrentPlayer();
    return game.getBoard().getVertices().stream()
        .filter(v -> game.getBoard().isValidSettlementLocation(v, p, true))
        .findFirst()
        .orElseThrow();
  }

  private static Edge freeEdgeNextToLastSettlement(Game game) {
    return game.getLastPlacedSettlement().getAdjacentEdges().stream()
        .filter(e -> !e.isOccupied())
        .findFirst()
        .orElseThrow();
  }

  private void finishSetup(Game game) {
    while (game.getPhase() == GamePhase.SETUP) {
      Player p = game.getCurrentPlayer();
      Vertex spot =
          game.getBoard().getVertices().stream()
              .filter(v -> game.getBoard().isValidSettlementLocation(v, p, true))
              .findFirst()
              .orElseThrow();
      builder.getPlaceInitialController().place(spot.getId());
      builder
          .getPlaceInitialController()
          .place(
              game.getLastPlacedSettlement().getAdjacentEdges().stream()
                  .filter(e -> !e.isOccupied())
                  .findFirst()
                  .orElseThrow()
                  .getId());
    }
    flush();
  }

  @Test
  void theStartingPlacementsHighlightWhereEachPieceCanGo() {
    startNewGame("Toronto", "Ann", "Bob");
    final Game game = repository.get();
    assertEquals(board().getVertices().size(), board().getHighlightedVertexIds().size());

    final Vertex spot = firstValidSpot(game);
    clickVertex(spot.getId());
    assertEquals(Set.of(), board().getHighlightedVertexIds());
    assertEquals(
        spot.getAdjacentEdges().stream().map(Edge::getId).collect(Collectors.toSet()),
        board().getHighlightedEdgeIds());

    clickEdge(board().getHighlightedEdgeIds().iterator().next());
    assertEquals(Set.of(), board().getHighlightedEdgeIds());
    assertFalse(board().getHighlightedVertexIds().contains(spot.getId()));
    assertFalse(board().getHighlightedVertexIds().isEmpty());

    finishSetup(game);
    assertEquals(Set.of(), board().getHighlightedVertexIds());
    assertEquals(Set.of(), board().getHighlightedEdgeIds());
  }

  // ---- the application ----

  @Test
  void opensOnTheStartMenu() {
    assertTrue(isVisibleChain(find(app, "play", JButton.class)));
    assertTrue(isVisibleChain(find(app, "rules", JButton.class)));
    assertTrue(isVisibleChain(find(app, "leaderboard", JButton.class)));
    assertNull(find(app, "start", JButton.class), "the setup form only opens from Play");
    assertFalse(isVisibleChain(find(app, "endTurn", JButton.class)));
    assertFalse(isVisibleChain(find(app, "backToMenu", JButton.class)));
  }

  @Test
  void validStartShowsTheGameScreenWithTheTurn() {
    startNewGame("Toronto", "Ann", "Bob");

    assertFalse(isVisibleChain(find(app, "play", JButton.class)));
    assertTrue(isVisibleChain(find(app, "endTurn", JButton.class)));
    assertEquals("Current turn: Ann", label("turn"));
    assertEquals("Place your settlement", label("instruction"));
    assertNull(find(app, "players", JLabel.class), "the game overview lists the players");
    assertNotNull(repository.get());
  }

  @Test
  void missingCityKeepsTheStartMenuAndShowsTheMessage() {
    startNewGame(null, "Ann", "Bob");
    assertTrue(isVisibleChain(find(app, "play", JButton.class)));
    assertEquals(
        "Please select a city.", find(setup, "startMenuError", JLabel.class).getText().strip());
    assertNull(repository.get());
  }

  @Test
  void theWeatherIsShownInTheGameOverviewOnly() {
    startNewGame("Toronto", "Ann", "Bob");
    assertTrue(isVisibleChain(labelWithText(app, "Sunny")), "in the game overview");
    assertNull(find(app, "weather", JLabel.class), "no second weather line above the board");
  }

  /** The first label below root that shows exactly this text, or null. */
  private static JLabel labelWithText(Container root, String text) {
    for (Component c : root.getComponents()) {
      if (c instanceof JLabel l && text.equals(l.getText())) {
        return l;
      }
      if (c instanceof Container inner) {
        JLabel found = labelWithText(inner, text);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  @Test
  void withoutWeatherServiceTheGameStillStarts() {
    AppBuilder offline =
        new AppBuilder(
            new Random(5),
            city -> {
              throw new WeatherUnavailableException("offline");
            },
            new InMemoryGameRepository(),
            new FakeWinRecordRepository(),
            Runnable::run);
    ScreenSwitcher offlineApp = buildWithoutSetupWindow(offline);
    find(offlineApp, "play", JButton.class).doClick();
    ((JComboBox<?>) find(setup, "city", JComboBox.class)).setSelectedItem("Tokyo");
    find(setup, "name1", JTextField.class).setText("Ann");
    find(setup, "name2", JTextField.class).setText("Bob");
    find(setup, "start", JButton.class).doClick();
    flush();
    assertEquals("Current turn: Ann", find(offlineApp, "turn", JLabel.class).getText());
    assertNotNull(labelWithText(offlineApp, "Unavailable"), "the game overview says so");
  }

  @Test
  void theDefaultBuilderCreatesApplicationWithWeatherService() {
    // building the screens does not make a weather API request
    AppBuilder production = new AppBuilder();
    assertNotNull(production.buildScreens());
    assertNotNull(production.getGameView());
    assertNotNull(production.getPlaceInitialController());
    assertNotNull(production.getGameOverPresenter());
  }

  @Test
  void thePartsForOtherPeopleAreOnlyAvailableOnceBuilt() {
    AppBuilder fresh =
        new AppBuilder(
            new Random(1),
            sunny,
            new InMemoryGameRepository(),
            new FakeWinRecordRepository(),
            Runnable::run);
    assertThrows(IllegalStateException.class, fresh::getGameView);
    assertThrows(IllegalStateException.class, fresh::getPlaceInitialController);
    assertThrows(IllegalStateException.class, fresh::getGameOverPresenter);
  }

  @Test
  void endTurnBeforeRollingShowsTheRefusalOnTheGameScreen() {
    startNewGame("Toronto", "Ann", "Bob");
    finishSetup(repository.get());
    assertEquals("Roll Dice", label("instruction"));

    click("endTurn");
    assertEquals("Roll the dice before ending your turn.", label("gameError"));
    assertEquals("Current turn: Ann", label("turn"));
  }

  @Test
  void endTurnAfterRollingPassesTheTurn() {
    startNewGame("Toronto", "Ann", "Bob");
    Game game = repository.get();
    finishSetup(game);

    click("rollDice");
    click("endTurn");
    assertEquals("Current turn: Bob", label("turn"));
    assertEquals("Ann ended their turn.", previousAction());
  }

  // ---- rolling the dice ----

  @Test
  void rollingTheDiceShowsTheResultAndWhatToDoNext() {
    startNewGame("Toronto", "Ann", "Bob");
    finishSetup(repository.get());

    click("rollDice");

    assertTrue(previousAction().startsWith("Ann rolled a"), previousAction());
    assertEquals("Build, Trade, End Turn", label("instruction"));
    assertEquals(" ", label("message"), "the Rolled Dice menu shows the roll instead");
    assertTrue(rolledDice.hasRoll());
    assertEquals(" ", label("gameError"));
    assertTrue(repository.get().hasRolled());
  }

  @Test
  void rollingTheDiceRefreshesTheGameStatusPanel() {
    startNewGame("Toronto", "Ann", "Bob");
    Game game = repository.get();
    finishSetup(game);

    boolean someoneReceivedResources = false;
    for (int turn = 0; turn < 40; turn++) {
      int before = totalResources(game);
      click("rollDice");
      someoneReceivedResources |= totalResources(game) > before;
      for (Player player : game.getPlayers()) {
        assertEquals(
            player.getResources().getTotalResources(),
            resourcesShownOnTheStatusCard(player.getName()),
            player.getName() + " after roll " + turn);
      }
      click("endTurn");
    }
    assertTrue(someoneReceivedResources, "the test never saw a roll that produced resources");
  }

  @Test
  void rollingTwiceInOneTurnShowsTheRefusal() {
    startNewGame("Toronto", "Ann", "Bob");
    finishSetup(repository.get());

    click("rollDice");
    click("rollDice");

    assertEquals("You have already rolled this turn.", label("gameError"));
  }

  @Test
  void rollingDuringSetupShowsTheRefusal() {
    startNewGame("Toronto", "Ann", "Bob");

    click("rollDice");

    assertEquals("Finish placing the starting settlements and roads first.", label("gameError"));
    assertFalse(repository.get().hasRolled());
  }

  /** Ann gets to 9 points with real settlements, then wins by upgrading one from the build menu. */
  private void winByUpgradingFromTheBuildMenu(Game game) {
    click("rollDice");
    Player ann = game.getCurrentPlayer();
    Board gameBoard = game.getBoard();
    for (Vertex v : gameBoard.getVertices()) {
      if (ann.getVictoryPoints() >= 9) {
        break;
      }
      if (gameBoard.isValidSettlementLocation(v, ann, true)) {
        gameBoard.placeBuilding(v, new Settlement(ann, v));
      }
    }
    assertEquals(9, ann.getVictoryPoints());
    ann.getResources().addResource(ResourceType.GRAIN, 2);
    ann.getResources().addResource(ResourceType.ORE, 3);

    build("City");
    clickVertex(board().getHighlightedVertexIds().iterator().next());
  }

  @Test
  void aBuildThatWinsShowsTheVictoryScreenAndTheMenuIsReachableAgain() {
    startNewGame("London", "Ann", "Bob");
    Game game = repository.get();
    finishSetup(game);

    winByUpgradingFromTheBuildMenu(game);

    assertEquals(GamePhase.GAME_OVER, game.getPhase());
    assertTrue(isVisibleChain(find(app, "backToMenu", JButton.class)));
    assertFalse(isVisibleChain(find(app, "play", JButton.class)));
    assertEquals("Winner: Ann", label("winner"));
    assertEquals("Ann: 10 points  (winner)", label("score0"));
    assertEquals("Bob: 2 points", label("score1"));

    click("backToMenu");
    assertTrue(isVisibleChain(find(app, "play", JButton.class)));
    assertNull(repository.get());
    assertEquals("", find(setup, "name1", JTextField.class).getText());

    startNewGame("Tokyo", "Cat", "Dan", "Eve");
    assertEquals("Current turn: Cat", label("turn"));
    assertEquals(3, repository.get().getPlayers().size());
  }

  /** What the game screen shows, so a second game can be compared with a fresh first game. */
  private java.util.List<String> gameScreenTexts() {
    return java.util.List.of(
        label("turn"),
        label("instruction"),
        label("message"),
        label("gameError"),
        label("longest-road-holder"),
        label("longest-road-length"),
        label("longest-road-bonus"));
  }

  @Test
  void aSecondGameAfterAVictoryStartsCleanAndCanBeWonAgain() {
    startNewGame("London", "Ann", "Bob");
    Game first = repository.get();
    java.util.List<String> freshScreen = gameScreenTexts();
    finishSetup(first);
    winByUpgradingFromTheBuildMenu(first);
    click("backToMenu");

    startNewGame("London", "Ann", "Bob");
    Game second = repository.get();

    assertNotSame(first, second);
    assertEquals(GamePhase.SETUP, second.getPhase());
    assertEquals(freshScreen, gameScreenTexts());
    assertTrue(isVisibleChain(find(app, "turn", JLabel.class)));
    assertTrue(board().getVertices().stream().allMatch(v -> "NONE".equals(v.building())));
    assertTrue(board().getEdges().stream().allMatch(e -> e.ownerIndex() < 0));
    assertNull(board().getSelectedStructure());
    assertEquals(second.getBoard().getTiles().size(), board().getTiles().size());
    for (Tile tile : second.getBoard().getTiles()) {
      assertEquals(tile.getNumberToken(), board().getTiles().get(tile.getId()).numberToken());
    }
    assertEquals(0, resourcesShownOnTheStatusCard("Ann"));
    assertEquals(0, resourcesShownOnTheStatusCard("Bob"));

    finishSetup(second);
    winByUpgradingFromTheBuildMenu(second);
    assertEquals(GamePhase.GAME_OVER, second.getPhase());
    assertTrue(isVisibleChain(find(app, "backToMenu", JButton.class)));
    assertEquals("Winner: Ann", label("winner"));
    assertEquals(
        java.util.List.of(new WinRecord("Ann", 2)),
        winRecords.stored,
        "each win is recorded once, so two wins by Ann make 2");
  }

  @Test
  void aBuildThatDoesNotWinStaysOnTheGameScreen() {
    startNewGame("London", "Ann", "Bob");
    Game game = repository.get();
    finishSetup(game);
    click("rollDice");
    Player ann = game.getCurrentPlayer();
    ann.getResources().addResource(ResourceType.LUMBER, 1);
    ann.getResources().addResource(ResourceType.BRICK, 1);

    build("Road");
    clickEdge(board().getHighlightedEdgeIds().iterator().next());

    assertEquals(GamePhase.PLAYING, game.getPhase());
    assertTrue(isVisibleChain(find(app, "endTurn", JButton.class)));
    assertFalse(isVisibleChain(find(app, "backToMenu", JButton.class)));
  }

  // ---- the board ----

  @Test
  void theBoardViewTakesThePlaceOfThePlaceholder() {
    assertNull(find(app, "boardPlaceholder", JLabel.class));
    assertNotNull(findType(app, BoardPanel.class));
    assertNotNull(find(app, "build", JButton.class), "Build under the board");
    assertNull(buttonWithText(app, "Road"), "no build buttons above the board");
    assertNull(buttonWithText(app, "Settlement"));
    assertNull(buttonWithText(app, "City"));
  }

  @Test
  void startingGameDrawsTheBoardTheGameIsPlayedOn() {
    startNewGame("Toronto", "Ann", "Bob");
    Board played = repository.get().getBoard();

    assertEquals(19, board().getTiles().size());
    assertEquals(played.getVertices().size(), board().getVertices().size());
    assertEquals(played.getEdges().size(), board().getEdges().size());
    for (int i = 0; i < 19; i++) {
      Tile tile = played.getTiles().get(i);
      TileView drawn = board().getTiles().get(i);
      assertEquals(tile.getTerrain().name(), drawn.terrain(), "tile " + i);
      assertEquals(tile.getNumberToken(), drawn.numberToken(), "tile " + i);
    }
    assertEquals(BoardState.VERTEX, board().getSetupTarget());
  }

  @Test
  void theBoardHasNoNeighbouringRedNumbers() {
    startNewGame("Toronto", "Ann", "Bob");
    for (TileView a : board().getTiles()) {
      for (TileView b : board().getTiles()) {
        boolean neighbours =
            a.id() != b.id()
                && Math.hypot(a.centre().x() - b.centre().x(), a.centre().y() - b.centre().y())
                    < 2.0;
        assertFalse(neighbours && a.red() && b.red(), "tiles " + a.id() + " and " + b.id());
      }
    }
  }

  @Test
  void everyGameGetsNewBoard() {
    startNewGame("Toronto", "Ann", "Bob");
    Board first = repository.get().getBoard();
    repository.clear();
    startNewGame("Toronto", "Ann", "Bob");
    assertNotSame(first, repository.get().getBoard());
  }

  @Test
  void clickingTheBoardPlacesTheInitialSettlementAndRoad() {
    startNewGame("Toronto", "Ann", "Bob");
    Game game = repository.get();
    Vertex spot = firstValidSpot(game);

    clickVertex(spot.getId());
    assertTrue(spot.isOccupied());
    assertEquals("Ann", spot.getBuilding().getOwner().getName());
    assertEquals("SETTLEMENT", board().getVertices().get(spot.getId()).building());
    assertEquals(BoardState.EDGE, board().getSetupTarget());
    assertEquals("Place your road", label("instruction"));

    Edge road = freeEdgeNextToLastSettlement(game);
    clickEdge(road.getId());
    assertTrue(road.isOccupied());
    assertEquals(0, board().getEdges().get(road.getId()).ownerIndex());
    assertEquals(BoardState.VERTEX, board().getSetupTarget());
    assertEquals("Current turn: Bob", label("turn"));
  }

  @Test
  void edgeClickWhileSettlementIsExpectedChangesNothing() {
    startNewGame("Toronto", "Ann", "Bob");
    Game game = repository.get();
    clickEdge(0);
    assertTrue(game.getBoard().getEdges().stream().noneMatch(Edge::isOccupied));
    assertTrue(game.getBoard().getVertices().stream().noneMatch(Vertex::isOccupied));
    assertEquals("Place your settlement", label("instruction"));
  }

  @Test
  void refusedSetupClickShowsTheReason() {
    startNewGame("Toronto", "Ann", "Bob");
    Game game = repository.get();
    Vertex spot = firstValidSpot(game);
    clickVertex(spot.getId());
    clickEdge(freeEdgeNextToLastSettlement(game).getId());

    clickVertex(spot.getId()); // Bob clicks Ann's settlement
    assertEquals("That spot is already taken.", label("gameError"));
    assertEquals("Current turn: Bob", label("turn"));
  }

  @Test
  void theWholeSetupCanBePlayedByClickingTheBoard() {
    startNewGame("Toronto", "Ann", "Bob");
    Game game = repository.get();
    while (game.getPhase() == GamePhase.SETUP) {
      clickVertex(firstValidSpot(game).getId());
      clickEdge(freeEdgeNextToLastSettlement(game).getId());
    }
    assertEquals("Roll Dice", label("instruction"));
    assertEquals("Current turn: Ann", label("turn"));
    assertNull(board().getSetupTarget(), "clicks belong to the build menu now");
    long drawnSettlements =
        board().getVertices().stream().filter(v -> "SETTLEMENT".equals(v.building())).count();
    assertEquals(4, drawnSettlements);
  }

  @Test
  void theBuildMenuAsksForTheDiceFirst() {
    startNewGame("Toronto", "Ann", "Bob");
    finishSetup(repository.get());
    build("Road");
    assertEquals(
        "Roll the dice before building.",
        find(buildMenu, "buildMessage", JLabel.class).getText(),
        "shown in the Build menu");
    assertEquals("", board().getMessage(), "not on the board");
    assertNull(board().getSelectedStructure());
  }

  @Test
  void afterRollingRoadCanBeBuiltFromTheBuildMenu() {
    startNewGame("Toronto", "Ann", "Bob");
    Game game = repository.get();
    finishSetup(game);
    click("rollDice");
    Player ann = game.getCurrentPlayer();
    ann.getResources().addResource(ResourceType.LUMBER, 1);
    ann.getResources().addResource(ResourceType.BRICK, 1);
    final int roadsBefore = ann.getRoads().size();

    build("Road");
    assertEquals("ROAD", board().getSelectedStructure());
    assertFalse(board().getHighlightedEdgeIds().isEmpty());

    int target = board().getHighlightedEdgeIds().iterator().next();
    clickEdge(target);
    assertEquals(roadsBefore + 1, ann.getRoads().size());
    assertEquals(0, board().getEdges().get(target).ownerIndex());
    assertTrue(board().getMessage().startsWith("Ann built a road"), board().getMessage());
    assertNull(board().getSelectedStructure());
  }

  /** Starts a game, finishes the setup and rolls, so the first player can build a road. */
  private Player readyToBuildARoad() {
    startNewGame("Toronto", "Ann", "Bob");
    Game game = repository.get();
    finishSetup(game);
    click("rollDice");
    Player ann = game.getCurrentPlayer();
    ann.getResources().addResource(ResourceType.LUMBER, 1);
    ann.getResources().addResource(ResourceType.BRICK, 1);
    return ann;
  }

  private String buildMenuMessage() {
    return find(buildMenu, "buildMessage", JLabel.class).getText();
  }

  @Test
  void duringTheStartingPlacementsTheButtonsUnderTheBoardOnlyShowAnError() {
    startNewGame("Toronto", "Ann", "Bob");
    final String error = "Finish placing the starting settlements and roads first.";

    for (String button : java.util.List.of("rollDice", "build", "resourceShop", "endTurn")) {
      click(button);
      assertEquals(error, label("gameError"), button);
    }

    assertNull(buildMenu, "the Build menu did not open");
    assertEquals(0, shopsOpened, "the shop did not open");
    assertNull(rolledDice, "the dice were not rolled");
    assertEquals("Current turn: Ann", label("turn"));
    assertEquals("Place your settlement", label("instruction"));
  }

  @Test
  void afterTheStartingPlacementsBuildAndShopOpen() {
    startNewGame("Toronto", "Ann", "Bob");
    finishSetup(repository.get());

    click("build");
    click("resourceShop");

    assertNotNull(buildMenu);
    assertEquals(1, shopsOpened);
  }

  @Test
  void rollingShowsTheDiceTheTotalAndEveryPlayerInTheRolledDiceMenu() {
    startNewGame("Toronto", "Ann", "Bob");
    finishSetup(repository.get());

    click("rollDice");

    assertNotNull(rolledDice, "the menu is shown after the roll");
    int one = Integer.parseInt(find(rolledDice, "dieOneValue", JLabel.class).getText());
    int two = Integer.parseInt(find(rolledDice, "dieTwoValue", JLabel.class).getText());
    assertTrue(one >= 1 && one <= 6 && two >= 1 && two <= 6);
    assertEquals(
        "Total value rolled: " + (one + two),
        find(rolledDice, "totalValue", JLabel.class).getText());
    assertEquals("Ann received:", find(rolledDice, "received-Ann", JLabel.class).getText());
    assertEquals("Bob received:", find(rolledDice, "received-Bob", JLabel.class).getText());
  }

  @Test
  void endingTheTurnWipesTheRolledDiceMenu() {
    startNewGame("Toronto", "Ann", "Bob");
    finishSetup(repository.get());
    click("rollDice");

    click("endTurn");

    assertEquals(" ", find(rolledDice, "dieOneValue", JLabel.class).getText());
    assertEquals(" ", find(rolledDice, "dieTwoValue", JLabel.class).getText());
    assertEquals(
        "Total value rolled: ", find(rolledDice, "totalValue", JLabel.class).getText());
  }

  @Test
  void choosingARoadSaysWhereToPlaceItInTheBuildMenu() {
    readyToBuildARoad();

    build("Road");

    assertEquals("Place the road on the valid highlighted locations.", buildMenuMessage());
    assertFalse(board().getHighlightedEdgeIds().isEmpty());
  }

  @Test
  void whilePlacingRollDiceShopAndEndTurnAreRefused() {
    Player ann = readyToBuildARoad();
    build("Road");
    final String refused =
        "Can not perform such action. Place the road on the valid highlighted locations.";

    click("endTurn");
    assertEquals(ann, repository.get().getCurrentPlayer(), "the turn did not end");
    assertEquals(refused, buildMenuMessage());

    click("rollDice");
    assertEquals(refused, buildMenuMessage());

    click("resourceShop");
    assertEquals(refused, buildMenuMessage());
    assertEquals("ROAD", board().getSelectedStructure(), "still placing the road");
  }

  @Test
  void cancelGoesBackToNormalWithTheMenuStillThere() {
    Player ann = readyToBuildARoad();
    build("Road");

    buildMenu.cancelBuilding();
    flush();

    assertNull(board().getSelectedStructure());
    assertTrue(board().getHighlightedEdgeIds().isEmpty());
    assertEquals(" ", buildMenuMessage());
    click("endTurn");
    assertNotSame(ann, repository.get().getCurrentPlayer(), "End Turn works again");
  }

  @Test
  void placingTheRoadGoesBackToNormal() {
    readyToBuildARoad();
    build("Road");

    clickEdge(board().getHighlightedEdgeIds().iterator().next());

    assertEquals(" ", buildMenuMessage());
    assertNull(board().getSelectedStructure());
    click("endTurn");
    assertEquals("Current turn: Bob", label("turn"));
  }

  @Test
  void theBoardViewModelIsOnlyAvailableOnceBuilt() {
    AppBuilder fresh =
        new AppBuilder(
            new Random(1),
            sunny,
            new InMemoryGameRepository(),
            new FakeWinRecordRepository(),
            Runnable::run);
    assertThrows(IllegalStateException.class, fresh::getBoardViewModel);
    fresh.buildScreens();
    assertNotNull(fresh.getBoardViewModel());
  }

  @Test
  void constructorRejectsNulls() {
    FakeWinRecordRepository wins = new FakeWinRecordRepository();
    assertThrows(
        NullPointerException.class,
        () -> new AppBuilder(null, sunny, repository, wins, Runnable::run));
    assertThrows(
        NullPointerException.class,
        () -> new AppBuilder(new Random(), null, repository, wins, Runnable::run));
    assertThrows(
        NullPointerException.class,
        () -> new AppBuilder(new Random(), sunny, null, wins, Runnable::run));
    assertThrows(
        NullPointerException.class,
        () -> new AppBuilder(new Random(), sunny, repository, null, Runnable::run));
    assertThrows(
        NullPointerException.class,
        () -> new AppBuilder(new Random(), sunny, repository, wins, null));
  }
}
