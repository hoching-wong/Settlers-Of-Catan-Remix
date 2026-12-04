package catan.app;

import catan.entity.BalancedLayoutStrategy;
import catan.entity.CityLocation;
import catan.framework.persistence.InMemoryBoardRepository;
import catan.framework.persistence.InMemoryGameRepository;
import catan.framework.persistence.JsonFileWinRecordRepository;
import catan.framework.ui.swing.BackgroundPanel;
import catan.framework.ui.swing.BoardView;
import catan.framework.ui.swing.BuildMenuDialog;
import catan.framework.ui.swing.BuildMenuPanel;
import catan.framework.ui.swing.CornerOverlayLayout;
import catan.framework.ui.swing.GameOverView;
import catan.framework.ui.swing.GameSetupDialog;
import catan.framework.ui.swing.GameSetupPanel;
import catan.framework.ui.swing.GameStatusPanel;
import catan.framework.ui.swing.GameView;
import catan.framework.ui.swing.InitialPlacementClickListener;
import catan.framework.ui.swing.LeaderboardDialog;
import catan.framework.ui.swing.LeaderboardPanel;
import catan.framework.ui.swing.QuitBar;
import catan.framework.ui.swing.ResourceShopDialog;
import catan.framework.ui.swing.ResourceShopPanel;
import catan.framework.ui.swing.RolledDiceDialog;
import catan.framework.ui.swing.RolledDicePanel;
import catan.framework.ui.swing.ScreenSwitcher;
import catan.framework.ui.swing.StartMenuView;
import catan.framework.weather.OpenMeteoWeatherDataAccessObject;
import catan.interfaceadapter.controller.BuildController;
import catan.interfaceadapter.controller.EndTurnController;
import catan.interfaceadapter.controller.GenerateBoardController;
import catan.interfaceadapter.controller.LeaderboardController;
import catan.interfaceadapter.controller.PlaceInitialController;
import catan.interfaceadapter.controller.ResourceShopController;
import catan.interfaceadapter.controller.RestartGameController;
import catan.interfaceadapter.controller.RollDiceController;
import catan.interfaceadapter.controller.SelectStructureController;
import catan.interfaceadapter.controller.StartGameController;
import catan.interfaceadapter.controller.ViewGameStatusController;
import catan.interfaceadapter.presenter.BuildPresenter;
import catan.interfaceadapter.presenter.EndTurnPresenter;
import catan.interfaceadapter.presenter.GameOverPresenter;
import catan.interfaceadapter.presenter.GenerateBoardPresenter;
import catan.interfaceadapter.presenter.LeaderboardPresenter;
import catan.interfaceadapter.presenter.LongestRoadPresenter;
import catan.interfaceadapter.presenter.PlaceInitialPresenter;
import catan.interfaceadapter.presenter.RecordWinPresenter;
import catan.interfaceadapter.presenter.ResourceShopPresenter;
import catan.interfaceadapter.presenter.RestartGamePresenter;
import catan.interfaceadapter.presenter.RollDicePresenter;
import catan.interfaceadapter.presenter.SelectStructurePresenter;
import catan.interfaceadapter.presenter.StartGamePresenter;
import catan.interfaceadapter.presenter.ViewGameStatusPresenter;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.BuildMenuViewModel;
import catan.interfaceadapter.viewmodel.GameOverViewModel;
import catan.interfaceadapter.viewmodel.GameStatusViewModel;
import catan.interfaceadapter.viewmodel.GameViewModel;
import catan.interfaceadapter.viewmodel.LeaderboardViewModel;
import catan.interfaceadapter.viewmodel.LongestRoadViewModel;
import catan.interfaceadapter.viewmodel.ResourceShopViewModel;
import catan.interfaceadapter.viewmodel.RolledDiceViewModel;
import catan.interfaceadapter.viewmodel.StartMenuViewModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel;
import catan.interfaceadapter.viewmodel.ViewManagerModel.Screen;
import catan.usecase.build.BuildInteractor;
import catan.usecase.endturn.EndTurnInteractor;
import catan.usecase.generateboard.GenerateBoardInteractor;
import catan.usecase.leaderboard.LeaderboardInteractor;
import catan.usecase.longestroad.LongestRoadInputBoundary;
import catan.usecase.longestroad.LongestRoadInteractor;
import catan.usecase.placeinitial.PlaceInitialInteractor;
import catan.usecase.port.BoardRepository;
import catan.usecase.port.GameRepository;
import catan.usecase.port.WinRecordRepository;
import catan.usecase.recordwin.RecordWinInteractor;
import catan.usecase.resourceshop.ResourceShopInteractor;
import catan.usecase.restartgame.RestartGameInteractor;
import catan.usecase.rolldice.RollDiceInteractor;
import catan.usecase.selectstructure.SelectStructureInteractor;
import catan.usecase.startgame.StartGameInteractor;
import catan.usecase.viewgamestatus.ViewGameStatusInteractor;
import catan.usecase.weather.WeatherDataAccessInterface;
import catan.usecase.weather.WeatherInputBoundary;
import catan.usecase.weather.WeatherInteractor;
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
                new ResourceShopPresenter(
                    resourceShopViewModel, statusController::execute, game)));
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
                gameRepository,
                new SelectStructurePresenter(boardViewModel, buildMenuViewModel)));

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
    viewManager.addPropertyChangeListener(
        event -> {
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
    ScreenSwitcher screens = buildScreens();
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
        buildContent(
            () -> {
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
    return Executors.newSingleThreadExecutor(
        task -> {
          Thread thread = new Thread(task, "start-game");
          thread.setDaemon(true);
          return thread;
        });
  }
}
