package catan.interfaceadapter.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ActionPartTest {

  @Test
  void wordsHaveNoResource() {
    ActionPart part = ActionPart.words("Ann ended their turn.");

    assertEquals("Ann ended their turn.", part.text());
    assertNull(part.resource());
    assertFalse(part.isResource());
  }

  @Test
  void anAmountKeepsItsResourceForTheSymbol() {
    ActionPart part = ActionPart.resource("2 Grain", "GRAIN");

    assertEquals("2 Grain", part.text());
    assertEquals("GRAIN", part.resource());
    assertTrue(part.isResource());
  }

  @Test
  void aLineBreakIsNeitherWordsNorAnAmount() {
    ActionPart part = ActionPart.lineBreak();

    assertTrue(part.isLineBreak());
    assertFalse(part.isResource());
    assertFalse(ActionPart.words("Ann rolled a 6.").isLineBreak());
    assertFalse(ActionPart.resource("1 Ore", "ORE").isLineBreak());
  }

  @Test
  void textIsRequired() {
    assertThrows(NullPointerException.class, () -> ActionPart.words(null));
    assertThrows(NullPointerException.class, () -> ActionPart.resource(null, "ORE"));
  }

  @Test
  void anAmountNeedsItsResource() {
    assertThrows(NullPointerException.class, () -> ActionPart.resource("1 Ore", null));
  }
}
