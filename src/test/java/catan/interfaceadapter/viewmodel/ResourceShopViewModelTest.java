package catan.interfaceadapter.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResourceShopViewModelTest {

  private final ResourceShopViewModel viewModel = new ResourceShopViewModel(4, 1);

  @Test
  void initializesWithEmptyMessages() {
    assertEquals("", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void storesSuccessMessage() {
    viewModel.setSuccess("Exchange successful.");

    assertEquals("Exchange successful.", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void storesErrorMessage() {
    viewModel.setError("Insufficient resources.");

    assertEquals("", viewModel.getSuccessMessage());
    assertEquals("Insufficient resources.", viewModel.getErrorMessage());
  }

  @Test
  void clearsPreviousErrorWhenSettingSuccess() {
    viewModel.setError("Insufficient resources.");

    viewModel.setSuccess("Exchange successful.");

    assertEquals("Exchange successful.", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void clearsPreviousSuccessWhenSettingError() {
    viewModel.setSuccess("Exchange successful.");

    viewModel.setError("Insufficient resources.");

    assertEquals("", viewModel.getSuccessMessage());
    assertEquals("Insufficient resources.", viewModel.getErrorMessage());
  }

  @Test
  void notifiesListenersWhenExchangeSucceeds() {
    List<PropertyChangeEvent> events = new ArrayList<>();
    viewModel.addPropertyChangeListener(events::add);

    viewModel.setSuccess("Exchange successful.");

    assertEquals(1, events.size());
    assertEquals(ResourceShopViewModel.SUCCESS, events.getFirst().getPropertyName());
    assertEquals("Exchange successful.", events.getFirst().getNewValue());
  }

  @Test
  void notifiesListenersWhenExchangeFails() {
    List<PropertyChangeEvent> events = new ArrayList<>();
    viewModel.addPropertyChangeListener(events::add);

    viewModel.setError("Insufficient resources.");

    assertEquals(1, events.size());
    assertEquals(ResourceShopViewModel.ERROR, events.getFirst().getPropertyName());
    assertEquals("Insufficient resources.", events.getFirst().getNewValue());
  }

  @Test
  void resetClearsSuccessMessage() {
    viewModel.setSuccess("Exchange successful.");

    viewModel.reset();

    assertEquals("", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void resetClearsErrorMessage() {
    viewModel.setError("Insufficient resources.");

    viewModel.reset();

    assertEquals("", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void resetNotifiesListenersOnce() {
    viewModel.setSuccess("Exchange successful.");

    List<PropertyChangeEvent> events = new ArrayList<>();
    viewModel.addPropertyChangeListener(events::add);

    viewModel.reset();

    assertEquals(1, events.size());
    assertEquals(ResourceShopViewModel.RESET, events.getFirst().getPropertyName());
    assertEquals("", viewModel.getSuccessMessage());
    assertEquals("", viewModel.getErrorMessage());
  }

  @Test
  void storesExchangeAmounts() {
    assertEquals(4, viewModel.getOfferedAmount());
    assertEquals(1, viewModel.getRequestedAmount());
  }
}
