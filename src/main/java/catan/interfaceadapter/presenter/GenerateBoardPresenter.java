package catan.interfaceadapter.presenter;

import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.usecase.generateboard.GenerateBoardOutputBoundary;
import catan.usecase.generateboard.GenerateBoardOutputData;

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
