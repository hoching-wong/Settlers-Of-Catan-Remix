package use_case.gamestatus;

/** Output boundary for displaying the current game status. */
public interface GameStatusOutputBoundary {

  /**
   * Presents the successfully retrieved game status.
   *
   * @param outputData the snapshot of the current game status
   */
  void prepareSuccessView(GameStatusOutputData outputData);

  /**
   * Reports a failure to retrieve the current game status.
   *
   * @param errorMessage the message describing the failure
   */
  void prepareFailView(String errorMessage);
}
