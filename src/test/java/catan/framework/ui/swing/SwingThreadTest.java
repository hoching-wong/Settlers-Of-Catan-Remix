package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class SwingThreadTest {

  @Test
  void onTheSwingThreadTheTaskRunsRightAway() throws Exception {
    List<String> order = new ArrayList<>();
    SwingUtilities.invokeAndWait(
        () -> {
          SwingThread.run(() -> order.add("task"));
          order.add("after");
        });
    assertEquals(List.of("task", "after"), order);
  }

  @Test
  void fromAnotherThreadTheTaskRunsOnTheSwingThread() {
    List<Boolean> ranOnSwingThread = new ArrayList<>();
    SwingThread.run(() -> ranOnSwingThread.add(SwingUtilities.isEventDispatchThread()));
    flush();
    assertEquals(1, ranOnSwingThread.size());
    assertTrue(ranOnSwingThread.get(0));
  }

  @Test
  void rejectsNullTask() {
    assertThrows(NullPointerException.class, () -> SwingThread.run(null));
  }
}
