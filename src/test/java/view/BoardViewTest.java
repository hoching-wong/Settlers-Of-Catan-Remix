package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.SwingTestSupport.find;
import static view.SwingTestSupport.flush;

import entity.BoardFactory;
import interfaceadapter.presenter.GenerateBoardPresenter;
import interfaceadapter.viewmodel.BoardState;
import interfaceadapter.viewmodel.BoardViewModel;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import org.junit.jupiter.api.Test;
import usecase.boardstate.BoardSnapshot;
import usecase.generateboard.GenerateBoardOutputData;

/** The board's message line, under the board. */
class BoardViewTest {
  private final BoardViewModel viewModel = new BoardViewModel();
  private final BoardView view = new BoardView(viewModel);

  private JLabel message() {
    return find(view, "boardMessage", JLabel.class);
  }

  @Test
  void theMessageIsCentredUnderTheBoard() {
    assertEquals(SwingConstants.CENTER, message().getHorizontalAlignment());
  }

  @Test
  void newBoardShowsNoMessage() {
    new GenerateBoardPresenter(viewModel)
        .prepareSuccessView(
            new GenerateBoardOutputData(
                BoardSnapshot.of(BoardFactory.createStandardBoard(new Random(3)), List.of())));
    flush();

    assertEquals(" ", message().getText());
  }

  @Test
  void showsTheMessageItIsGiven() {
    viewModel.getState().setMessage("Choose a corner.", false);
    viewModel.firePropertyChanged();
    flush();

    assertEquals("Choose a corner.", message().getText());
  }

  @Test
  void cancellingBuildingClearsTheHighlightsAndTheMessage() {
    viewModel.getState().select("ROAD", BoardState.EDGE, Set.of(3, 4));
    viewModel.getState().setMessage("Ann: click a highlighted edge to build a road.", false);

    view.cancelBuilding();
    flush();

    assertNull(viewModel.getState().getSelectedStructure());
    assertTrue(viewModel.getState().getHighlightedEdgeIds().isEmpty());
    assertEquals(" ", message().getText());
  }

  @Test
  void theBoardHasNoBuildButtonsOfItsOwn() {
    assertNull(find(view, "build", JButton.class));
    for (java.awt.Component c : view.getComponents()) {
      assertFalse(c instanceof JPanel && !(c instanceof BoardPanel), "only the board and message");
    }
  }
}
