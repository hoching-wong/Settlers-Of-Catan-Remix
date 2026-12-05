package interface_adapter.generateboard;

import interface_adapter.boardstate.BoardState;
import interface_adapter.boardstate.BoardStateMapper;
import interface_adapter.boardstate.BoardViewModel;
import use_case.generateboard.GenerateBoardOutputBoundary;
import use_case.generateboard.GenerateBoardOutputData;

/** Shows a newly generated board. */
public class GenerateBoardPresenter implements GenerateBoardOutputBoundary {
  private final BoardViewModel viewModel;

  /** Creates a presenter that puts new boards in this view model. */
  public GenerateBoardPresenter(BoardViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(GenerateBoardOutputData outputData) {
    BoardState state = viewModel.getState();
    BoardStateMapper.applySnapshot(state, outputData.board());
    state.clearSelection();
    // No message: the board itself shows that it is new.
    state.setMessage("", false);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.getState().setMessage(errorMessage, true);
    viewModel.firePropertyChanged();
  }
}
