package app;

import dataaccess.persistence.InMemoryBoardRepository;
import dataaccess.persistence.InMemoryGameRepository;
import dataaccess.persistence.JsonFileWinRecordRepository;
import dataaccess.weather.OpenMeteoWeatherDataAccessObject;
import entity.BalancedLayoutStrategy;
import entity.CityLocation;
import interfaceadapter.controller.BuildController;
import interfaceadapter.controller.EndTurnController;
import interfaceadapter.controller.GenerateBoardController;
import interfaceadapter.controller.LeaderboardController;
import interfaceadapter.controller.PlaceInitialController;
import interfaceadapter.controller.ResourceShopController;
import interfaceadapter.controller.RestartGameController;
import interfaceadapter.controller.RollDiceController;
import interfaceadapter.controller.SelectStructureController;
import interfaceadapter.controller.StartGameController;
import interfaceadapter.controller.ViewGameStatusController;
import interfaceadapter.presenter.BuildPresenter;
import interfaceadapter.presenter.EndTurnPresenter;
import interfaceadapter.presenter.GameOverPresenter;
import interfaceadapter.presenter.GenerateBoardPresenter;
import interfaceadapter.presenter.LeaderboardPresenter;
import interfaceadapter.presenter.LongestRoadPresenter;
import interfaceadapter.presenter.PlaceInitialPresenter;
import interfaceadapter.presenter.RecordWinPresenter;
import interfaceadapter.presenter.ResourceShopPresenter;
import interfaceadapter.presenter.RestartGamePresenter;
import interfaceadapter.presenter.RollDicePresenter;
import interfaceadapter.presenter.SelectStructurePresenter;
import interfaceadapter.presenter.StartGamePresenter;
import interfaceadapter.presenter.ViewGameStatusPresenter;
import interfaceadapter.viewmodel.BoardViewModel;
import interfaceadapter.viewmodel.BuildMenuViewModel;
import interfaceadapter.viewmodel.GameOverViewModel;
import interfaceadapter.viewmodel.GameStatusViewModel;
import interfaceadapter.viewmodel.GameViewModel;
import interfaceadapter.viewmodel.LeaderboardViewModel;
import interfaceadapter.viewmodel.LongestRoadViewModel;
import interfaceadapter.viewmodel.ResourceShopViewModel;
import interfaceadapter.viewmodel.RolledDiceViewModel;
import interfaceadapter.viewmodel.StartMenuViewModel;
import interfaceadapter.viewmodel.ViewManagerModel;
import interfaceadapter.viewmodel.ViewManagerModel.Screen;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import usecase.build.BuildInteractor;
import usecase.endturn.EndTurnInteractor;
import usecase.generateboard.GenerateBoardInteractor;
import usecase.leaderboard.LeaderboardInteractor;
import usecase.longestroad.LongestRoadInputBoundary;
import usecase.longestroad.LongestRoadInteractor;
import usecase.placeinitial.PlaceInitialInteractor;
import usecase.port.BoardRepository;
import usecase.port.GameRepository;
import usecase.port.WinRecordRepository;
import usecase.recordwin.RecordWinInteractor;
import usecase.resourceshop.ResourceShopInteractor;
import usecase.restartgame.RestartGameInteractor;
import usecase.rolldice.RollDiceInteractor;
import usecase.selectstructure.SelectStructureInteractor;
import usecase.startgame.StartGameInteractor;
import usecase.viewgamestatus.ViewGameStatusInteractor;
import usecase.weather.WeatherDataAccessInterface;
import usecase.weather.WeatherInputBoundary;
import usecase.weather.WeatherInteractor;
import view.BackgroundPanel;
import view.BoardView;
import view.BuildMenuDialog;
import view.BuildMenuPanel;
import view.CornerOverlayLayout;
import view.GameOverView;
import view.GameSetupDialog;
import view.GameSetupPanel;
import view.GameStatusPanel;
import view.GameView;
import view.InitialPlacementClickListener;
import view.LeaderboardDialog;
import view.LeaderboardPanel;
import view.QuitBar;
import view.ResourceShopDialog;
import view.ResourceShopPanel;
import view.RolledDiceDialog;
import view.RolledDicePanel;
import view.ScreenSwitcher;
import view.StartMenuView;

