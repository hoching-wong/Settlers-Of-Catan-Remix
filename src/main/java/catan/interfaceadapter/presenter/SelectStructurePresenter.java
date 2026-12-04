package catan.interfaceadapter.presenter;

import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import catan.interfaceadapter.viewmodel.BuildMenuViewModel;
import catan.usecase.selectstructure.SelectStructureOutputBoundary;
import catan.usecase.selectstructure.SelectStructureOutputData;
import java.util.HashSet;
import java.util.Locale;

/**
 * Highlights where the chosen structure can go. With a Build menu, the menu says where to place it,
 * or shows why it cannot be built, instead of the board.
 */
public class SelectStructurePresenter implements SelectStructureOutputBoundary {
  private final BoardViewModel viewModel;
  private final BuildMenuViewModel buildMenu;

  /** Creates a presenter that highlights locations in this view model and shows errors there. */
  public SelectStructurePresenter(BoardViewModel viewModel) {
    this(viewModel, null);
  }

  /**
   * Creates a presenter that highlights locations on the board and reports to the Build menu.
   *
   * @param viewModel the board
   * @param buildMenu the Build menu, which shows errors instead of the board; null for none
   */
  public SelectStructurePresenter(BoardViewModel viewModel, BuildMenuViewModel buildMenu) {
    this.viewModel = viewModel;
    this.buildMenu = buildMenu;
  }

  @Override
  public void prepareSuccessView(SelectStructureOutputData outputData) {
    BoardState state = viewModel.getState();
    state.select(
        outputData.structure(),
        outputData.locationKind(),
        new HashSet<>(outputData.validLocationIds()));
    if (buildMenu == null) {
      String what = outputData.structure().toLowerCase(Locale.ROOT);
      String where = BoardState.EDGE.equals(outputData.locationKind()) ? "edge" : "corner";
      state.setMessage(
          outputData.playerName() + ": click a highlighted " + where + " to build a " + what + ".",
          false);
    } else {
      // The Build menu says where to place it.
      state.setMessage("", false);
    }
    viewModel.firePropertyChanged();
    if (buildMenu != null) {
      buildMenu.setBuilding(outputData.structure());
    }
  }

  @Override
  public void prepareFailView(String errorMessage) {
    BoardState state = viewModel.getState();
    state.clearSelection();
    if (buildMenu == null) {
      state.setMessage(errorMessage, true);
    } else {
      // The error shows in the Build menu, where the player chose the structure. Nothing is
      // highlighted any more, so nothing is being placed.
      state.setMessage("", false);
      buildMenu.stopBuilding();
      buildMenu.setError(errorMessage);
    }
    viewModel.firePropertyChanged();
  }
}
