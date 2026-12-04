package catan.framework.ui.swing;

import static catan.framework.ui.swing.SwingTestSupport.find;
import static catan.framework.ui.swing.SwingTestSupport.flush;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import catan.interfaceadapter.viewmodel.LeaderboardRow;
import catan.interfaceadapter.viewmodel.LeaderboardViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.TableColumnModel;
import org.junit.jupiter.api.Test;

/** Drives the real Swing components without showing a window. */
class LeaderboardPanelTest {

  private final LeaderboardViewModel viewModel = new LeaderboardViewModel();
  private final LeaderboardPanel panel = new LeaderboardPanel(viewModel);

  private JTable table() {
    return find(panel, "leaderboardTable", JTable.class);
  }

  private JLabel message() {
    return find(panel, "leaderboardMessage", JLabel.class);
  }

  private void assertShowsNoRecords() {
    assertFalse(table().isVisible());
    assertTrue(message().isVisible());
    assertEquals("No records yet.", message().getText());
  }

  @Test
  void startsByShowingThatThereAreNoRecords() {
    assertShowsNoRecords();
  }

  @Test
  void showsRowsWithRankNameAndWins() {
    viewModel.showRows(List.of(new LeaderboardRow(1, "Alice", 3), new LeaderboardRow(2, "Bob", 1)));
    flush();

    assertTrue(table().isVisible());
    assertFalse(message().isVisible());
    assertEquals(
        List.of("Rank", "Name", "Wins"),
        List.of(table().getColumnName(0), table().getColumnName(1), table().getColumnName(2)));
    assertEquals(2, table().getRowCount());
    assertEquals("1", String.valueOf(table().getValueAt(0, 0)));
    assertEquals("Alice", table().getValueAt(0, 1));
    assertEquals("3", String.valueOf(table().getValueAt(0, 2)));
    assertEquals("Bob", table().getValueAt(1, 1));
  }

  @Test
  void showsTiedRanksAsGiven() {
    viewModel.showRows(
        List.of(
            new LeaderboardRow(1, "A", 5),
            new LeaderboardRow(2, "B", 3),
            new LeaderboardRow(2, "C", 3)));
    flush();

    assertEquals(
        List.of("1", "2", "2"),
        List.of(
            String.valueOf(table().getValueAt(0, 0)),
            String.valueOf(table().getValueAt(1, 0)),
            String.valueOf(table().getValueAt(2, 0))));
  }

  @Test
  void showsAnErrorInPlaceOfTheTable() {
    viewModel.showError("The win records could not be loaded.");
    flush();

    assertFalse(table().isVisible());
    assertTrue(message().isVisible());
    assertEquals("The win records could not be loaded.", message().getText());
  }

  @Test
  void recoversFromAnErrorWhenRowsArrive() {
    viewModel.showError("boom");
    viewModel.showRows(List.of(new LeaderboardRow(1, "Alice", 1)));
    flush();

    assertTrue(table().isVisible());
    assertFalse(message().isVisible());
    assertEquals(1, table().getRowCount());
  }

  @Test
  void goesBackToNoRecordsWhenAnEmptyResultArrives() {
    viewModel.showRows(List.of(new LeaderboardRow(1, "Alice", 1)));
    viewModel.showRows(List.of());
    flush();

    assertShowsNoRecords();
    assertEquals(0, table().getRowCount());
  }

  @Test
  void followsViewModelChangesMadeOffTheSwingThread() throws Exception {
    Thread worker =
        new Thread(() -> viewModel.showRows(List.of(new LeaderboardRow(1, "Alice", 2))));
    worker.start();
    worker.join();
    flush();

    assertEquals(1, table().getRowCount());
    assertEquals("Alice", table().getValueAt(0, 1));
  }

