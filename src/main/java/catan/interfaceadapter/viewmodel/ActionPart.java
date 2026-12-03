package catan.interfaceadapter.viewmodel;

import java.util.Objects;

/**
 * One piece of the "Previous action" line: plain words, an amount of a resource such as "2 Grain",
 * which the game screen shows with the resource's icon, or a break that starts a new line.
 *
 * @param text what is written, such as "Ann rolled an 8." or "2 Grain"
 * @param resource the resource, such as "GRAIN", for an amount of a resource; null for plain words
 */
public record ActionPart(String text, String resource) {

  private static final String LINE_BREAK = "\n";

  /** Checks that the text is not null. */
  public ActionPart {
    Objects.requireNonNull(text, "text");
  }

  /**
   * Plain words.
   *
   * @param text the words
   * @return the part
   */
  public static ActionPart words(String text) {
    return new ActionPart(text, null);
  }

  /**
   * An amount of a resource, shown with the resource's icon.
   *
   * @param text how it is written, such as "2 Grain"
   * @param resource the resource, such as "GRAIN"
   * @return the part
   */
  public static ActionPart resource(String text, String resource) {
    return new ActionPart(text, Objects.requireNonNull(resource, "resource"));
  }

  /**
   * A break: what comes after it goes on the next line.
   *
   * @return the part
   */
  public static ActionPart lineBreak() {
    return new ActionPart(LINE_BREAK, null);
  }

  /** Returns true if this is a break that starts a new line. */
  public boolean isLineBreak() {
    return resource == null && LINE_BREAK.equals(text);
  }

  /** Returns true if this is an amount of a resource. */
  public boolean isResource() {
    return resource != null;
  }
}
