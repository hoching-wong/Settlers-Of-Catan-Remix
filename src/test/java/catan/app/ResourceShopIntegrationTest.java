package catan.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.Player;
import catan.entity.ResourceType;
import catan.entity.Vertex;
import catan.framework.persistence.InMemoryGameRepository;
import catan.framework.ui.swing.GameSetupPanel;
import catan.framework.ui.swing.ResourceShopPanel;
import catan.framework.ui.swing.ScreenSwitcher;
import catan.usecase.port.FakeWinRecordRepository;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests resource exchanges through the connected application components. */
class ResourceShopIntegrationTest {

  private final InMemoryGameRepository repository = new InMemoryGameRepository();

  private final AppBuilder builder =
      new AppBuilder(
          new Random(5), city -> 0, repository, new FakeWinRecordRepository(), Runnable::run);

  private ScreenSwitcher app;
  private ResourceShopPanel shopPanel;

  /** The game setup form, handed over by the Play button instead of opening in a window. */
  private GameSetupPanel setup;

  @BeforeEach
  void setUp() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      builder.setResourceShopOpener((window, panel) -> {
        shopPanel = panel;
        shopPanel.prepareForDisplay();
      });

      builder.setGameSetupOpener((window, panel) -> setup = panel);

      // Rolling would open the Rolled Dice window; this test only needs the roll itself.
      builder.setRolledDiceOpener((window, panel) -> {});

      // Ending a turn while able to build would open a Yes/No window.
      builder.setEndTurnConfirm((window, question) -> true);

