package catan.framework.ui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.PlainDocument;
import org.junit.jupiter.api.Test;

class MaxLengthDocumentFilterTest {

  private final JTextField field = new JTextField();

  MaxLengthDocumentFilterTest() {
    MaxLengthDocumentFilter.apply(field, 5);
  }

  @Test
  void textWithinTheLimitIsKept() {
    field.setText("Ann");
    assertEquals("Ann", field.getText());
  }

  @Test
  void textAtTheLimitIsKept() {
    field.setText("Annie");
    assertEquals("Annie", field.getText());
  }

  @Test
  void textPastTheLimitIsCutToFit() {
    field.setText("Annabelle");
    assertEquals("Annab", field.getText());
  }

  @Test
  void spacesCountTowardsTheLimit() {
    field.setText("  Ann  ");
    assertEquals("  Ann", field.getText());
  }

  @Test
  void typingStopsOnceTheFieldIsFull() throws BadLocationException {
    field.setText("Annie");
    field.getDocument().insertString(5, "x", null);
    field.getDocument().insertString(0, "y", null);
    assertEquals("Annie", field.getText());
  }

  @Test
  void pastingIntoTheMiddleKeepsOnlyWhatFits() throws BadLocationException {
    field.setText("Ae");
    field.getDocument().insertString(1, "bcdefg", null);
    assertEquals("Abcde", field.getText());
  }

  @Test
  void replacingSelectionFreesItsRoom() {
    field.setText("Annie");
    field.select(1, 4);
    field.replaceSelection("bcdefg");
    assertEquals("Abcde", field.getText());
  }

  @Test
  void deletingStillWorksWhenFull() throws BadLocationException {
    field.setText("Annie");
    field.getDocument().remove(0, 2);
    assertEquals("nie", field.getText());
  }

  @Test
  void characterMadeOfTwoCharsIsNeverSplit() {
    field.setText("Anni😀");
    assertEquals("Anni", field.getText());
  }

  @Test
  void limitOfZeroKeepsTheFieldEmpty() {
    JTextField empty = new JTextField();
    MaxLengthDocumentFilter.apply(empty, 0);
    empty.setText("Ann");
    assertEquals("", empty.getText());
  }

  @Test
  void negativeLimitIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> new MaxLengthDocumentFilter(-1));
  }

  @Test
  void fieldMadeWithItsOwnDocumentIsLimitedToo() {
    JTextField custom = new JTextField(new PlainDocument(), "", 0);
    MaxLengthDocumentFilter.apply(custom, 3);
    custom.setText("Annie");
    assertEquals("Ann", custom.getText());
  }

  @Test
  void styledTextIsLimitedToo() {
    JTextPane pane = new JTextPane(new DefaultStyledDocument());
    MaxLengthDocumentFilter.apply(pane, 2);
    pane.setText("Annie");
    assertEquals("An", pane.getText());
  }
}