/**
 * The only place where the concrete classes are created and connected to each other. Everything
 * else depends on interfaces.
 */
public class AppBuilder {
  /** The window's size when it opens: the board at a comfortable size beside the side panel. */
  static final Dimension WINDOW_SIZE = new Dimension(1100, 760);

  private final Random random;
  private final WeatherDataAccessInterface weatherDataAccessObject;
  private final GameRepository gameRepository;
  private final WinRecordRepository winRecordRepository;
  private final Executor backgroundExecutor;
  private final System.Logger logger = System.getLogger("catan");
  private BiConsumer<Window, LeaderboardPanel> leaderboardOpener =
      (window, panel) -> new LeaderboardDialog(window, panel).open();
  private BiConsumer<Window, ResourceShopPanel> resourceShopOpener =
      (window, panel) -> new ResourceShopDialog(window, panel).open();
  private BiConsumer<Window, BuildMenuPanel> buildMenuOpener = BuildMenuDialog::toggle;
  private BiConsumer<Window, RolledDicePanel> rolledDiceOpener = RolledDiceDialog::show;
  private BiConsumer<Window, GameSetupPanel> gameSetupOpener =
      (window, panel) -> new GameSetupDialog(window, panel).open();

  private GameView gameView;
  private StartMenuView startMenuView;
  private BoardViewModel boardViewModel;
  private PlaceInitialController placeInitialController;
  private GameOverPresenter gameOverPresenter;
  private ViewManagerModel viewManager;
  private Predicate<Window> quitConfirm;
  private QuitBar quitBar;
  private BiPredicate<Window, String> endTurnConfirm;

  /** Creates the application with the Open-Meteo weather service. */
  public AppBuilder() {
    this(
        new Random(),
        new OpenMeteoWeatherDataAccessObject(),
        new InMemoryGameRepository(),
        new JsonFileWinRecordRepository(Path.of("data", "game_stats.json")),
        daemonExecutor());
  }

  /**
   * Creates the application with configurable dependencies.
   *
   * @param random the random number generator
   * @param weatherDataAccessObject the weather data access object
   * @param gameRepository the game repository
   * @param winRecordRepository where the win records are kept
   * @param backgroundExecutor the background executor
   */
  public AppBuilder(
      Random random,
      WeatherDataAccessInterface weatherDataAccessObject,
      GameRepository gameRepository,
      WinRecordRepository winRecordRepository,
      Executor backgroundExecutor) {

    this.random = Objects.requireNonNull(random, "random");
    this.weatherDataAccessObject =
        Objects.requireNonNull(weatherDataAccessObject, "weatherDataAccessObject");
    this.gameRepository = Objects.requireNonNull(gameRepository, "gameRepository");
    this.winRecordRepository = Objects.requireNonNull(winRecordRepository, "winRecordRepository");
    this.backgroundExecutor = Objects.requireNonNull(backgroundExecutor, "backgroundExecutor");
  }

  /**
   * Changes how the leaderboard dialog is opened. Call it before {@link #buildScreens()}. Tests use
   * it because a modal dialog would wait for a player to close it.
   */
  void setLeaderboardOpener(BiConsumer<Window, LeaderboardPanel> opener) {
    this.leaderboardOpener = Objects.requireNonNull(opener, "opener");
  }

  /**
   * Changes how the game setup dialog that Play opens is shown. Call it before {@link
   * #buildScreens()}. Tests use it because a modal dialog would wait for a player to close it.
   *
   * @param opener the callback that displays the game setup form
   */
  void setGameSetupOpener(BiConsumer<Window, GameSetupPanel> opener) {
    this.gameSetupOpener = Objects.requireNonNull(opener, "opener");
  }

  /**
   * Changes how the resource shop dialog is opened. Call before building the screens.
   *
   * @param opener the callback that displays the resource shop
   */
  void setResourceShopOpener(BiConsumer<Window, ResourceShopPanel> opener) {
    this.resourceShopOpener = Objects.requireNonNull(opener, "opener");
  }

