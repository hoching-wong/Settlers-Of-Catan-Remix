package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.Game;
import catan.entity.Player;
import catan.entity.ResourceType;
import catan.entity.StructureType;
import catan.entity.Vertex;
import catan.framework.persistence.InMemoryGameRepository;
import catan.interfaceadapter.controller.BuildController;
import catan.interfaceadapter.controller.EndTurnController;
import catan.interfaceadapter.controller.PlaceInitialController;
import catan.interfaceadapter.controller.RollDiceController;
import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.controller.ViewGameStatusController;
import catan.interfaceadapter.presenter.BuildPresenter;
import catan.interfaceadapter.presenter.EndTurnPresenter;
import catan.interfaceadapter.presenter.LongestRoadPresenter;
import catan.interfaceadapter.presenter.PlaceInitialPresenter;
import catan.interfaceadapter.presenter.RollDicePresenter;
import catan.interfaceadapter.presenter.StartGamePresenter;
import catan.interfaceadapter.presenter.ViewGameStatusPresenter;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.usecase.TestGames;
import catan.usecase.build.BuildInteractor;
import catan.usecase.build.placement.PlacementStrategies;
import catan.usecase.endturn.EndTurnInteractor;
import catan.usecase.longestroad.LongestRoadInteractor;
import catan.usecase.placeinitial.PlaceInitialInteractor;
import catan.usecase.rolldice.RollDiceInteractor;
import catan.usecase.startgame.StartGameInteractor;
import catan.usecase.viewgamestatus.ViewGameStatusInteractor;
import catan.usecase.weather.WeatherDataAccessInterface;
import catan.usecase.weather.WeatherInteractor;
import catan.usecase.weather.WeatherUnavailableException;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import java.util.Random;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests game status updates across the connected use cases and Swing view. */
class GameStatusIntegrationTest {
  private final InMemoryGameRepository repository = new InMemoryGameRepository();
  private final GameViewModel gameViewModel = new GameViewModel();
  private final BoardViewModel boardViewModel = new BoardViewModel();
  private final StartMenuViewModel startMenu = new StartMenuViewModel(List.of("Toronto"));
  private final GameStatusViewModel statusViewModel = new GameStatusViewModel();
  private final LongestRoadViewModel longestRoad = new LongestRoadViewModel();
  private final ViewGameStatusController statusController =
      new ViewGameStatusController(
          new ViewGameStatusInteractor(repository, new ViewGameStatusPresenter(statusViewModel)));
  private GameStatusPanel statusPanel;
  private int refreshCount;

