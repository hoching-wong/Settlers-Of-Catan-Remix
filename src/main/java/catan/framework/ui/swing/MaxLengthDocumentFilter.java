package catan.framework.ui.swing;

import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

/**
 * Stops a text field from holding more than a set number of characters. Spaces count like any other
 * character. Typed or pasted text that would go past the limit is cut to the part that fits.
 */
final class MaxLengthDocumentFilter extends DocumentFilter {

  private final int maxLength;

  /**
   * Creates a filter with the given limit.
   *
   * @param maxLength the most characters the document may hold
   * @throws IllegalArgumentException if maxLength is negative
   */
  MaxLengthDocumentFilter(int maxLength) {
    if (maxLength < 0) {
      throw new IllegalArgumentException("maxLength must not be negative: " + maxLength);
    }
    this.maxLength = maxLength;
  }

  /**
   * Limits a text field to the given number of characters.
   *
   * @param field the text field to limit
   * @param maxLength the most characters the field may hold
   * @throws IllegalArgumentException if the field's document does not support filters, or maxLength
   *     is negative
   */
  static void apply(JTextComponent field, int maxLength) {
    Document document = field.getDocument();

    if (!(document instanceof AbstractDocument abstractDocument)) {
      throw new IllegalArgumentException("The field's document does not support filters.");
    }

    abstractDocument.setDocumentFilter(new MaxLengthDocumentFilter(maxLength));
  }

  @Override
  public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
      throws BadLocationException {
    replace(bypass, offset, 0, text, attributes);
  }

  @Override
  public void replace(
      FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
      throws BadLocationException {
    int keptLength = bypass.getDocument().getLength() - length;

    super.replace(bypass, offset, length, fit(text, maxLength - keptLength), attributes);
  }

  /**
   * Cuts text to the room that is left, without splitting a character made of two chars.
   *
   * @param text the text being added, or null
   * @param room how many more characters fit
   * @return the part of the text that fits
   */
  private static String fit(String text, int room) {
    if (text == null || text.length() <= room) {
      return text;
    }

    int end = Math.max(0, room);

    if (end > 0 && Character.isHighSurrogate(text.charAt(end - 1))) {
      end--;
    }

    return text.substring(0, end);
  }
}
