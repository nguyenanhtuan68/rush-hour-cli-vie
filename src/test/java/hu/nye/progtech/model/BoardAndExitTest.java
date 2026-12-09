package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BoardAndExitTest {

  @Test
  void exitValidationEqualityAndToStringShouldWork() {
    assertThrows(IllegalArgumentException.class, () -> new Exit(null, 2, 'A'));
    assertThrows(IllegalArgumentException.class, () -> new Exit(Exit.Side.RIGHT, -1, 'A'));

    Exit e1 = new Exit(Exit.Side.RIGHT, 2, 'A');
    Exit e2 = new Exit(Exit.Side.RIGHT, 2, 'A');
    Exit e3 = new Exit(Exit.Side.LEFT, 3, 'B');

    assertEquals(e1, e1);
    assertEquals(e1, e2);
    assertEquals(e1.hashCode(), e2.hashCode());
    assertNotEquals(e1, e3);
    assertNotEquals(e1, null);
    assertNotEquals(e1, "exit");
    assertTrue(e1.toString().contains("RIGHT"));
    assertTrue(e1.toString().contains("targetSymbol=A"));
  }

  @Test
  void boardEqualityHashCodeToStringAndExitsShouldWork() {
    assertThrows(IllegalArgumentException.class, () -> new Board(0, 6, Map.of()));
    assertThrows(IllegalArgumentException.class, () -> new Board(6, -1, Map.of()));

    Map<Character, Vehicle> vehicles = Map.of(
        'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1),
        'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 2)
    );
    List<Exit> exits = List.of(
        new Exit(Exit.Side.RIGHT, 2, 'A'),
        new Exit(Exit.Side.LEFT, 3, 'B')
    );

    Board b1 = new Board(6, 6, vehicles, exits);
    Board b2 = new Board(6, 6, vehicles, exits);
    Board b3 = b1.withUpdatedVehicle(new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 2));

    assertEquals(b1, b1);
    assertEquals(b1, b2);
    assertEquals(b1.hashCode(), b2.hashCode());
    assertNotEquals(b1, b3);
    assertNotEquals(b1, null);
    assertNotEquals(b1, "board");
    assertTrue(b1.toString().contains("rows=6"));
    assertTrue(b1.toString().contains("exits="));
    assertTrue(b1.getExitForVehicle('A').isPresent());
    assertTrue(b1.getExitForVehicle('Z').isEmpty());
    assertTrue(b1.getExitAt(Exit.Side.RIGHT, 2).isPresent());
    assertTrue(b1.getExitAt(Exit.Side.LEFT, 2).isEmpty());
  }
}
