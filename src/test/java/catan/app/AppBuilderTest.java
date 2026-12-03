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
import catan.framework.ui.swing.GameSetupPanel;
import catan.framework.ui.swing.ScreenSwitcher;
import catan.interfaceadapter.viewmodel.BoardPoint;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.TileView;
import catan.usecase.port.FakeWinRecordRepository;
import catan.usecase.port.WinRecord;
import catan.usecase.weather.WeatherDataAccessInterface;
import catan.usecase.weather.WeatherUnavailableException;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.util.Random;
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
      new AppBuilder(
          new Random(5), sunny, repository, new FakeWinRecordRepository(), Runnable::run);
  /** The game setup form, handed over by the Play button instead of opening in a window. */
  private GameSetupPanel setup;
  private final ScreenSwitcher app = buildWithoutSetupWindow(builder);

  // ---- helpers ----

  /** Builds the screens with Play handing over its form, since a window would wait for a click. */
  private ScreenSwitcher buildWithoutSetupWindow(AppBuilder appBuilder) {
    appBuilder.setGameSetupOpener((window, panel) -> setup = panel);
    return appBuilder.buildScreens();
  }

  private String label(String name) {
    return find(app, name, JLabel.class).getText();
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
    double scale = Math.min(720 / (2 * (Math.sqrt(3) * 2.5 + 0.55)), 640 / (2 * (4.0 + 0.55)));
    int x = (int) Math.round(360 + p.x() * scale);
    int y = (int) Math.round(320 + p.y() * scale);
    panel.dispatchEvent(
        new MouseEvent(
            panel,
            MouseEvent.MOUSE_CLICKED,
            System.currentTimeMillis(),
            0,
            x,
            y,
            1,
            false,
            MouseEvent.BUTTON1));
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
    assertEquals("Place a settlement", label("instruction"));
    assertEquals("Players: Ann, Bob", label("players"));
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
  void theWeatherIsShownOnTheGameScreen() {
    startNewGame("Toronto", "Ann", "Bob");
    assertEquals("Weather in Toronto: Sunny   |   Bonus: Lumber x2", label("weather"));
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
    assertEquals(
        "Weather unavailable: normal resource production   |   Bonus: none",
        find(offlineApp, "weather", JLabel.class).getText());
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
    assertEquals("Roll the dice", label("instruction"));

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
    assertEquals("Ann ended their turn.", label("message"));
  }

  // ---- rolling the dice ----

  @Test
  void rollingTheDiceShowsTheResultAndWhatToDoNext() {
    startNewGame("Toronto", "Ann", "Bob");
    finishSetup(repository.get());

    click("rollDice");

    assertTrue(label("message").startsWith("Ann rolled "), label("message"));
    assertEquals("Build or end your turn", label("instruction"));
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

    buttonWithText(app, "City").doClick();
    flush();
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
    assertFalse(isVisibleChain(find(app, "start", JButton.class)));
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
        label("weather"),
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

    buttonWithText(app, "Road").doClick();
    flush();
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
    assertNotNull(buttonWithText(app, "Road"));
    assertNotNull(buttonWithText(app, "Settlement"));
    assertNotNull(buttonWithText(app, "City"));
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
    assertEquals("Place a road next to your new settlement", label("instruction"));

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
    assertEquals("Place a settlement", label("instruction"));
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
    assertEquals("Roll the dice", label("instruction"));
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
    buttonWithText(app, "Road").doClick();
    flush();
    assertEquals("Roll the dice before building.", board().getMessage());
    assertTrue(board().isError());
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

    buttonWithText(app, "Road").doClick();
    flush();
    assertEquals("ROAD", board().getSelectedStructure());
    assertFalse(board().getHighlightedEdgeIds().isEmpty());

    int target = board().getHighlightedEdgeIds().iterator().next();
    clickEdge(target);
    assertEquals(roadsBefore + 1, ann.getRoads().size());
    assertEquals(0, board().getEdges().get(target).ownerIndex());
    assertTrue(board().getMessage().startsWith("Ann built a road"), board().getMessage());
    assertNull(board().getSelectedStructure());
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
