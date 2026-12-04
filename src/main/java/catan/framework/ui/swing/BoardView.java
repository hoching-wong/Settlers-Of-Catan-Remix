package catan.framework.ui.swing;

import catan.interfaceadapter.controller.BuildController;
import catan.interfaceadapter.viewmodel.BoardState;
import catan.interfaceadapter.viewmodel.BoardViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * The board and a message line under it.
 *
 * <p>The Build menu chooses a structure and highlights where it can go. Clicking a highlighted
 * corner or edge here calls the build controller. The view never decides whether a build is
 * allowed; it only passes the click on.
 */
public class BoardView extends JPanel implements PropertyChangeListener, BoardClickListener {
  public static final String VIEW_NAME = "board";

  private static final Color ERROR_COLOUR = new Color(0xB71C1C);
  private static final Color INFO_COLOUR = new Color(0x263238);

  private final BoardViewModel viewModel;
  private final BoardPanel boardPanel;
  private final JLabel messageLabel = new JLabel(" ");

  private BuildController buildController;

  /** Creates the board screen with the board and its message line. */
  public BoardView(BoardViewModel viewModel) {
    this.viewModel = viewModel;
    this.boardPanel = new BoardPanel(viewModel);
    viewModel.addPropertyChangeListener(this);
    boardPanel.addClickListener(this);

    setLayout(new BorderLayout());
    add(boardPanel, BorderLayout.CENTER);

    // A thin line centred under the board, so the game buttons below stay close to the board.
    messageLabel.setName("boardMessage");
    messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
    messageLabel.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
    messageLabel.setFont(messageLabel.getFont().deriveFont(Font.PLAIN, 14f));
    add(messageLabel, BorderLayout.SOUTH);
  }

  /**
   * Leaves build mode: nothing stays highlighted and the message is cleared. This only changes what
   * is shown, so no use case is needed. The Build menu's Cancel button calls it.
   */
  public void cancelBuilding() {
    BoardState state = viewModel.getState();
    state.clearSelection();
    state.setMessage(" ", false);
    viewModel.firePropertyChanged();
  }

  public void setBuildController(BuildController controller) {
    this.buildController = controller;
  }

  /** So other views (for example initial placement) can listen to clicks on the same board. */
  public BoardPanel getBoardPanel() {
    return boardPanel;
  }

  @Override
  public void vertexClicked(int vertexId) {
    build(BoardState.VERTEX, vertexId);
  }

  @Override
  public void edgeClicked(int edgeId) {
    build(BoardState.EDGE, edgeId);
  }

  private void build(String clickedKind, int id) {
    BoardState state = viewModel.getState();
    if (buildController == null
        || state.getSelectedStructure() == null
        || !clickedKind.equals(state.getTargetKind())) {
      return;
    }
    buildController.execute(state.getSelectedStructure(), id);
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    // Presenters may run on a background thread (the game start), so update on the Swing thread.
    if (SwingUtilities.isEventDispatchThread()) {
      refresh();
    } else {
      SwingUtilities.invokeLater(this::refresh);
    }
  }

  private void refresh() {
    BoardState state = viewModel.getState();
    String message = state.getMessage().isBlank() ? " " : state.getMessage();
    messageLabel.setText(message);
    messageLabel.setForeground(state.isError() ? ERROR_COLOUR : INFO_COLOUR);
  }
}
