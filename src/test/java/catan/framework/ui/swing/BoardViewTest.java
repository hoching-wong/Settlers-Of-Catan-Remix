package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.entity.BoardFactory;
import catan.interfaceadapter.presenter.GenerateBoardPresenter;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.usecase.boardstate.BoardSnapshot;
import catan.usecase.generateboard.GenerateBoardOutputData;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import org.junit.jupiter.api.Test;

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
  void aNewBoardShowsNoMessage() {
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
