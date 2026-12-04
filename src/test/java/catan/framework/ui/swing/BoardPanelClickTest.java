package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.BoardFactory;
import catan.interfaceadapter.presenter.GenerateBoardPresenter;
import catan.interfaceadapter.viewmodel.BoardPoint;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.usecase.boardstate.BoardSnapshot;
import catan.usecase.generateboard.GenerateBoardOutputData;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Corners and edges can be clicked without aiming exactly, and with an unsteady hand. */
class BoardPanelClickTest {
  private static final int WIDTH = 800;
  private static final int HEIGHT = 700;
  private static final double CLOSE = 0.42;
  private static final int VERTEX_ID = 20;
  private static final int EDGE_ID = 30;

  private final BoardViewModel viewModel = new BoardViewModel();
  private final BoardPanel panel = new BoardPanel(viewModel);
  private final List<String> clicks = new ArrayList<>();

  @BeforeEach
  void showBoard() {
    new GenerateBoardPresenter(viewModel)
        .prepareSuccessView(
            new GenerateBoardOutputData(
                BoardSnapshot.of(BoardFactory.createStandardBoard(new Random(3)), List.of())));
    panel.setSize(WIDTH, HEIGHT);
    panel.addClickListener(
        new BoardClickListener() {
          @Override
          public void vertexClicked(int vertexId) {
            clicks.add("vertex " + vertexId);
          }

          @Override
          public void edgeClicked(int edgeId) {
            clicks.add("edge " + edgeId);
          }
        });
  }

  private BoardState state() {
    return viewModel.getState();
  }

  private void build(String kind) {
    state().select(BoardState.EDGE.equals(kind) ? "ROAD" : "SETTLEMENT", kind, Set.of());
  }

  private BoardPoint vertex() {
    return state().getVertices().get(VERTEX_ID).position();
  }

  private BoardPoint edge() {
    return state().getEdges().get(EDGE_ID).midpoint();
  }

  private static double scale() {
    return Math.min(WIDTH / (2 * (Math.sqrt(3) * 2.5 + 0.4)), HEIGHT / (2 * 4.4));
  }

  private static int screenX(BoardPoint p, double right) {
    return (int) Math.round(WIDTH / 2.0 + (p.x() + right) * scale());
  }

  private static int screenY(BoardPoint p, double down) {
    return (int) Math.round(HEIGHT / 2.0 + (p.y() + down) * scale());
  }

  private void clickNear(BoardPoint p, double right, double down) {
    SwingTestSupport.click(panel, screenX(p, right), screenY(p, down));
  }

  @Test
  void cornersCanBeClickedFromFurtherAwayInEveryDirection() {
    build(BoardState.VERTEX);
    clickNear(vertex(), CLOSE, 0);
    clickNear(vertex(), -CLOSE, 0);
    clickNear(vertex(), 0, CLOSE);
    clickNear(vertex(), 0, -CLOSE);
    assertEquals(List.of("vertex 20", "vertex 20", "vertex 20", "vertex 20"), clicks);
  }

  @Test
  void edgesCanBeClickedFromFurtherAwayAcrossThem() {
    build(BoardState.EDGE);
    BoardPoint from = state().getEdges().get(EDGE_ID).from();
    BoardPoint to = state().getEdges().get(EDGE_ID).to();
    double acrossX = (to.y() - from.y()) * CLOSE;
    double acrossY = (from.x() - to.x()) * CLOSE;
    clickNear(edge(), acrossX, acrossY);
    clickNear(edge(), -acrossX, -acrossY);
    assertEquals(List.of("edge 30", "edge 30"), clicks);
  }

  @Test
  void clicksRightBetweenPlacesPickNothing() {
    build(BoardState.EDGE);
    clickNear(vertex(), 0, 0);
    build(BoardState.VERTEX);
    clickNear(edge(), 0, 0);
    assertEquals(List.of(), clicks);
  }

  @Test
  void smallMovementWhileClickingStillCounts() {
    build(BoardState.VERTEX);
    BoardPoint p = vertex();
    SwingTestSupport.drag(
        panel, screenX(p, 0), screenY(p, 0), screenX(p, 0) + 6, screenY(p, 0) - 5);
    assertEquals(List.of("vertex 20"), clicks);
  }

  @Test
  void slidingOffBeforeReleasingCancelsTheClick() {
    build(BoardState.VERTEX);
    BoardPoint p = vertex();
    BoardPoint other = state().getVertices().get(0).position();
    SwingTestSupport.drag(
        panel, screenX(p, 0), screenY(p, 0), screenX(other, 0), screenY(other, 0));
    SwingTestSupport.drag(panel, screenX(p, 0), screenY(p, 0), 1, 1);
    assertEquals(List.of(), clicks);
  }

  @Test
  void theSameAreasWorkDuringInitialPlacement() {
    state().setSetupTarget(BoardState.VERTEX);
    clickNear(vertex(), CLOSE, 0);
    state().setSetupTarget(BoardState.EDGE);
    clickNear(edge(), 0, 0);
    assertEquals(List.of("vertex 20", "edge 30"), clicks);
  }

  @Test
  void nothingIsPickedWhenNothingIsBeingPlaced() {
    clickNear(vertex(), 0, 0);
    clickNear(edge(), 0, 0);
    assertEquals(List.of(), clicks);
  }

  @Test
  void onlyTheLeftButtonPlacesPieces() {
    build(BoardState.VERTEX);
    for (int event : new int[] {MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
      panel.dispatchEvent(
          new MouseEvent(
              panel,
              event,
              0,
              0,
              screenX(vertex(), 0),
              screenY(vertex(), 0),
              1,
              false,
              MouseEvent.BUTTON3));
    }
    assertTrue(clicks.isEmpty());
  }
}
