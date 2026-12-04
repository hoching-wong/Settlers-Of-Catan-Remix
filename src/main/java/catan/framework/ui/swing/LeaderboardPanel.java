package catan.framework.ui.swing;

import catan.interfaceadapter.viewmodel.LeaderboardRow;
import catan.interfaceadapter.viewmodel.LeaderboardViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 * The content of the leaderboard dialog. Shows the rows, or the error message, or says that nothing
 * has been recorded yet. It only reads {@link LeaderboardViewModel}.
 */
public class LeaderboardPanel extends JPanel implements PropertyChangeListener {

  static final String TITLE = "Leaderboard";
  static final String NO_RECORDS_TEXT = "No records yet.";

  /** The size of the panel when every name fits in it. */
  static final int DEFAULT_WIDTH = 360;

  static final int DEFAULT_HEIGHT = 240;

  /** The fixed width of the Rank and Wins columns, which only hold small numbers. */
  static final int NUMBER_COLUMN_WIDTH = 60;

  /** The gap that the layout leaves between the title and the table. */
  private static final int TITLE_GAP = 8;

  private static final int RANK_COLUMN = 0;
  private static final int NAME_COLUMN = 1;
  private static final int WINS_COLUMN = 2;

  /** Room for the cell's border and the gap between cells, on top of the text itself. */
  private static final int CELL_PADDING = 8;

  private final LeaderboardViewModel viewModel;
  private final DefaultTableModel tableModel =
      new DefaultTableModel(new Object[] {"Rank", "Name", "Wins"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
          return false;
        }
      };
  private final JTable table = new JTable(tableModel);
  private final JScrollPane tableScroll = new JScrollPane(table);
  private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JLabel title = new JLabel(TITLE, SwingConstants.CENTER);

  /**
   * Creates the panel and starts following the view model.
   *
   * @param viewModel what to show
   */
  public LeaderboardPanel(LeaderboardViewModel viewModel) {
    this.viewModel = Objects.requireNonNull(viewModel, "viewModel");

    setLayout(new BorderLayout(0, TITLE_GAP));
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
    add(title, BorderLayout.NORTH);

    table.setName("leaderboardTable");
    table.setRowSelectionAllowed(false);
    table.getTableHeader().setReorderingAllowed(false);
    messageLabel.setName("leaderboardMessage");

    JPanel center = new JPanel(new BorderLayout());
    center.add(tableScroll, BorderLayout.CENTER);
    center.add(messageLabel, BorderLayout.SOUTH);
    add(center, BorderLayout.CENTER);

    viewModel.addPropertyChangeListener(this);
    redraw();
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    if (SwingUtilities.isEventDispatchThread()) {
      redraw();
    } else {
      SwingUtilities.invokeLater(this::redraw);
    }
  }

  private void redraw() {
    tableModel.setRowCount(0);
    for (LeaderboardRow row : viewModel.getRows()) {
      tableModel.addRow(new Object[] {row.rank(), row.name(), row.wins()});
    }
    boolean hasRows = tableModel.getRowCount() > 0;
    table.setVisible(hasRows);
    tableScroll.setVisible(hasRows);
    messageLabel.setVisible(!hasRows);
    String error = viewModel.getErrorMessage();
    messageLabel.setText(error.isEmpty() ? NO_RECORDS_TEXT : error);
    sizeColumns();
    revalidate();
    repaint();
  }

  /**
   * Gives Rank and Wins a fixed width and the Name column the rest. The panel grows past {@value
   * #DEFAULT_WIDTH} pixels when the longest name needs it, so no name is cut off.
   */
  private void sizeColumns() {
    final TableColumnModel columns = table.getColumnModel();

    fixWidth(columns.getColumn(RANK_COLUMN), NUMBER_COLUMN_WIDTH);
    fixWidth(columns.getColumn(WINS_COLUMN), NUMBER_COLUMN_WIDTH);

    final FontMetrics metrics = table.getFontMetrics(table.getFont());
    int nameWidth = 0;

    for (LeaderboardRow row : viewModel.getRows()) {
      nameWidth = Math.max(nameWidth, metrics.stringWidth(row.name()));
    }

    nameWidth += CELL_PADDING;

    final TableColumn nameColumn = columns.getColumn(NAME_COLUMN);

    nameColumn.setMinWidth(nameWidth);
    nameColumn.setPreferredWidth(nameWidth);

    final Insets border = getInsets();
    final Insets scrollBorder = tableScroll.getInsets();
    int width =
        border.left
            + border.right
            + scrollBorder.left
            + scrollBorder.right
            + 2 * NUMBER_COLUMN_WIDTH
            + nameWidth
            + (needsScrollBar() ? scrollBarWidth() : 0);

    setPreferredSize(new Dimension(Math.max(DEFAULT_WIDTH, width), DEFAULT_HEIGHT));
  }

  /**
   * Whether the rows are taller than the table area of a panel of the default height, so the
   * vertical scroll bar appears and takes some of the width.
   */
  private boolean needsScrollBar() {
    final Insets border = getInsets();
    final Insets scrollBorder = tableScroll.getInsets();
    final int available =
        DEFAULT_HEIGHT
            - border.top
            - border.bottom
            - title.getPreferredSize().height
            - TITLE_GAP
            - table.getTableHeader().getPreferredSize().height
            - scrollBorder.top
            - scrollBorder.bottom;

    return (long) tableModel.getRowCount() * table.getRowHeight() > available;
  }

  private int scrollBarWidth() {
    return tableScroll.getVerticalScrollBar().getPreferredSize().width;
  }

  /**
   * Stops a column from being resized.
   *
   * @param column the column
   * @param width its width
   */
  private static void fixWidth(TableColumn column, int width) {
    column.setMinWidth(width);
    column.setMaxWidth(width);
    column.setPreferredWidth(width);
  }
}