  @BeforeEach
  void setUp() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> statusPanel = new GameStatusPanel(statusViewModel, startMenu));
  }

  @Test
  void gameStartUpdatesStatusPanel() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final StartGameController controller = startController(city -> 0);
      controller.startGame(List.of("Alice", "Alice"), "Toronto");
      assertEquals(0, refreshCount);
      assertNull(repository.get());

      controller.startGame(List.of("Alice", "Bob"), "Toronto");

      assertNotNull(repository.get());
      assertEquals(1, refreshCount);
      assertEquals(2, statusViewModel.getPlayers().size());
      assertEquals("Alice", statusViewModel.getCurrentPlayerName());
      assertEquals("Weather: Sunny", statusViewModel.getWeatherText());
      assertEquals("Bonus: Lumber x2", statusViewModel.getBonusText());
      assertTrue(hasLabel(statusPanel, "Toronto"));
      assertTrue(hasLabel(statusPanel, "Sunny"));
      assertTrue(hasLabel(statusPanel, "Lumber ×2"));
      assertTrue(hasLabel(playerCard("Alice"), "Current Turn"));
      assertLabelValue(playerCard("Alice"), "victory-points-value", "0");
      assertResourceCount("Alice", ResourceType.LUMBER, 0);
    });
  }

  @Test
  void unavailableWeatherStillStartsGame() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      StartGameController controller =
          startController(city -> {
            throw new WeatherUnavailableException("Weather service unavailable.");
          });
      controller.startGame(List.of("Alice", "Bob"), "Toronto");

      assertNotNull(repository.get());
      assertEquals(1, refreshCount);
      assertEquals(1, repository.get().getWeather().getMultiplier());
      assertEquals("Weather: None", statusViewModel.getWeatherText());
      assertEquals("Bonus: None", statusViewModel.getBonusText());
      assertTrue(hasLabel(statusPanel, "Toronto"));
      assertTrue(hasLabel(statusPanel, "Unavailable"));
      assertTrue(hasLabel(statusPanel, "No Bonus"));
    });
  }

  @Test
  void resourceChangeRefreshesStatusPanel() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final Game game = TestGames.playingGame(4, "Alice", "Bob");
      game.markRolled();
      final Player alice = game.getCurrentPlayer();
      alice.getResources().addResource(ResourceType.LUMBER, 3);
      alice.getResources().addResource(ResourceType.BRICK, 2);
      repository.save(game);
      statusController.execute();

      int edgeId =
          PlacementStrategies.standard()
              .get(StructureType.ROAD)
              .validLocations(game.getBoard(), alice)
              .getFirst();
      buildController().execute("ROAD", edgeId);

      assertEquals(1, refreshCount);
      assertResourceCount("Alice", ResourceType.LUMBER, 2);
      assertResourceCount("Alice", ResourceType.BRICK, 1);
    });
  }

  @Test
  void failedBuildDoesNotRefreshStatus() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      Game game = TestGames.playingGame(4, "Alice", "Bob");
      game.markRolled();
      TestGames.give(game.getCurrentPlayer(), 5);
      repository.save(game);
      statusController.execute();
      final List<GameStatusViewModel.PlayerStatus> previous = statusViewModel.getPlayers();

      buildController().execute("ROAD", -1);

      assertTrue(boardViewModel.getState().isError());
      assertEquals(0, refreshCount);
      assertEquals(previous, statusViewModel.getPlayers());
      assertResourceCount("Alice", ResourceType.LUMBER, 5);
    });
  }

  @Test
  void initialPlacementRefreshesVictoryPoints() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      startController(city -> 0).startGame(List.of("Alice", "Bob"), "Toronto");
      final Game game = repository.get();
      final PlaceInitialController controller =
          new PlaceInitialController(
              new PlaceInitialInteractor(
                  repository,
                  new PlaceInitialPresenter(gameViewModel, boardViewModel, this::refreshStatus)));
      controller.place(-1);
      assertEquals(1, refreshCount);
      assertLabelValue(playerCard("Alice"), "victory-points-value", "0");

      Vertex vertex =
          game.getBoard().getVertices().stream()
              .filter(
                  v -> game.getBoard().isValidSettlementLocation(v, game.getCurrentPlayer(), true))
              .findFirst()
              .orElseThrow();
      controller.place(vertex.getId());

      assertEquals(2, refreshCount);
      assertEquals(1, statusViewModel.getPlayers().getFirst().victoryPoints());
      assertLabelValue(playerCard("Alice"), "victory-points-value", "1");
    });
  }

  @Test
  void diceRollRefreshesResourcesForBothPlayers() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final Game game = TestGames.playingGame(3, "Alice", "Bob");
      repository.save(game);
      statusController.execute();
      assertResourceCount("Alice", ResourceType.ORE, 0);
      assertResourceCount("Bob", ResourceType.ORE, 0);
      final RollDiceController controller =
          new RollDiceController(
              new RollDiceInteractor(
                  repository, new RollDicePresenter(gameViewModel, this::refreshStatus)));

      controller.rollDice();

      assertEquals(6, game.getDice().getTotal());
      assertEquals(1, refreshCount);
      assertResourceCount("Alice", ResourceType.ORE, 1);
      assertResourceCount("Bob", ResourceType.ORE, 2);

      controller.rollDice();
      assertEquals(1, refreshCount);
      assertResourceCount("Alice", ResourceType.ORE, 1);
      assertResourceCount("Bob", ResourceType.ORE, 2);
    });
  }

  @Test
  void endTurnRefreshesCurrentPlayer() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final Game game = TestGames.playingGame(4, "Alice", "Bob");
      repository.save(game);
      statusController.execute();
      assertEquals("Alice", statusViewModel.getCurrentPlayerName());
      final EndTurnController controller =
          new EndTurnController(
              new EndTurnInteractor(
                  repository, new EndTurnPresenter(gameViewModel, this::refreshStatus)));
      controller.endTurn();
      assertEquals(0, refreshCount);

      game.markRolled();
      controller.endTurn();

      assertEquals(1, refreshCount);
      assertEquals("Bob", statusViewModel.getCurrentPlayerName());
      assertTrue(hasLabel(playerCard("Bob"), "Current Turn"));
      assertFalse(hasLabel(playerCard("Alice"), "Current Turn"));
    });
  }

  private StartGameController startController(WeatherDataAccessInterface dataAccess) {
    return new StartGameController(
        new StartGameInteractor(
            repository,
            new WeatherInteractor(dataAccess),
            new StartGamePresenter(
                startMenu,
                gameViewModel,
                new ViewManagerModel(),
                boardViewModel,
                longestRoad,
                this::refreshStatus),
            new Random(1)));
  }

  private BuildController buildController() {
    return new BuildController(
        new BuildInteractor(
            repository,
            new BuildPresenter(
                boardViewModel, new LongestRoadPresenter(longestRoad), this::refreshStatus),
            new LongestRoadInteractor(),
            winnerData -> {}));
  }

  private void refreshStatus() {
    refreshCount++;
    statusController.execute();
  }

  private Component playerCard(String playerName) {
    Component card = findNamed(statusPanel, "player-card-" + playerName);
    assertNotNull(card);
    return card;
  }

  private void assertResourceCount(String playerName, ResourceType resource, int count) {
    GameStatusViewModel.PlayerStatus player =
        statusViewModel.getPlayers().stream()
            .filter(status -> playerName.equals(status.playerName()))
            .findFirst()
            .orElseThrow();
    assertEquals(count, player.resources().get(resource.name()).intValue());
    Component block = findNamed(playerCard(playerName), "resource-" + resource.name());
    assertNotNull(block);
    assertLabelValue(block, "resource-count", String.valueOf(count));
  }

  private static void assertLabelValue(Component parent, String name, String expected) {
    Component component = findNamed(parent, name);
    assertTrue(component instanceof JLabel);
    assertEquals(expected, ((JLabel) component).getText());
  }

  private static Component findNamed(Component component, String name) {
    if (name.equals(component.getName())) {
      return component;
    }
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        Component found = findNamed(child, name);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private static boolean hasLabel(Component component, String text) {
    if (component instanceof JLabel label && text.equals(label.getText())) {
      return true;
    }
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        if (hasLabel(child, text)) {
          return true;
        }
      }
    }
    return false;
  }
}
