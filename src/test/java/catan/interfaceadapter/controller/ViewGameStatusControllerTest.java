package catan.interfaceadapter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import catan.usecase.viewgamestatus.ViewGameStatusInputBoundary;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Tests the delegation of game status requests to the input boundary. */
class ViewGameStatusControllerTest {

  @Test
  void rejectsNullInteractor() {
    assertThrows(NullPointerException.class, () -> new ViewGameStatusController(null));
  }

  @Test
  void executeRequestsGameStatusOnce() {
    final AtomicInteger calls = new AtomicInteger();
    ViewGameStatusInputBoundary interactor = calls::incrementAndGet;
    ViewGameStatusController controller = new ViewGameStatusController(interactor);

    controller.execute();

    assertEquals(1, calls.get());
  }

  @Test
  void repeatedRequestsInvokeInteractorEachTime() {
    final AtomicInteger calls = new AtomicInteger();
    ViewGameStatusInputBoundary interactor = calls::incrementAndGet;
    ViewGameStatusController controller = new ViewGameStatusController(interactor);

    controller.execute();
    controller.execute();

    assertEquals(2, calls.get());
  }
}