  @Test
  void followsViewModelChangesMadeOnTheSwingThread() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> viewModel.showRows(List.of(new LeaderboardRow(1, "Alice", 2))));
    flush();

    assertEquals(1, table().getRowCount());
    assertEquals("Alice", table().getValueAt(0, 1));
  }

  @Test
  void cellsCannotBeEdited() {
    viewModel.showRows(List.of(new LeaderboardRow(1, "Alice", 2)));
    flush();

    assertFalse(table().isCellEditable(0, 1));
  }

  @Test
  void shortNamesKeepTheDefaultSize() {
    viewModel.showRows(List.of(new LeaderboardRow(1, "Alice", 3)));
    flush();

    assertEquals(
        new Dimension(LeaderboardPanel.DEFAULT_WIDTH, LeaderboardPanel.DEFAULT_HEIGHT),
        panel.getPreferredSize());
  }

  @Test
  void twentyCharacterNameFitsInTheNameColumn() {
    String name = "WWWWWWWWWWWWWWWWWWWW";
    viewModel.showRows(List.of(new LeaderboardRow(1, name, 3), new LeaderboardRow(2, "Bob", 1)));
    flush();

    panel.setSize(panel.getPreferredSize());
    layOut(panel);

    JTable table = table();
    int nameWidth = table.getFontMetrics(table.getFont()).stringWidth(name);
    assertTrue(panel.getPreferredSize().width >= LeaderboardPanel.DEFAULT_WIDTH);
    assertTrue(table.getColumnModel().getColumn(1).getWidth() > nameWidth);
  }

  @Test
  void manyRowsAreAllInTheTableAndTheTableScrolls() {
    java.util.List<LeaderboardRow> rows = new java.util.ArrayList<>();
    for (int i = 1; i <= 40; i++) {
      rows.add(new LeaderboardRow(i, "Player" + i, 41 - i));
    }
    viewModel.showRows(rows);
    flush();

    final JScrollPane scroll =
        (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table());
    panel.setSize(panel.getPreferredSize());
    layOut(panel);

    assertEquals(40, table().getRowCount());
    assertEquals("Player40", table().getValueAt(39, 1));
    assertTrue(scroll.getVerticalScrollBar().isVisible(), "the rest can be scrolled to");
  }

  @Test
  void theScrollBarDoesNotCutOffTheLongestName() {
    String name = "WWWWWWWWWWWWWWWWWWWW";
    java.util.List<LeaderboardRow> rows = new java.util.ArrayList<>();
    rows.add(new LeaderboardRow(1, name, 40));
    for (int i = 2; i <= 40; i++) {
      rows.add(new LeaderboardRow(i, "P" + i, 41 - i));
    }
    viewModel.showRows(rows);
    flush();

    panel.setSize(panel.getPreferredSize());
    layOut(panel);

    JTable table = table();
    int nameWidth = table.getFontMetrics(table.getFont()).stringWidth(name);
    assertTrue(table.getColumnModel().getColumn(1).getWidth() > nameWidth);
  }

  @Test
  void rankAndWinsKeepTheirWidth() {
    viewModel.showRows(List.of(new LeaderboardRow(1, "WWWWWWWWWWWWWWWWWWWW", 3)));
    flush();

    TableColumnModel columns = table().getColumnModel();
    assertEquals(LeaderboardPanel.NUMBER_COLUMN_WIDTH, columns.getColumn(0).getPreferredWidth());
    assertEquals(LeaderboardPanel.NUMBER_COLUMN_WIDTH, columns.getColumn(0).getMaxWidth());
    assertEquals(LeaderboardPanel.NUMBER_COLUMN_WIDTH, columns.getColumn(2).getPreferredWidth());
    assertEquals(LeaderboardPanel.NUMBER_COLUMN_WIDTH, columns.getColumn(2).getMaxWidth());
  }

  private static void layOut(Container container) {
    container.doLayout();
    for (Component child : container.getComponents()) {
      if (child instanceof Container childContainer) {
        layOut(childContainer);
      }
    }
  }
}
