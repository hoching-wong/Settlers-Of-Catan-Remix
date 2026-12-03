package catan.app;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import catan.entity.City;
import catan.entity.Edge;
import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.Player;
import catan.entity.Vertex;
import catan.framework.persistence.InMemoryGameRepository;
import catan.framework.ui.swing.BackgroundPanel;
import catan.framework.ui.swing.CornerOverlayLayout;
import catan.framework.ui.swing.GameSetupPanel;
import catan.framework.ui.swing.QuitBar;
import catan.framework.ui.swing.ScreenSwitcher;
import catan.usecase.port.FakeWinRecordRepository;
import catan.usecase.restartgame.GameResult;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/**
 * The Quit bar and the window's X button in the real application. Quitting and the Yes/No question
 * are replaced, so nothing closes the test run and no dialog opens.
 */
class AppBuilderQuitTest {
  private final InMemoryGameRepository repository = new InMemoryGameRepository();
  private final AppBuilder builder =
      new AppBuilder(
          new Random(5), city -> 0, repository, new FakeWinRecordRepository(), Runnable::run);
  private int quits;
  private int questions;
  private boolean answerYes;

  /** The game setup form, handed over by the Play button instead of opening in a window. */
  private GameSetupPanel setup;

  {
    builder.setQuitConfirm(
        window -> {
          questions++;
          return answerYes;
        });
    builder.setGameSetupOpener((window, panel) -> setup = panel);
  }

  // ---- helpers ----

  private void startGame(Container root) {
    find(root, "play", JButton.class).doClick();
    find(setup, "playerCount", JComboBox.class).setSelectedItem(2);
    find(setup, "name1", JTextField.class).setText("Ann");
    find(setup, "name2", JTextField.class).setText("Bob");
    find(setup, "city", JComboBox.class).setSelectedItem("Toronto");
    find(setup, "start", JButton.class).doClick();
    flush();
  }

  /** Places every setup settlement and road through the app's own controller. */
  private void finishSetup() {
    Game game = repository.get();
    while (game.getPhase() == GamePhase.SETUP) {
      Player p = game.getCurrentPlayer();
      Vertex spot =
          game.getBoard().getVertices().stream()
              .filter(v -> game.getBoard().isValidSettlementLocation(v, p, true))
              .findFirst()
              .orElseThrow();
      builder.getPlaceInitialController().place(spot.getId());
      Edge road =
          game.getLastPlacedSettlement().getAdjacentEdges().stream()
              .filter(e -> !e.isOccupied())
              .findFirst()
              .orElseThrow();
      builder.getPlaceInitialController().place(road.getId());
    }
  }

  /** Gives the current player enough cities to win and shows the victory screen. */
  private void winTheGame() {
    Game game = repository.get();
    Player winner = game.getCurrentPlayer();
    for (int i = 0; i < 4; i++) {
      winner.addBuilding(new City(winner, new Vertex(4000 + i)));
    }
    assertTrue(game.checkVictory());
    builder.getGameOverPresenter().presentGameOver(GameResult.from(game));
    flush();
  }

  // ---- the Quit bar ----

  @Test
  void theQuitBarSitsInTheCornerOverTheScreens() {
    JComponent content = builder.buildContent(() -> quits++);
    CornerOverlayLayout layout = assertInstanceOf(CornerOverlayLayout.class, content.getLayout());

    assertEquals(QuitBar.class, layout.getLayoutComponent(CornerOverlayLayout.CORNER).getClass());
    assertEquals(
        ScreenSwitcher.class, layout.getLayoutComponent(CornerOverlayLayout.FILL).getClass());
  }

  @Test
  void theScreensUseTheWholeWindowAndQuitIsInTheTopRightCorner() {
    JComponent content = builder.buildContent(() -> quits++);
    content.setSize(1100, 760);
    content.doLayout();
    CornerOverlayLayout layout = (CornerOverlayLayout) content.getLayout();
    Component screens = layout.getLayoutComponent(CornerOverlayLayout.FILL);
    Component quitBar = layout.getLayoutComponent(CornerOverlayLayout.CORNER);

    assertEquals(new Rectangle(0, 0, 1100, 760), screens.getBounds());
    assertEquals(0, quitBar.getY());
    assertEquals(1100, quitBar.getX() + quitBar.getWidth());
    assertSame(quitBar, content.getComponent(0), "drawn on top of the screens");
  }

