package catan.interfaceadapter.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BuildMenuViewModelTest {
  private final BuildMenuViewModel viewModel = new BuildMenuViewModel();
  private final List<String> events = new ArrayList<>();

  {
    viewModel.addPropertyChangeListener(event -> events.add(event.getPropertyName()));
  }

  @Test
  void startsNeutralWithNoMessage() {
    assertFalse(viewModel.isBuilding());
    assertEquals("", viewModel.getBuilding());
    assertEquals("", viewModel.getMessage());
    assertFalse(viewModel.isError());
  }

  @Test
  void placingAStructureSaysWhereToPlaceIt() {
    viewModel.setBuilding("ROAD");

    assertTrue(viewModel.isBuilding());
    assertEquals("ROAD", viewModel.getBuilding());
    assertEquals("Place the road on the valid highlighted locations.", viewModel.getMessage());
    assertFalse(viewModel.isError());
    assertEquals(List.of(BuildMenuViewModel.STATE), events);
  }

  @Test
  void anotherActionWhilePlacingIsRefusedWithAReminder() {
    viewModel.setBuilding("SETTLEMENT");

    viewModel.showActionRefused();

    assertEquals(
        "Can not perform such action. Place the settlement on the valid highlighted locations.",
        viewModel.getMessage());
    assertTrue(viewModel.isError());
    assertTrue(viewModel.isBuilding());
  }

  @Test
  void nothingIsRefusedWhenNothingIsBeingPlaced() {
    viewModel.showActionRefused();

    assertEquals("", viewModel.getMessage());
    assertTrue(events.isEmpty());
  }

  @Test
  void anErrorKeepsWhatIsBeingPlaced() {
    viewModel.setError("Roll the dice before building.");

    assertEquals("Roll the dice before building.", viewModel.getMessage());
    assertTrue(viewModel.isError());
    assertFalse(viewModel.isBuilding());
  }

  @Test
  void stoppingGoesBackToNeutral() {
    viewModel.setBuilding("CITY");

    viewModel.stopBuilding();

    assertFalse(viewModel.isBuilding());
    assertEquals("", viewModel.getMessage());
    assertFalse(viewModel.isError());
  }

  @Test
  void clearingTheMessageKeepsTheReminderWhilePlacing() {
    viewModel.setError("Roll the dice before building.");
    viewModel.clearMessage();
    assertEquals("", viewModel.getMessage());

    viewModel.setBuilding("ROAD");
    viewModel.showActionRefused();
    viewModel.clearMessage();
    assertEquals("Place the road on the valid highlighted locations.", viewModel.getMessage());
    assertFalse(viewModel.isError());
  }

  @Test
  void aMissingMessageIsEmpty() {
    viewModel.setError(null);

    assertEquals("", viewModel.getMessage());
  }
}
