package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;

import catan.entity.BoardFactory;
import catan.interfaceadapter.presenter.GenerateBoardPresenter;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.usecase.boardstate.BoardSnapshot;
import catan.usecase.generateboard.GenerateBoardOutputData;
import java.util.List;
import java.util.Random;
import javax.swing.JLabel;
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
}
