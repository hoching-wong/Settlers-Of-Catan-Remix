package catan.interfaceadapter.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BuildMenuViewModelTest {
  private final BuildMenuViewModel viewModel = new BuildMenuViewModel();
  private final List<PropertyChangeEvent> events = new ArrayList<>();

  {
    viewModel.addPropertyChangeListener(events::add);
  }

  @Test
  void startsWithNoError() {
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void anErrorIsKeptAndAnnounced() {
    viewModel.setError("Roll the dice before building.");

    assertEquals("Roll the dice before building.", viewModel.getErrorMessage());
    assertEquals(BuildMenuViewModel.ERROR, events.get(0).getPropertyName());
  }

  @Test
  void aMissingErrorIsEmpty() {
    viewModel.setError(null);

    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void choosingAStructureClearsTheErrorAndSaysWhichOne() {
    viewModel.setError("Not enough resources.");

    viewModel.setChosen("ROAD");

    assertEquals("", viewModel.getErrorMessage());
    assertEquals(BuildMenuViewModel.CHOSEN, events.get(1).getPropertyName());
    assertEquals("ROAD", events.get(1).getNewValue());
  }

  @Test
  void resetClearsTheError() {
    viewModel.setError("Not enough resources.");

    viewModel.reset();

    assertEquals("", viewModel.getErrorMessage());
    assertEquals(BuildMenuViewModel.RESET, events.get(1).getPropertyName());
  }
}
