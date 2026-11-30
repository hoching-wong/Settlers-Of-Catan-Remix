package catan.usecase.recordwin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RecordWinInputDataTest {

  @Test
  void keepsTheWinnerName() {
    assertEquals("Alice", new RecordWinInputData("Alice").winnerName());
  }

  @Test
  void rejectsNullWinnerName() {
    assertThrows(NullPointerException.class, () -> new RecordWinInputData(null));
  }

  @Test
  void rejectsAnEmptyOrBlankWinnerName() {
    assertThrows(IllegalArgumentException.class, () -> new RecordWinInputData(""));
    assertThrows(IllegalArgumentException.class, () -> new RecordWinInputData("   "));
  }
}