  /**
   * Changes how the Build menu is opened. Call before building the screens. Tests use it because a
   * modal dialog would wait for a player to close it.
   *
   * @param opener the callback that displays the Build menu
   */
  void setBuildMenuOpener(BiConsumer<Window, BuildMenuPanel> opener) {
    this.buildMenuOpener = Objects.requireNonNull(opener, "opener");
  }

  /**
   * Changes how the Rolled Dice menu is shown after a roll. Call before building the screens. Tests
   * use it so no window opens.
   *
   * @param opener the callback that displays the Rolled Dice menu
   */
  void setRolledDiceOpener(BiConsumer<Window, RolledDicePanel> opener) {
    this.rolledDiceOpener = Objects.requireNonNull(opener, "opener");
  }

  /**
   * Changes how the player is asked before ending a turn in which they can still build. Call before
   * building the screens. Tests use it because the real Yes/No dialog would wait for a player.
   *
   * @param confirm given the game window (or null) and the question, returns true to end the turn
   */
  void setEndTurnConfirm(BiPredicate<Window, String> confirm) {
    this.endTurnConfirm = Objects.requireNonNull(confirm, "confirm");
  }

  /**
   * Creates every screen and connects the components.
   *
   * @return the screen switcher
   */
  public ScreenSwitcher buildScreens() {
    final StartMenuViewModel startMenu =
        new StartMenuViewModel(
            CityLocation.defaults().stream().map(CityLocation::getName).toList());

    final GameViewModel game = new GameViewModel();
    final GameOverViewModel gameOver = new GameOverViewModel();
    viewManager = new ViewManagerModel();
    final LongestRoadViewModel longestRoadViewModel = new LongestRoadViewModel();
    boardViewModel = new BoardViewModel();
    BoardRepository boardRepository = new InMemoryBoardRepository();

    WeatherInputBoundary weatherInteractor = new WeatherInteractor(weatherDataAccessObject);

    // UC5: View Game Status.
    GameStatusViewModel statusViewModel = new GameStatusViewModel();

    ViewGameStatusPresenter statusPresenter = new ViewGameStatusPresenter(statusViewModel);

    ViewGameStatusController statusController =
        new ViewGameStatusController(new ViewGameStatusInteractor(gameRepository, statusPresenter));

    final GameStatusPanel statusPanel = new GameStatusPanel(statusViewModel, startMenu);

    // UC10: Resource Shop.
    ResourceShopViewModel resourceShopViewModel =
        new ResourceShopViewModel(
            ResourceShopInteractor.OFFERED_AMOUNT, ResourceShopInteractor.REQUESTED_AMOUNT);
    ResourceShopController resourceShopController =
        new ResourceShopController(
            new ResourceShopInteractor(
                gameRepository,
                new ResourceShopPresenter(resourceShopViewModel, statusController::execute, game)));
    final ResourceShopPanel resourceShopPanel =
        new ResourceShopPanel(resourceShopController, resourceShopViewModel, statusViewModel);

    // UC8: Start Game generates the board, and the game is then played on that same board.
    GenerateBoardController generateBoard =
        new GenerateBoardController(
            new GenerateBoardInteractor(
                gameRepository,
                boardRepository,
                new GenerateBoardPresenter(boardViewModel),
                new BalancedLayoutStrategy()));

    StartGameController startGame =
        new StartGameController(
            new StartGameInteractor(
                gameRepository,
                weatherInteractor,
                new StartGamePresenter(
                    startMenu,
                    game,
                    viewManager,
                    boardViewModel,
                    longestRoadViewModel,
                    statusController::execute),
                random,
                boardRepository));

    placeInitialController =
        new PlaceInitialController(
            new PlaceInitialInteractor(
                gameRepository,
                new PlaceInitialPresenter(game, boardViewModel, statusController::execute)));

    // UC1: the Build menu highlights where a structure can go, and a click there builds it.
    final BuildMenuViewModel buildMenuViewModel = new BuildMenuViewModel();
    final SelectStructureController selectStructure =
        new SelectStructureController(
            new SelectStructureInteractor(
                gameRepository, new SelectStructurePresenter(boardViewModel, buildMenuViewModel)));

    LongestRoadInputBoundary longestRoadInteractor = new LongestRoadInteractor();

    LongestRoadPresenter longestRoadPresenter = new LongestRoadPresenter(longestRoadViewModel);

    // The build that wins the game shows the victory screen, so this presenter is needed here.
    gameOverPresenter = new GameOverPresenter(gameOver, viewManager);

    final BuildController build =
        new BuildController(
            new BuildInteractor(
                gameRepository,
                new BuildPresenter(
                    boardViewModel,
                    longestRoadPresenter,
                    statusController::execute,
                    game,
                    buildMenuViewModel,
                    gameOverPresenter),
                longestRoadInteractor,
                new RecordWinInteractor(winRecordRepository, new RecordWinPresenter(logger))));

    // UC2: the Roll Dice button rolls for the current player and hands out the resources. The
    // Rolled Dice menu shows the roll until the turn ends.
    final RolledDiceViewModel rolledDiceViewModel = new RolledDiceViewModel();
    final RollDiceController rollDice =
        new RollDiceController(
            new RollDiceInteractor(
                gameRepository,
                new RollDicePresenter(game, statusController::execute, rolledDiceViewModel)));

    final EndTurnController endTurn =
        new EndTurnController(
            new EndTurnInteractor(
                gameRepository,
                new EndTurnPresenter(game, statusController::execute, rolledDiceViewModel)));

    final RestartGameController restartGame =
        new RestartGameController(
            new RestartGameInteractor(
                gameRepository, new RestartGamePresenter(startMenu, game, gameOver, viewManager)));

    // The first screen is the menu; Play opens the game setup form in its own window.
    GameSetupPanel setupPanel = new GameSetupPanel(startMenu, startGame, backgroundExecutor);
    setupPanel.setGenerateBoardController(generateBoard);
    startMenuView = new StartMenuView(setupPanel);
    startMenuView.setSetupOpener(window -> gameSetupOpener.accept(window, setupPanel));

    // US9: the leaderboard is loaded when its button is pressed, then shown in a dialog.
    LeaderboardViewModel leaderboardViewModel = new LeaderboardViewModel();
    LeaderboardPanel leaderboardPanel = new LeaderboardPanel(leaderboardViewModel);
    LeaderboardController leaderboard =
        new LeaderboardController(
            new LeaderboardInteractor(
                winRecordRepository, new LeaderboardPresenter(leaderboardViewModel, logger)));
    startMenuView.setLeaderboard(
        leaderboard, window -> leaderboardOpener.accept(window, leaderboardPanel));

    BoardView boardView = new BoardView(boardViewModel);
    boardView.setBuildController(build);
    final BuildMenuPanel buildMenuPanel =
        new BuildMenuPanel(selectStructure, buildMenuViewModel, boardView::cancelBuilding);
    boardView
        .getBoardPanel()
        .addClickListener(
            new InitialPlacementClickListener(boardViewModel, placeInitialController));

    gameView = new GameView(game, endTurn, longestRoadViewModel);
    if (endTurnConfirm != null) {
      gameView.setEndTurnConfirm(endTurnConfirm);
    }
    gameView.setRollDiceController(rollDice);
    gameView.setBoardComponent(boardView);
    gameView.setGameStatusPanel(statusPanel);
    gameView.setBuildMenuOpener(window -> buildMenuOpener.accept(window, buildMenuPanel));
    RolledDicePanel rolledDicePanel = new RolledDicePanel(rolledDiceViewModel, statusViewModel);
    gameView.setRolledDiceOpener(window -> rolledDiceOpener.accept(window, rolledDicePanel));
    // While a building is being placed, Roll Dice, Shop and End Turn are refused.
    gameView.setActionGuard(buildMenuPanel::allowOtherAction);
    // The Build and Rolled Dice menus do not block the game window, so they are closed when the
    // game ends, and the roll is cleared for the next game.
    viewManager.addPropertyChangeListener(event -> {
      if (viewManager.getActiveScreen() != Screen.GAME) {
        BuildMenuDialog.close(buildMenuPanel);
        RolledDiceDialog.close(rolledDicePanel);
        rolledDiceViewModel.clear();
      }
    });
    gameView.setResourceShopOpener(window -> resourceShopOpener.accept(window, resourceShopPanel));

    GameOverView gameOverView = new GameOverView(gameOver, restartGame);

    return new ScreenSwitcher(viewManager, startMenuView, gameView, gameOverView);
  }

