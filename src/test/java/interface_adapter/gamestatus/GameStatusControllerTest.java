package interface_adapter.gamestatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.gamestatus.GameStatusInputBoundary;

/** Tests the delegation of game status requests to the input boundary. */
class GameStatusControllerTest {

  @Test
  void rejectsNullInteractor() {
    assertThrows(NullPointerException.class, () -> new GameStatusController(null));
  }

  @Test
  void executeRequestsGameStatusOnce() {
    final AtomicInteger calls = new AtomicInteger();
    GameStatusInputBoundary interactor = calls::incrementAndGet;
    GameStatusController controller = new GameStatusController(interactor);

    controller.execute();

    assertEquals(1, calls.get());
  }

  @Test
  void repeatedRequestsInvokeInteractorEachTime() {
    final AtomicInteger calls = new AtomicInteger();
    GameStatusInputBoundary interactor = calls::incrementAndGet;
    GameStatusController controller = new GameStatusController(interactor);

    controller.execute();
    controller.execute();

    assertEquals(2, calls.get());
  }
}
