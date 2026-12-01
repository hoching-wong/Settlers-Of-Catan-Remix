package catan.framework.ui.swing;

import java.util.Objects;
import javax.swing.SwingUtilities;

/** Runs view updates on the Swing thread. Presenters may report from a background thread. */
final class SwingThread {
  private SwingThread() {}

  /**
   * Runs the task now when called on the Swing thread, otherwise queues it to run there.
   *
   * @param task the update to run
   */
  static void run(Runnable task) {
    Objects.requireNonNull(task, "task");
    if (SwingUtilities.isEventDispatchThread()) {
      task.run();
    } else {
      SwingUtilities.invokeLater(task);
    }
  }
}