  /**
   * Changes how the player is asked before quitting a game in progress. Call it before building the
   * screens. Tests use it because the real Yes/No dialog would wait for a player.
   *
   * @param confirm given the window (or null), returns true to quit
   */
  void setQuitConfirm(Predicate<Window> confirm) {
    this.quitConfirm = Objects.requireNonNull(confirm, "confirm");
  }

  /**
   * Builds the screens with a Quit button in the top right corner that stays on every screen. The
   * button sits over the screens, not above them, so each screen can use the whole window. The
   * start menu's photo fills the whole window behind the menu and the Quit button.
   *
   * @param quit what happens once the player has agreed to quit
   * @return the window's content
   */
  JComponent buildContent(Runnable quit) {
    final ScreenSwitcher screens = buildScreens();
    quitBar =
        quitConfirm == null
            ? new QuitBar(viewManager, quit)
            : new QuitBar(viewManager, quit, quitConfirm);

    BufferedImage photo = BackgroundPanel.loadImage(StartMenuView.BACKGROUND_IMAGE);
    if (photo != null) {
      startMenuView.showBackgroundCredit();
    }

    // See-through, so the photo shows behind them. The game screens paint their own background.
    quitBar.setOpaque(false);
    screens.setOpaque(false);

    JPanel content = new BackgroundPanel(viewManager, Screen.START_MENU, photo);
    content.setLayout(new CornerOverlayLayout());
    // The Quit bar is added first, so it is drawn over the screens and gets the clicks.
    content.add(quitBar, CornerOverlayLayout.CORNER);
    content.add(screens, CornerOverlayLayout.FILL);
    return content;
  }