      app = builder.buildScreens();
      startGame();
      finishSetup();
    });
  }

  @Test
  void shopButtonOpensResourceShop() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      openShop();

      assertNotNull(shopPanel);
      assertNotNull(findLabel(shopPanel, "Resource Shop"));
      assertNotNull(findLabel(shopPanel, "Current Player: Alice"));
      assertNotNull(findLabel(shopPanel, "Exchange Rate: 4 : 1"));
    });
  }

  @Test
  void successfulExchangeUpdatesBothPanels() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      Game game = repository.get();

      game.getCurrentPlayer().getResources().addResource(ResourceType.BRICK, 8);

      click(app, "rollDice");

      final int brickBefore = resourceCount("Alice", ResourceType.BRICK);
      final int lumberBefore = resourceCount("Alice", ResourceType.LUMBER);

      final int bobBrickBefore = resourceCount("Bob", ResourceType.BRICK);
      final int bobLumberBefore = resourceCount("Bob", ResourceType.LUMBER);

      openShop();

      assertEquals(brickBefore, shopResourceCount("Brick"));
      assertEquals(lumberBefore, shopResourceCount("Lumber"));

      exchange(ResourceType.BRICK, ResourceType.LUMBER);

      assertEquals(brickBefore - 4, resourceCount("Alice", ResourceType.BRICK));
      assertEquals(lumberBefore + 1, resourceCount("Alice", ResourceType.LUMBER));

      assertEquals(brickBefore - 4, shopResourceCount("Brick"));
      assertEquals(lumberBefore + 1, shopResourceCount("Lumber"));

      assertStatusCount("Alice", ResourceType.BRICK, brickBefore - 4);
      assertStatusCount("Alice", ResourceType.LUMBER, lumberBefore + 1);

      assertEquals(bobBrickBefore, resourceCount("Bob", ResourceType.BRICK));
      assertEquals(bobLumberBefore, resourceCount("Bob", ResourceType.LUMBER));

      assertStatusCount("Bob", ResourceType.BRICK, bobBrickBefore);
      assertStatusCount("Bob", ResourceType.LUMBER, bobLumberBefore);

      assertNotNull(findLabel(shopPanel, "Successfully exchanged 4 Brick for 1 Lumber."));
    });
  }

  @Test
  void rejectsExchangeBeforeRollingDice() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final int brickBefore = resourceCount("Alice", ResourceType.BRICK);
      final int lumberBefore = resourceCount("Alice", ResourceType.LUMBER);

      openShop();
      exchange(ResourceType.BRICK, ResourceType.LUMBER);

      assertNotNull(findLabel(shopPanel, "Roll the dice before exchanging resources."));

      assertEquals(brickBefore, resourceCount("Alice", ResourceType.BRICK));
      assertEquals(lumberBefore, resourceCount("Alice", ResourceType.LUMBER));

      assertEquals(brickBefore, shopResourceCount("Brick"));
      assertEquals(lumberBefore, shopResourceCount("Lumber"));

      assertStatusCount("Alice", ResourceType.BRICK, brickBefore);
      assertStatusCount("Alice", ResourceType.LUMBER, lumberBefore);
    });
  }

  @Test
  void failedExchangeDoesNotChangeEitherPanel() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      click(app, "rollDice");

      final int brickBefore = resourceCount("Alice", ResourceType.BRICK);

      openShop();
      exchange(ResourceType.BRICK, ResourceType.BRICK);

      assertNotNull(findLabel(shopPanel, "Please select two different resources."));

      assertEquals(brickBefore, resourceCount("Alice", ResourceType.BRICK));
      assertEquals(brickBefore, shopResourceCount("Brick"));
      assertStatusCount("Alice", ResourceType.BRICK, brickBefore);
    });
  }

  @Test
  void shopUsesNextPlayersResourcesAfterTurnChanges() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      Game game = repository.get();

      game.getPlayers().get(1).getResources().addResource(ResourceType.BRICK, 8);

      click(app, "rollDice");
      openShop();

      assertNotNull(findLabel(shopPanel, "Current Player: Alice"));

      click(app, "endTurn");
      click(app, "rollDice");

      final int aliceBrickBefore = resourceCount("Alice", ResourceType.BRICK);
      final int aliceLumberBefore = resourceCount("Alice", ResourceType.LUMBER);

      final int bobBrickBefore = resourceCount("Bob", ResourceType.BRICK);
      final int bobLumberBefore = resourceCount("Bob", ResourceType.LUMBER);

      openShop();

      assertNotNull(findLabel(shopPanel, "Current Player: Bob"));
      assertEquals(bobBrickBefore, shopResourceCount("Brick"));
      assertEquals(bobLumberBefore, shopResourceCount("Lumber"));

      exchange(ResourceType.BRICK, ResourceType.LUMBER);

      assertEquals(aliceBrickBefore, resourceCount("Alice", ResourceType.BRICK));
      assertEquals(aliceLumberBefore, resourceCount("Alice", ResourceType.LUMBER));

      assertEquals(bobBrickBefore - 4, resourceCount("Bob", ResourceType.BRICK));
      assertEquals(bobLumberBefore + 1, resourceCount("Bob", ResourceType.LUMBER));

      assertEquals(bobBrickBefore - 4, shopResourceCount("Brick"));
      assertEquals(bobLumberBefore + 1, shopResourceCount("Lumber"));

      assertStatusCount("Bob", ResourceType.BRICK, bobBrickBefore - 4);
      assertStatusCount("Bob", ResourceType.LUMBER, bobLumberBefore + 1);
    });
  }

  @Test
  void reopeningShopClearsPreviousMessage() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      openShop();
      exchange(ResourceType.BRICK, ResourceType.LUMBER);

      assertNotNull(findLabel(shopPanel, "Roll the dice before exchanging resources."));

      openShop();

      assertNull(findLabel(shopPanel, "Roll the dice before exchanging resources."));
    });
  }

  private void startGame() {
    click(app, "play");
    find(setup, "playerCount", JComboBox.class).setSelectedItem(2);
    find(setup, "name1", JTextField.class).setText("Alice");
    find(setup, "name2", JTextField.class).setText("Bob");
    find(setup, "city", JComboBox.class).setSelectedItem("Toronto");

    click(setup, "start");

    assertNotNull(repository.get());
  }

  private void finishSetup() {
    Game game = repository.get();

    while (game.getPhase() == GamePhase.SETUP) {
      Player player = game.getCurrentPlayer();

      Vertex vertex =
          game.getBoard().getVertices().stream()
              .filter(v -> game.getBoard().isValidSettlementLocation(v, player, true))
              .findFirst()
              .orElseThrow();

      builder.getPlaceInitialController().place(vertex.getId());

      int edgeId =
          vertex.getAdjacentEdges().stream()
              .filter(e -> !e.isOccupied())
              .findFirst()
              .orElseThrow()
              .getId();

      builder.getPlaceInitialController().place(edgeId);
    }

    assertEquals(GamePhase.PLAYING, game.getPhase());
  }

  private void openShop() {
    click(app, "resourceShop");
    assertNotNull(shopPanel);
  }

  private void exchange(ResourceType offeredResource, ResourceType requestedResource) {
    find(shopPanel, "offeredResource", JComboBox.class).setSelectedItem(offeredResource.name());
    find(shopPanel, "requestedResource", JComboBox.class).setSelectedItem(requestedResource.name());

    click(shopPanel, "exchangeResources");
  }

  private int resourceCount(String playerName, ResourceType resource) {
    Player player =
        repository.get().getPlayers().stream()
            .filter(p -> playerName.equals(p.getName()))
            .findFirst()
            .orElseThrow();

    return player.getResources().getResourceCount(resource);
  }

  private int shopResourceCount(String resourceName) {
    JLabel nameLabel = findLabel(shopPanel, resourceName);

    assertNotNull(nameLabel);

    final BorderLayout layout = (BorderLayout) nameLabel.getParent().getLayout();

    JLabel countLabel = (JLabel) layout.getLayoutComponent(BorderLayout.SOUTH);

    assertNotNull(countLabel);

    return Integer.parseInt(countLabel.getText());
  }

  private void assertStatusCount(String playerName, ResourceType resource, int expected) {
    Container playerCard = find(app, "player-card-" + playerName, Container.class);

    assertNotNull(playerCard);

    Container resourceBlock = find(playerCard, "resource-" + resource.name(), Container.class);

    assertNotNull(resourceBlock);

    JLabel countLabel = find(resourceBlock, "resource-count", JLabel.class);

    assertNotNull(countLabel);
    assertEquals(String.valueOf(expected), countLabel.getText());
  }

  private static void click(Container root, String name) {
    JButton button = find(root, name, JButton.class);

    assertNotNull(button);

    button.doClick();
  }

  private static <T extends Component> T find(Container root, String name, Class<T> type) {

    for (Component component : root.getComponents()) {
      if (name.equals(component.getName()) && type.isInstance(component)) {
        return type.cast(component);
      }

      if (component instanceof Container container) {
        T result = find(container, name, type);

        if (result != null) {
          return result;
        }
      }
    }

    return null;
  }

  private static JLabel findLabel(Component component, String text) {
    if (component instanceof JLabel label && text.equals(label.getText())) {
      return label;
    }

    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        JLabel result = findLabel(child, text);

        if (result != null) {
          return result;
        }
      }
    }

    return null;
  }
}
