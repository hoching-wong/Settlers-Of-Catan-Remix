package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.controller.EndTurnController;
import catan.interfaceadapter.controller.RollDiceController;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.usecase.endturn.EndTurnInputData;
import catan.usecase.rolldice.RollDiceInputData;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class GameViewTest {
  private final GameViewModel viewModel = new GameViewModel();
  private final List<EndTurnInputData> endTurnClicks = new ArrayList<>();
  private final GameView view = new GameView(viewModel, new EndTurnController(endTurnClicks::add));

  private String text(String name) {
    return find(view, name, JLabel.class).getText();
  }

  @Test
  void startsBlankWithEndTurnButtonAndBoardPlaceholder() {
    assertEquals(" ", text("turn"));
    assertEquals(" ", text("instruction"));
    assertEquals(" ", text("message"));
    assertEquals(" ", text("gameError"));
    assertNotNull(find(view, "endTurn", JButton.class));
    assertNotNull(find(view, "boardPlaceholder", JLabel.class));
  }

  @Test
  void showsWhoseTurnItIsAndWhatToDo() {
    viewModel.startGame("Ann", "Place a settlement");
    flush();
    assertEquals("Current turn: Ann", text("turn"));
    assertEquals("Place a settlement", text("instruction"));
  }

  @Test
  void thePlayersAndWeatherAreNotRepeatedAboveTheBoard() {
    viewModel.startGame("Ann", "Place a settlement");
    flush();

    // The game overview on the right already shows them.
    assertNull(find(view, "players", JLabel.class));
    assertNull(find(view, "weather", JLabel.class));
  }

  @Test
  void theBoardHasNoBoxAroundIt() {
    assertNull(find(view, "boardSlot", JPanel.class).getBorder());
  }

  @Test
  void theButtonsAreRightUnderTheBoardAndCentredOnIt() {
    GameView gameView =
        new GameView(
            viewModel, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());
    gameView.setGameStatusPanel(new JPanel());
    gameView.setSize(1100, 700);
    layOut(gameView);

    JPanel board = find(gameView, "boardSlot", JPanel.class);
    JPanel buttons = find(gameView, "gameButtons", JPanel.class);
    Rectangle boardArea =
        SwingUtilities.convertRectangle(board.getParent(), board.getBounds(), gameView);
    Rectangle buttonArea =
        SwingUtilities.convertRectangle(buttons.getParent(), buttons.getBounds(), gameView);

    assertEquals(boardArea.y + boardArea.height, buttonArea.y, "no gap under the board");
    assertEquals(boardArea.getCenterX(), buttonArea.getCenterX(), 1, "centred on the board");
    assertTrue(
        boardArea.getCenterX() < gameView.getWidth() / 2.0 - 50,
        "the board is left of the window's middle, so this checks the board, not the window");
  }

  @Test
  void messagesAndErrorsShowInTheSamePlaceUnderTheButtons() {
    layOut(view);

    JPanel buttons = find(view, "gameButtons", JPanel.class);
    JLabel message = find(view, "message", JLabel.class);
    JLabel error = find(view, "gameError", JLabel.class);
    int messageTop = SwingUtilities.convertPoint(message, 0, 0, view).y;
    int errorTop = SwingUtilities.convertPoint(error, 0, 0, view).y;
    int buttonsBottom = SwingUtilities.convertPoint(buttons, 0, buttons.getHeight(), view).y;

    assertEquals(messageTop, errorTop, "the same line");
    assertSame(message.getParent(), error.getParent());
    assertTrue(messageTop > buttonsBottom, "under the buttons");
  }

  @Test
  void theMessageLineIsHalfALineBelowTheButtons() {
    viewModel.setMessage("Setup complete.");
    flush();
    layOut(view);

    JPanel buttons = find(view, "gameButtons", JPanel.class);
    JLabel message = find(view, "message", JLabel.class);
    int gap =
        SwingUtilities.convertPoint(message, 0, 0, view).y
            - SwingUtilities.convertPoint(buttons, 0, buttons.getHeight(), view).y;

    assertEquals(message.getHeight() / 2.0, gap, 1, "halfway between the two old lines");
  }

  @Test
  void anErrorTakesTheMessagesPlaceUntilItIsCleared() {
    viewModel.setMessage("Setup complete.");
    viewModel.setError("That spot is too close to another settlement.");
    flush();

    assertTrue(find(view, "gameError", JLabel.class).isVisible());
    assertFalse(find(view, "message", JLabel.class).isVisible());

    viewModel.setTurn("Ann", "Place a settlement");
    flush();

    assertFalse(find(view, "gameError", JLabel.class).isVisible());
    assertTrue(find(view, "message", JLabel.class).isVisible());
    assertEquals("Setup complete.", text("message"));
  }

  /** Lays out a container and everything inside it, as showing it in a window would. */
  private static void layOut(Container container) {
    container.doLayout();
    for (Component child : container.getComponents()) {
      if (child instanceof Container inner) {
        layOut(inner);
      }
    }
  }

  @Test
  void theTurnChangesWhenTheViewModelChanges() {
    viewModel.startGame("Ann", "Roll the dice");
    viewModel.setTurn("Bob", "Roll the dice");
    flush();
    assertEquals("Current turn: Bob", text("turn"));
  }

  @Test
  void showsMessagesAndErrors() {
    viewModel.setMessage("Bob received 1 Lumber, 2 Grain.");
    viewModel.setError("That spot is already taken.");
    flush();
    assertEquals("Bob received 1 Lumber, 2 Grain.", text("message"));
    assertEquals("That spot is already taken.", text("gameError"));

    viewModel.setError("");
    flush();
    assertEquals(" ", text("gameError"));
  }

  @Test
  void endTurnButtonCallsTheController() {
    find(view, "endTurn", JButton.class).doClick();
    find(view, "endTurn", JButton.class).doClick();
    assertEquals(2, endTurnClicks.size());
  }

  @Test
  void hasRollDiceButtonBesideEndTurn() {
    JButton rollDice = find(view, "rollDice", JButton.class);
    assertNotNull(rollDice);
    assertEquals("Roll Dice", rollDice.getText());
    assertSame(find(view, "endTurn", JButton.class).getParent(), rollDice.getParent());
  }

  @Test
  void theButtonsAreRollDiceBuildShopThenEndTurn() {
    JPanel buttons = find(view, "gameButtons", JPanel.class);
    List<String> names = new ArrayList<>();
    for (java.awt.Component c : buttons.getComponents()) {
      names.add(c.getName());
    }

    assertEquals(List.of("rollDice", "build", "resourceShop", "endTurn"), names);
    assertEquals("Build", find(view, "build", JButton.class).getText());
  }

  @Test
  void buildIsOffUntilTheBuildMenuIsConnected() {
    JButton build = find(view, "build", JButton.class);
    assertFalse(build.isEnabled());
    assertDoesNotThrow(() -> build.doClick());

    view.setBuildMenuOpener(window -> {});

    assertTrue(build.isEnabled());
  }

  @Test
  void buildOpensTheBuildMenuEachTime() {
    List<Window> opened = new ArrayList<>();
    view.setBuildMenuOpener(opened::add);

    find(view, "build", JButton.class).doClick();
    find(view, "build", JButton.class).doClick();

    assertEquals(2, opened.size());
    assertThrows(NullPointerException.class, () -> view.setBuildMenuOpener(null));
  }

  @Test
  void whileTheGuardSaysNoRollDiceShopAndEndTurnDoNothing() {
    List<RollDiceInputData> rolls = new ArrayList<>();
    List<Window> shops = new ArrayList<>();
    int[] asked = {0};
    view.setRollDiceController(new RollDiceController(rolls::add));
    view.setResourceShopOpener(shops::add);
    view.setActionGuard(
        () -> {
          asked[0]++;
          return false;
        });

    find(view, "rollDice", JButton.class).doClick();
    find(view, "resourceShop", JButton.class).doClick();
    find(view, "endTurn", JButton.class).doClick();

    assertTrue(rolls.isEmpty());
    assertTrue(shops.isEmpty());
    assertTrue(endTurnClicks.isEmpty());
    assertEquals(3, asked[0]);
  }

  @Test
  void theGuardNeverStopsTheBuildButton() {
    List<Window> opened = new ArrayList<>();
    view.setBuildMenuOpener(opened::add);
    view.setActionGuard(() -> false);

    find(view, "build", JButton.class).doClick();

    assertEquals(1, opened.size(), "Build still opens and closes the menu");
    assertThrows(NullPointerException.class, () -> view.setActionGuard(null));
  }

  @Test
  void rollingShowsTheRolledDiceMenuAfterTheRoll() {
    List<String> order = new ArrayList<>();
    view.setRollDiceController(new RollDiceController(data -> order.add("rolled")));
    view.setRolledDiceOpener(window -> order.add("menu"));

    find(view, "rollDice", JButton.class).doClick();

    assertEquals(List.of("rolled", "menu"), order);
  }

  @Test
  void aRefusedRollDoesNotShowTheRolledDiceMenu() {
    List<Window> shown = new ArrayList<>();
    view.setRollDiceController(new RollDiceController(data -> {}));
    view.setRolledDiceOpener(shown::add);
    view.setActionGuard(() -> false);

    find(view, "rollDice", JButton.class).doClick();

    assertTrue(shown.isEmpty());
    assertThrows(NullPointerException.class, () -> view.setRolledDiceOpener(null));
  }

  @Test
  void duringTheStartingPlacementsTheButtonsDoNothingAndSayWhy() {
    List<RollDiceInputData> rolls = new ArrayList<>();
    List<Window> opened = new ArrayList<>();
    view.setRollDiceController(new RollDiceController(rolls::add));
    view.setRolledDiceOpener(opened::add);
    view.setBuildMenuOpener(opened::add);
    view.setResourceShopOpener(opened::add);
    viewModel.startGame("Ann", "Place a settlement");

    for (String button : List.of("rollDice", "build", "resourceShop", "endTurn")) {
      viewModel.setError("");
      find(view, button, JButton.class).doClick();
      flush();
      assertEquals(
          "Finish placing the starting settlements and roads first.", text("gameError"), button);
    }

    assertTrue(rolls.isEmpty());
    assertTrue(opened.isEmpty(), "no menu opens");
    assertTrue(endTurnClicks.isEmpty());
  }

  @Test
  void afterTheStartingPlacementsTheButtonsWorkAgain() {
    List<Window> opened = new ArrayList<>();
    view.setBuildMenuOpener(opened::add);
    viewModel.startGame("Ann", "Place a settlement");

    viewModel.setPlacingStartingPieces(false);
    find(view, "build", JButton.class).doClick();
    find(view, "endTurn", JButton.class).doClick();

    assertEquals(1, opened.size());
    assertEquals(1, endTurnClicks.size());
  }

  @Test
  void rollDiceButtonCallsTheController() {
    List<RollDiceInputData> rollClicks = new ArrayList<>();
    view.setRollDiceController(new RollDiceController(rollClicks::add));

    find(view, "rollDice", JButton.class).doClick();
    find(view, "rollDice", JButton.class).doClick();

    assertEquals(2, rollClicks.size());
    assertEquals(0, endTurnClicks.size());
  }

  @Test
  void rollDiceButtonDoesNothingWithoutController() {
    assertDoesNotThrow(() -> find(view, "rollDice", JButton.class).doClick());
  }

  @Test
  void rollDiceControllerCannotBeNull() {
    assertThrows(NullPointerException.class, () -> view.setRollDiceController(null));
  }

  @Test
  void resourceShopButtonDoesNothingWithoutOpener() {
    assertDoesNotThrow(() -> find(view, "resourceShop", JButton.class).doClick());
  }

  @Test
  void resourceShopButtonOpensTheShopEachTime() {
    List<Window> opened = new ArrayList<>();
    view.setResourceShopOpener(opened::add);

    find(view, "resourceShop", JButton.class).doClick();
    find(view, "resourceShop", JButton.class).doClick();

    assertEquals(2, opened.size());
    assertNull(opened.get(0), "the view is not inside a window in this test");
  }

  @Test
  void resourceShopOpenerCannotBeNull() {
    assertThrows(NullPointerException.class, () -> view.setResourceShopOpener(null));
  }

  @Test
  void updatesFromBackgroundThreadAreShown() throws InterruptedException {
    Thread worker = new Thread(() -> viewModel.setTurn("Cat", "Roll the dice"));
    worker.start();
    worker.join();
    flush();
    assertEquals("Current turn: Cat", text("turn"));
  }

  @Test
  void resettingClearsTheScreen() {
    viewModel.startGame("Ann", "Roll the dice");
    viewModel.setMessage("m");
    viewModel.setError("e");
    viewModel.reset();
    flush();
    for (String name :
        List.of("turn", "instruction", "message", "gameError")) {
      assertEquals(" ", text(name), name);
    }
  }

  @Test
  void theBoardViewReplacesThePlaceholder() {
    JPanel board = new JPanel();
    board.setName("fakeBoard");
    view.setBoardComponent(board);

    assertNotNull(find(view, "fakeBoard", JPanel.class));
    assertNull(find(view, "boardPlaceholder", JLabel.class));
    assertThrows(NullPointerException.class, () -> view.setBoardComponent(null));
  }

  @Test
  void constructorRejectsNulls() {
    EndTurnController controller = new EndTurnController(endTurnClicks::add);
    assertThrows(NullPointerException.class, () -> new GameView(null, controller));
    assertThrows(NullPointerException.class, () -> new GameView(viewModel, null));
  }

  @Test
  void theGameStatusPanelSizesItselfForLongNames() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          GameView gameView =
              new GameView(
                  viewModel, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());
          GameStatusViewModel status = new GameStatusViewModel();
          GameStatusPanel statusPanel =
              new GameStatusPanel(status, new StartMenuViewModel(List.of("Toronto")));
          gameView.setGameStatusPanel(statusPanel);

          assertFalse(statusPanel.isPreferredSizeSet());

          status.setStatus(
              List.of(
                  new GameStatusViewModel.PlayerStatus("WWWWWWWWWWWWWWWWWWWW", 0, Map.of()),
                  new GameStatusViewModel.PlayerStatus("Bob", 0, Map.of())),
              "Bob",
              "",
              "");
          gameView.setSize(1200, 860);
          gameView.doLayout();

          JPanel sidePanel =
              (JPanel) ((BorderLayout) gameView.getLayout()).getLayoutComponent(BorderLayout.EAST);
          assertTrue(sidePanel.getWidth() > GameStatusPanel.DEFAULT_WIDTH);
          assertEquals(statusPanel.getPreferredSize().width, sidePanel.getWidth());
        });
  }

  @Test
  void longestRoadAppearsAboveGameStatus() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          GameView gameView =
              new GameView(
                  viewModel, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());

          JPanel statusPanel = new JPanel();
          gameView.setGameStatusPanel(statusPanel);

          gameView.setSize(1000, 860);
          gameView.doLayout();

          BorderLayout layout = (BorderLayout) gameView.getLayout();

          JPanel sidePanel =
              assertInstanceOf(JPanel.class, layout.getLayoutComponent(BorderLayout.EAST));

          sidePanel.doLayout();

          BorderLayout sideLayout = (BorderLayout) sidePanel.getLayout();

          LongestRoadPanel longestRoadPanel =
              assertInstanceOf(
                  LongestRoadPanel.class, sideLayout.getLayoutComponent(BorderLayout.NORTH));

          assertSame(statusPanel, sideLayout.getLayoutComponent(BorderLayout.CENTER));

          assertSame(sidePanel, longestRoadPanel.getParent());
          assertSame(sidePanel, statusPanel.getParent());

          assertEquals(2, sidePanel.getComponentCount());
          assertEquals(320, longestRoadPanel.getWidth());
          assertEquals(150, longestRoadPanel.getHeight());
          assertEquals(longestRoadPanel.getWidth(), statusPanel.getWidth());

          assertTrue(statusPanel.getHeight() > 0);
          assertTrue(longestRoadPanel.getY() + longestRoadPanel.getHeight() <= statusPanel.getY());
        });
  }

  @Test
  void replacingGameStatusPreservesLongestRoad() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          GameView gameView =
              new GameView(
                  viewModel, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());

          JPanel firstStatusPanel = new JPanel();
          JPanel secondStatusPanel = new JPanel();

          gameView.setGameStatusPanel(firstStatusPanel);
          gameView.setGameStatusPanel(secondStatusPanel);

          BorderLayout layout = (BorderLayout) gameView.getLayout();

          JPanel sidePanel =
              assertInstanceOf(JPanel.class, layout.getLayoutComponent(BorderLayout.EAST));

          BorderLayout sideLayout = (BorderLayout) sidePanel.getLayout();

          assertInstanceOf(
              LongestRoadPanel.class, sideLayout.getLayoutComponent(BorderLayout.NORTH));

          assertSame(secondStatusPanel, sideLayout.getLayoutComponent(BorderLayout.CENTER));

          assertNull(firstStatusPanel.getParent());
          assertEquals(2, sidePanel.getComponentCount());
        });
  }

  @Test
  void longestRoadIsEmbeddedInsideGameStatus() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          LongestRoadViewModel longestRoadViewModel = new LongestRoadViewModel();

          GameView gameView =
              new GameView(
                  viewModel, new EndTurnController(endTurnClicks::add), longestRoadViewModel);

          LongestRoadPanel originalPanel =
              find(gameView, "longest-road-panel", LongestRoadPanel.class);

          assertNotNull(originalPanel);

          GameStatusPanel statusPanel =
              new GameStatusPanel(
                  new GameStatusViewModel(), new StartMenuViewModel(List.of("Toronto")));

          gameView.setGameStatusPanel(statusPanel);

          BorderLayout layout = (BorderLayout) gameView.getLayout();

          JPanel sidePanel =
              assertInstanceOf(JPanel.class, layout.getLayoutComponent(BorderLayout.EAST));

          BorderLayout sideLayout = (BorderLayout) sidePanel.getLayout();

          assertSame(statusPanel, sideLayout.getLayoutComponent(BorderLayout.CENTER));

          assertNull(sideLayout.getLayoutComponent(BorderLayout.NORTH));
          assertEquals(1, sidePanel.getComponentCount());

          LongestRoadPanel embeddedPanel =
              find(statusPanel, "longest-road-panel", LongestRoadPanel.class);

          assertNotNull(embeddedPanel);
          assertSame(originalPanel, embeddedPanel);
          assertTrue(SwingUtilities.isDescendingFrom(embeddedPanel, statusPanel));

          JPanel overviewCards = assertInstanceOf(JPanel.class, embeddedPanel.getParent());

          BorderLayout cardsLayout =
              assertInstanceOf(BorderLayout.class, overviewCards.getLayout());

          assertNotNull(cardsLayout.getLayoutComponent(BorderLayout.NORTH));
          assertSame(embeddedPanel, cardsLayout.getLayoutComponent(BorderLayout.CENTER));

          JPanel overviewPanel = assertInstanceOf(JPanel.class, overviewCards.getParent());

          BorderLayout overviewLayout =
              assertInstanceOf(BorderLayout.class, overviewPanel.getLayout());

          assertSame(overviewCards, overviewLayout.getLayoutComponent(BorderLayout.CENTER));

          JLabel playersLabel =
              assertInstanceOf(JLabel.class, overviewLayout.getLayoutComponent(BorderLayout.SOUTH));

          assertEquals("Players", playersLabel.getText());

          longestRoadViewModel.updateState("Alice", 6);

          assertEquals("Alice", find(embeddedPanel, "longest-road-holder", JLabel.class).getText());

          assertEquals("6", find(embeddedPanel, "longest-road-length", JLabel.class).getText());

          assertEquals("+2 VP", find(embeddedPanel, "longest-road-bonus", JLabel.class).getText());
        });
  }
}
