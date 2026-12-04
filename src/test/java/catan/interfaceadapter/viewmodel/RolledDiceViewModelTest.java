package catan.interfaceadapter.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RolledDiceViewModelTest {
  private final RolledDiceViewModel viewModel = new RolledDiceViewModel();
  private final List<String> events = new ArrayList<>();

  {
    viewModel.addPropertyChangeListener(event -> events.add(event.getPropertyName()));
  }

  @Test
  void startsBlank() {
    assertFalse(viewModel.hasRoll());
    assertEquals(0, viewModel.getDieOne());
    assertEquals(0, viewModel.getDieTwo());
    assertEquals(0, viewModel.getTotal());
    assertTrue(viewModel.getReceived("Ann").isEmpty());
  }

  @Test
  void keepsTheRollAndWhatEachPlayerReceived() {
    viewModel.setRoll(2, 6, 8, Map.of("Ann", Map.of("ORE", 1, "WOOL", 2)));

    assertTrue(viewModel.hasRoll());
    assertEquals(2, viewModel.getDieOne());
    assertEquals(6, viewModel.getDieTwo());
    assertEquals(8, viewModel.getTotal());
    assertEquals(Map.of("ORE", 1, "WOOL", 2), viewModel.getReceived("Ann"));
    assertTrue(viewModel.getReceived("Bob").isEmpty(), "Bob received nothing");
    assertEquals(List.of(RolledDiceViewModel.ROLL), events);
  }

  @Test
  void keepsItsOwnCopyOfWhatWasReceived() {
    Map<String, Integer> anns = new HashMap<>(Map.of("ORE", 1));
    Map<String, Map<String, Integer>> gains = new HashMap<>(Map.of("Ann", anns));

    viewModel.setRoll(1, 2, 3, gains);
    anns.put("ORE", 5);
    gains.put("Bob", Map.of("BRICK", 1));

    assertEquals(Map.of("ORE", 1), viewModel.getReceived("Ann"));
    assertTrue(viewModel.getReceived("Bob").isEmpty());
    assertThrows(
        UnsupportedOperationException.class, () -> viewModel.getReceived("Ann").put("ORE", 2));
  }

  @Test
  void clearingBlanksEverything() {
    viewModel.setRoll(3, 4, 7, Map.of());

    viewModel.clear();

    assertFalse(viewModel.hasRoll());
    assertEquals(0, viewModel.getDieOne());
    assertEquals(0, viewModel.getTotal());
    assertEquals(2, events.size());
  }
}