  @Test
  void theStartMenuPhotoFillsTheWindowBehindTheQuitBar() {
    JComponent content = builder.buildContent(() -> quits++);
    BackgroundPanel background = assertInstanceOf(BackgroundPanel.class, content);
    CornerOverlayLayout layout = (CornerOverlayLayout) content.getLayout();

    assertTrue(background.isShowingImage());
    assertFalse(layout.getLayoutComponent(CornerOverlayLayout.CORNER).isOpaque(), "the Quit bar");
    assertFalse(layout.getLayoutComponent(CornerOverlayLayout.FILL).isOpaque(), "the screens");
    assertTrue(find(content, "backgroundCredit", JPanel.class).isVisible());
  }

  @Test
  void thePhotoIsOnlyBehindTheStartMenu() {
    JComponent content = builder.buildContent(() -> quits++);

    startGame(content);

    assertFalse(((BackgroundPanel) content).isShowingImage());
  }

  @Test
  void theStartMenuPhotoFillsTheWindowBehindTheQuitBar() {
    JComponent content = builder.buildContent(() -> quits++);
    BackgroundPanel background = assertInstanceOf(BackgroundPanel.class, content);
    BorderLayout layout = (BorderLayout) content.getLayout();

    assertTrue(background.isShowingImage());
    assertFalse(layout.getLayoutComponent(BorderLayout.NORTH).isOpaque(), "the Quit bar");
    assertFalse(layout.getLayoutComponent(BorderLayout.CENTER).isOpaque(), "the screens");
    assertTrue(find(content, "backgroundCredit", JPanel.class).isVisible());
  }

  @Test
  void thePhotoIsOnlyBehindTheStartMenu() {
    JComponent content = builder.buildContent(() -> quits++);

    startGame(content);

    assertFalse(((BackgroundPanel) content).isShowingImage());
  }

  @Test
  void quitWorksOnEveryScreenAndOnlyAsksDuringGame() {
    JComponent content = builder.buildContent(() -> quits++);
    JButton quit = find(content, "quit", JButton.class);
    assertNotNull(quit);

    // start menu: quits straight away
    quit.doClick();
    assertEquals(1, quits);
    assertEquals(0, questions);

    // game screen: asks, and No keeps the game going
    startGame(content);
    assertSame(quit, find(content, "quit", JButton.class), "the same bar stays on screen");
    answerYes = false;
    quit.doClick();
    assertEquals(1, questions);
    assertEquals(1, quits);
    assertEquals(GamePhase.SETUP, repository.get().getPhase(), "the game is untouched");

    // victory screen: quits straight away
    finishSetup();
    winTheGame();
    quit.doClick();
    assertEquals(2, quits);
    assertEquals(1, questions);

    // back on the start menu: still there and still quits straight away
    find(content, "backToMenu", JButton.class).doClick();
    flush();
    assertSame(quit, find(content, "quit", JButton.class));
    quit.doClick();
    assertEquals(3, quits);
    assertEquals(1, questions);
  }

  // ---- the window's X button ----

  @Test
  void closingTheWindowOnTheStartMenuQuitsWithoutAsking() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    List<JFrame> frames = new ArrayList<>();
    SwingUtilities.invokeAndWait(() -> frames.add(builder.buildWindow(() -> quits++)));
    JFrame frame = frames.get(0);

    SwingUtilities.invokeAndWait(
        () -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));

    assertEquals(1, quits);
    assertEquals(0, questions);
    assertFalse(frame.isDisplayable(), "the window is closed");
  }

  @Test
  void closingTheWindowDuringGameAsksFirst() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    List<JFrame> frames = new ArrayList<>();
    SwingUtilities.invokeAndWait(() -> frames.add(builder.buildWindow(() -> quits++)));
    JFrame frame = frames.get(0);
    startGame(frame.getContentPane());

    answerYes = false;
    SwingUtilities.invokeAndWait(
        () -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));
    assertEquals(1, questions);
    assertEquals(0, quits);
    assertTrue(frame.isDisplayable(), "No keeps the window open");

    answerYes = true;
    SwingUtilities.invokeAndWait(
        () -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));
    assertEquals(2, questions);
    assertEquals(1, quits);
    assertFalse(frame.isDisplayable());
  }
}
