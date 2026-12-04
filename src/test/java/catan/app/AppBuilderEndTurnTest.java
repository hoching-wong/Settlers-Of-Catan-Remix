package catan.app;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;

import catan.entity.Game;
import catan.entity.GamePhase;
import catan.entity.Player;
import catan.entity.ResourceType;
import catan.entity.Vertex;
import catan.framework.persistence.InMemoryGameRepository;
import catan.framework.ui.swing.GameSetupPanel;
import catan.framework.ui.swing.ScreenSwitcher;
import catan.usecase.port.FakeWinRecordRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** End Turn in the real application. The Yes/No question is answered here, so no window opens. */
class AppBuilderEndTurnTest {
  private final InMemoryGameRepository repository = new InMemoryGameRepository();
  private final AppBuilder builder =
      new AppBuilder(
          new Random(5), city -> 0, repository, new FakeWinRecordRepository(), Runnable::run);
  private final List<String> questions = new ArrayList<>();
  private boolean answerYes;
  private GameSetupPanel setup;
  private ScreenSwitcher app;

  @BeforeEach
  void playUntilAnnHasRolled() {
    builder.setGameSetupOpener((window, panel) -> setup = panel);
    builder.setEndTurnConfirm(
        (window, question) -> {
          questions.add(question);
          return answerYes;
        });
    app = builder.buildScreens();

    find(app, "play", JButton.class).doClick();
    find(setup, "playerCount", JComboBox.class).setSelectedItem(2);
    find(setup, "name1", JTextField.class).setText("Ann");
    find(setup, "name2", JTextField.class).setText("Bob");
    find(setup, "city", JComboBox.class).setSelectedItem("Toronto");
    find(setup, "start", JButton.class).doClick();
    flush();

    Game game = repository.get();
    while (game.getPhase() == GamePhase.SETUP) {
      Player player = game.getCurrentPlayer();
      Vertex spot =
          game.getBoard().getVertices().stream()
              .filter(v -> game.getBoard().isValidSettlementLocation(v, player, true))
              .findFirst()
              .orElseThrow();
      builder.getPlaceInitialController().place(spot.getId());
      builder.getPlaceInitialController().place(spot.getAdjacentEdges().get(0).getId());
    }
    game.markRolled();
  }

  private void giveAnnOnly(ResourceType... resources) {
    Player ann = repository.get().getPlayers().get(0);
    for (ResourceType type : ResourceType.values()) {
      ann.getResources().removeResource(type, ann.getResources().getResourceCount(type));
    }
    for (ResourceType type : resources) {
      ann.getResources().addResource(type, 1);
    }
  }

  private void pressEndTurn() {
    find(app, "endTurn", JButton.class).doClick();
    flush();
  }

  private String turn() {
    return find(app, "turn", JLabel.class).getText();
  }

  @Test
  void asksFirstWhileThePlayerCanStillBuild() {
    giveAnnOnly(ResourceType.LUMBER, ResourceType.BRICK);

    answerYes = false;
    pressEndTurn();
    assertEquals(List.of("You can still build. End your turn anyway?"), questions);
    assertEquals("Current turn: Ann", turn());

    answerYes = true;
    pressEndTurn();
    assertEquals(2, questions.size());
    assertEquals("Current turn: Bob", turn());
  }

  @Test
  void endsStraightAwayWhenNothingCanBeBuilt() {
    giveAnnOnly(ResourceType.WOOL);
    pressEndTurn();
    assertEquals(List.of(), questions);
    assertEquals("Current turn: Bob", turn());
  }
}