  /**
   * Creates the application window. Closing it ends the program.
   *
   * @return the application frame
   */
  public JFrame buildWindow() {
    return buildWindow(() -> System.exit(0));
  }

  /**
   * Creates the application window. The Quit button and the window's X button both ask first during
   * a game; once the player agrees, the window closes and {@code exit} runs.
   *
   * @param exit what runs after the window is closed; the real app ends the program
   * @return the application frame
   */
  JFrame buildWindow(Runnable exit) {
    Objects.requireNonNull(exit, "exit");
    JFrame frame = new JFrame("Catan Remix");
    // The X button goes through the same check as the Quit button, so it must not close by itself.
    frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    frame.setContentPane(
        buildContent(() -> {
          frame.dispose();
          exit.run();
        }));
    frame.addWindowListener(quitBar.closeButtonListener());
    frame.setMinimumSize(new Dimension(720, 680));
    // Wide enough for the board next to a side panel that has grown for 20-character names.
    frame.setPreferredSize(WINDOW_SIZE);
    frame.pack();
    frame.setLocationRelativeTo(null);
    return frame;
  }

  /**
   * Returns the game view after the screens are built.
   *
   * @return the game view
   */
  public GameView getGameView() {
    return requireBuilt(gameView);
  }

  /** What presenters that change the board update so the board view redraws. */
  public BoardViewModel getBoardViewModel() {
    return requireBuilt(boardViewModel);
  }

  /** What the board view calls when a vertex or edge is clicked during setup. */
  public PlaceInitialController getPlaceInitialController() {
    return requireBuilt(placeInitialController);
  }

  /**
   * Returns the game over presenter.
   *
   * @return the game over presenter
   */
  public GameOverPresenter getGameOverPresenter() {
    return requireBuilt(gameOverPresenter);
  }

  /**
   * Ensures that a component has been initialized.
   *
   * @param part the component
   * @param <T> the component type
   * @return the initialized component
   */
  private static <T> T requireBuilt(T part) {
    if (part == null) {
      throw new IllegalStateException("Call buildScreens() first");
    }
    return part;
  }

  /**
   * Creates a single-threaded daemon executor.
   *
   * @return the executor service
   */
  private static ExecutorService daemonExecutor() {
    return Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, "start-game");
      thread.setDaemon(true);
      return thread;
    });
  }
}
