package catan.usecase.viewgamestatus;

/** Output boundary for displaying the current game status. */
public interface ViewGameStatusOutputBoundary {

  /**
   * Presents the successfully retrieved game status.
   *
   * @param outputData the snapshot of the current game status
   */
  void prepareSuccessView(ViewGameStatusOutputData outputData);

  /**
   * Reports a failure to retrieve the current game status.
   *
   * @param errorMessage the message describing the failure
   */
  void prepareFailView(String errorMessage);
}
