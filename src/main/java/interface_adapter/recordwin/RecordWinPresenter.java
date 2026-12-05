package interface_adapter.recordwin;

import java.util.Objects;
import use_case.recordwin.RecordWinOutputBoundary;
import use_case.recordwin.RecordWinOutputData;

/** Reports whether a win was recorded to the log only. Nothing is shown on screen. */
public class RecordWinPresenter implements RecordWinOutputBoundary {

  private final System.Logger logger;

  /**
   * Creates the presenter.
   *
   * @param logger where the results are logged
   */
  public RecordWinPresenter(System.Logger logger) {
    this.logger = Objects.requireNonNull(logger);
  }

  @Override
  public void presentWinRecorded(RecordWinOutputData outputData) {
    if (outputData.corruptedRecordsSetAside()) {
      logger.log(
          System.Logger.Level.WARNING,
          "The stored win records were unreadable and were set aside; starting a new file.");
    }
    logger.log(
        System.Logger.Level.INFO,
        "Recorded a win for "
            + outputData.playerName()
            + " (total "
            + outputData.totalWins()
            + ").");
  }

  @Override
  public void presentError(String message) {
    logger.log(System.Logger.Level.ERROR, message);
  }
}
