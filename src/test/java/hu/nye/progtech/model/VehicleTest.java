package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VehicleTest {

  @Test
  void constructorShouldThrowWhenInvalidArguments() {
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle('X', 1, Orientation.HORIZONTAL, 0, 0));
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle('Y', 0, Orientation.VERTICAL, 1, 1));
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle('Z', 2, null, 0, 0));
  }

  @Test
  void vehicleMethodsEqualityAndToStringShouldWorkProperly() {
    Vehicle v1 = new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1);
    Vehicle v2 = new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1);
    Vehicle moved = v1.withPosition(2, 2);

    assertTrue(v1.isPlayerTarget());
    assertFalse(v1.isAiTarget());
    assertTrue(v1.isOccupying(2, 2));
    assertFalse(v1.isOccupying(0, 0));
    assertEquals(v1, v1);
    assertEquals(v1, v2);
    assertEquals(v1.hashCode(), v2.hashCode());
    assertNotEquals(v1, moved);
    assertNotEquals(v1, null);
    assertNotEquals(v1, "not-a-vehicle");
    assertTrue(v1.toString().contains("symbol=A"));
    assertTrue(v1.toString().contains("HORIZONTAL"));
  }
}
