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
import catan.interfaceadapter.viewmodel.ActionPart;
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
    viewModel.startGame("Ann", "Place your settlement");
    flush();
    assertEquals("Current turn: Ann", text("turn"));
    assertEquals("Place your settlement", text("instruction"));
  }

  @Test
  void thePlayersAndWeatherAreNotRepeatedAboveTheBoard() {
    viewModel.startGame("Ann", "Place your settlement");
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

  /**
   * Lays the view out again from scratch, as the screen would after an update. Off screen, Swing
   * does not do this by itself, so every panel is told its size may have changed first.
   */
  private static void settle(Container container) {
    for (int i = 0; i < 3; i++) {
      flush();
      forgetSizes(container);
      layOut(container);
    }
  }

  private static void forgetSizes(Container container) {
    container.invalidate();
    for (Component child : container.getComponents()) {
      if (child instanceof Container inner) {
        forgetSizes(inner);
      }
    }
  }

  /** The words of a header line after its bold heading. */
  private static String afterHeading(Container line) {
    StringBuilder text = new StringBuilder();
    for (int i = 1; i < line.getComponentCount(); i++) {
      text.append(((JLabel) line.getComponent(i)).getText());
    }
    return text.toString();
  }

  private static Rectangle boundsIn(Component part, Container root) {
    return SwingUtilities.convertRectangle(part.getParent(), part.getBounds(), root);
  }

  @Test
  void theHeaderHasTheTurnTheNextActionsAndThePreviousActionInThatOrder() {
    viewModel.startGame("Ann", "Roll Dice");
    viewModel.setPreviousAction(List.of(ActionPart.words("Bob ended their turn.")));
    flush();
    view.setSize(1100, 760);
    layOut(view);

    Container turn = find(view, "turnLine", Container.class);
    Container next = find(view, "nextActions", Container.class);
    Container previous = find(view, "previousAction", Container.class);

    assertEquals("Current turn: Ann", text("turn"));
    assertEquals("Next possible actions: ", ((JLabel) next.getComponent(0)).getText());
    assertEquals("Roll Dice", afterHeading(next));
    assertEquals("Previous action: ", ((JLabel) previous.getComponent(0)).getText());
    assertEquals("Bob ended their turn.", afterHeading(previous));
    assertTrue(turn.getY() < next.getY());
    assertTrue(next.getY() < previous.getY());
  }

  @Test
  void theHeadingsAreBoldAndTheirWordsAreNot() {
    Container next = find(view, "nextActions", Container.class);

    assertTrue(next.getComponent(0).getFont().isBold());
    assertFalse(find(view, "instruction", JLabel.class).getFont().isBold());
  }

  @Test
  void eachResourceInThePreviousActionHasItsSymbol() {
    viewModel.setPreviousAction(
        List.of(
            ActionPart.words("Ann traded "),
            ActionPart.resource("4 Ore", "ORE"),
            ActionPart.words(" for "),
            ActionPart.resource("1 Wool", "WOOL"),
            ActionPart.words(".")));
    flush();

    Container previous = find(view, "previousAction", Container.class);
    assertEquals("Ann traded 4 Ore for 1 Wool.", afterHeading(previous));
    List<String> withSymbols = new ArrayList<>();
    for (int i = 1; i < previous.getComponentCount(); i++) {
      JLabel part = (JLabel) previous.getComponent(i);
      if (part.getIcon() != null) {
        assertInstanceOf(ResourceIcon.class, part.getIcon());
        withSymbols.add(part.getText().trim());
      }
    }
    assertEquals(List.of("4 Ore", "1 Wool"), withSymbols, "plain words have no symbol");
  }

  @Test
  void eachPreviousActionReplacesTheLastOne() {
    viewModel.setPreviousAction(
        List.of(ActionPart.words("Ann rolled a 6."), ActionPart.words(" x")));
    viewModel.setPreviousAction(List.of(ActionPart.words("Ann ended their turn.")));
    flush();

    assertEquals(
        "Ann ended their turn.", afterHeading(find(view, "previousAction", Container.class)));
  }

  @Test
  void aTwentyLetterNameShrinksTheHeaderInsteadOfReachingTheGameOverview() {
    GameView gameView =
        new GameView(
            viewModel, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());
    gameView.setGameStatusPanel(new JPanel());
    String name = "W".repeat(20);
    viewModel.startGame(name, "Build, Trade, End Turn");
    viewModel.setPreviousAction(
        List.of(
            ActionPart.words(name + " rolled an 8."),
            ActionPart.words(" " + name + " got "),
            ActionPart.resource("2 Lumber", "LUMBER"),
            ActionPart.words(" "),
            ActionPart.resource("1 Ore", "ORE"),
            ActionPart.words(".")));
    flush();
    gameView.setSize(820, 760);
    layOut(gameView);
    layOut(gameView);

    Rectangle board = boundsIn(find(gameView, "boardColumn", JPanel.class), gameView);
    JLabel turn = find(gameView, "turn", JLabel.class);
    Rectangle turnArea = boundsIn(turn, gameView);
    Container previous = find(gameView, "previousAction", Container.class);

    assertTrue(turn.getFont().getSize2D() < 22f, "the name made the font smaller");
    assertTrue(
        turnArea.x + turnArea.width <= board.x + board.width,
        "the turn stops where the board column does, before the game overview");
    for (Component part : previous.getComponents()) {
      Rectangle area = boundsIn(part, gameView);
      assertTrue(area.x + area.width <= board.x + board.width, ((JLabel) part).getText());
    }
  }

  @Test
  void aLongPreviousActionWrapsBetweenWordsAtFullSize() {
    GameView gameView =
        new GameView(
            viewModel, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());
    gameView.setGameStatusPanel(new JPanel());
    viewModel.startGame("Ann", "Build, Trade, End Turn");
    viewModel.setPreviousAction(
        List.of(
            ActionPart.words("Ann rolled an 8. Bob got "),
            ActionPart.resource("2 Lumber", "LUMBER"),
            ActionPart.words(" "),
            ActionPart.resource("1 Ore", "ORE"),
            ActionPart.words(", Cat got "),
            ActionPart.resource("1 Grain", "GRAIN"),
            ActionPart.words(", Dan got "),
            ActionPart.resource("3 Wool", "WOOL"),
            ActionPart.words(".")));
    flush();
    gameView.setSize(760, 760);
    layOut(gameView);
    layOut(gameView);

    Container previous = find(gameView, "previousAction", Container.class);
    Rectangle board = boundsIn(find(gameView, "boardColumn", JPanel.class), gameView);
    int firstRow = previous.getComponent(0).getY();
    boolean wrapped = false;
    for (Component part : previous.getComponents()) {
      assertEquals(GameView.LINE_SIZE, part.getFont().getSize2D(), ((JLabel) part).getText());
      Rectangle area = boundsIn(part, gameView);
      assertTrue(area.x + area.width <= board.x + board.width, ((JLabel) part).getText());
      wrapped |= part.getY() > firstRow;
      assertFalse(((JLabel) part).getText().startsWith(" "), "no row starts with a space");
    }
    assertTrue(wrapped);
  }

  @Test
  void whoGotWhatGoesOnTheLineUnderTheRoll() {
    viewModel.setPreviousAction(
        List.of(
            ActionPart.words("Ann rolled an 8."),
            ActionPart.lineBreak(),
            ActionPart.words("Bob got "),
            ActionPart.resource("2 Lumber", "LUMBER"),
            ActionPart.words(".")));
    flush();
    view.setSize(1100, 760);
    layOut(view);
    layOut(view);

    Container previous = find(view, "previousAction", Container.class);
    assertEquals("Ann rolled an 8.Bob got 2 Lumber.", afterHeading(previous));
    int rollRow = previous.getComponent(1).getY();
    Component bob = previous.getComponent(5);
    assertEquals("Bob ", ((JLabel) bob).getText());
    assertTrue(bob.getY() > rollRow, "on the next line");
    assertEquals(0, bob.getX(), "at the start of the line");
  }

  @Test
  void theNextAndPreviousActionsAreSmallerThanTheTurn() {
    assertTrue(GameView.LINE_SIZE < 16f);
    assertEquals(
        GameView.LINE_SIZE, find(view, "instruction", JLabel.class).getFont().getSize2D());
    assertEquals(22f, find(view, "turn", JLabel.class).getFont().getSize2D());
  }

  @Test
  void theBoardDoesNotMoveWhenTheHeaderSaysMore() {
    GameView gameView =
        new GameView(
            viewModel, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());
    gameView.setGameStatusPanel(new JPanel());
    gameView.setSize(820, 760);
    viewModel.startGame("Ann", "Place your settlement");
    settle(gameView);
    JPanel board = find(gameView, "boardColumn", JPanel.class);
    Rectangle before = board.getBounds();

    String name = "W".repeat(20);
    viewModel.setTurn(name, "Place your road");
    viewModel.setPreviousAction(
        List.of(
            ActionPart.words(name + " placed a settlement."),
            ActionPart.lineBreak(),
            ActionPart.words(name + " got "),
            ActionPart.resource("1 Lumber", "LUMBER"),
            ActionPart.words(" "),
            ActionPart.resource("2 Grain", "GRAIN"),
            ActionPart.words(" "),
            ActionPart.resource("1 Ore", "ORE"),
            ActionPart.words(".")));
    settle(gameView);

    assertEquals(before, board.getBounds());
  }

  @Test
  void theLongestRollFitsAtFullSizeWithoutMovingTheBoard() {
    for (int width : new int[] {1100, 820}) {
      GameViewModel model = new GameViewModel();
      GameView gameView =
          new GameView(
              model, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());
      gameView.setGameStatusPanel(new JPanel());
      gameView.setSize(width, 760);
      String name = "m".repeat(19) + "x";
      model.startGame(name, "Roll Dice");
      settle(gameView);
      Rectangle before = find(gameView, "boardColumn", JPanel.class).getBounds();

      List<ActionPart> roll = new ArrayList<>();
      roll.add(ActionPart.words(name + " rolled an 11."));
      roll.add(ActionPart.lineBreak());
      for (int player = 0; player < 4; player++) {
        roll.add(ActionPart.words((player == 0 ? "" : ", ") + name + " got "));
        roll.add(ActionPart.resource("8 Lumber", "LUMBER"));
        roll.add(ActionPart.words(" "));
        roll.add(ActionPart.resource("8 Grain", "GRAIN"));
      }
      roll.add(ActionPart.words("."));
      model.setPreviousAction(roll);
      settle(gameView);

      Container previous = find(gameView, "previousAction", Container.class);
      for (Component part : previous.getComponents()) {
        String text = ((JLabel) part).getText();
        assertEquals(GameView.LINE_SIZE, part.getFont().getSize2D(), width + ": " + text);
        assertTrue(
            part.getY() + part.getHeight() <= previous.getHeight(), width + ": " + text);
      }
      assertEquals(before, find(gameView, "boardColumn", JPanel.class).getBounds(), "at " + width);
    }
  }

  @Test
  void aShortNameKeepsTheFullSize() {
    GameView gameView =
        new GameView(
            viewModel, new EndTurnController(endTurnClicks::add), new LongestRoadViewModel());
    gameView.setGameStatusPanel(new JPanel());
    viewModel.startGame("Ann", "Place your settlement");
    flush();
    gameView.setSize(1100, 760);
    layOut(gameView);
    layOut(gameView);

    assertEquals(22f, find(gameView, "turn", JLabel.class).getFont().getSize2D());
  }

  @Test
  void theTurnChangesWhenTheViewModelChanges() {
    viewModel.startGame("Ann", "Roll Dice");
    viewModel.setTurn("Bob", "Roll Dice");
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
  void answeringYesToTheQuestionConfirmsTheEndOfTheTurn() {
    List<String> asked = new ArrayList<>();
    boolean[] answer = {false};
    view.setEndTurnConfirm(
        (window, question) -> {
          asked.add(question);
          return answer[0];
        });

    viewModel.askBeforeEndTurn("Sure?");
    flush();
    assertEquals(List.of("Sure?"), asked);
    assertTrue(endTurnClicks.isEmpty(), "No keeps the turn going");

    answer[0] = true;
    viewModel.askBeforeEndTurn("Sure?");
    flush();
    assertEquals(List.of(new EndTurnInputData(true)), endTurnClicks);
  }

  @Test
  void endTurnConfirmCannotBeNull() {
    assertThrows(NullPointerException.class, () -> view.setEndTurnConfirm(null));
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
    Thread worker = new Thread(() -> viewModel.setTurn("Cat", "Roll Dice"));
    worker.start();
    worker.join();
    flush();
    assertEquals("Current turn: Cat", text("turn"));
  }

  @Test
  void resettingClearsTheScreen() {
    viewModel.startGame("Ann", "Roll Dice");
    viewModel.setMessage("m");
    viewModel.setError("e");
    viewModel.setPreviousAction(List.of(ActionPart.words("Ann ended their turn.")));
    viewModel.reset();
    flush();
    assertEquals("", afterHeading(find(view, "previousAction", Container.class)));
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
