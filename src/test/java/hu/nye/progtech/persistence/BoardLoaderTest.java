package hu.nye.progtech.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BoardLoaderTest {

  private final BoardLoader loader = new BoardLoader();

  @Test
  void testLoadFromResource() throws IOException {
    Board board = loader.loadFromResource("/level1.txt");

    assertEquals(6, board.getRows());
    assertEquals(6, board.getCols());
    assertEquals(9, board.getVehicles().size());
    assertEquals(2, board.getExits().size());
    assertEquals(Orientation.HORIZONTAL, board.getVehicle('A').getOrientation());
    assertEquals(Orientation.VERTICAL, board.getVehicle('C').getOrientation());
    assertTrue(board.getExitAt(Exit.Side.RIGHT, 2).isPresent());
    assertTrue(board.getExitAt(Exit.Side.LEFT, 3).isPresent());
  }

  @Test
  void testLoadFromResourceOrDefaultFallsBackOnMissingResource() {
    Board loaded = loader.loadFromResourceOrDefault("/level1.txt");
    Board fallback = loader.loadFromResourceOrDefault("/does_not_exist.txt");

    assertEquals(loader.createDefaultBoard(), loaded);
    assertEquals(loader.createDefaultBoard(), fallback);
  }

  @Test
  void testSaveAndLoadFromFileRoundTrip(@TempDir Path tempDir) throws IOException {
    Board original = loader.createDefaultBoard();
    Path savedFile = tempDir.resolve("sub/saved_board.txt");

    loader.saveToFile(original, savedFile);
    Board reloaded = loader.loadFromFile(savedFile);

    assertEquals(original, reloaded);
  }

  @Test
  void testLoadFromFileOrDefaultFallsBackOnMissingOrInvalidFile(@TempDir Path tempDir) {
    Board missingFallback = loader.loadFromFileOrDefault(tempDir.resolve("missing.txt"));
    assertEquals(loader.createDefaultBoard(), missingFallback);

    Board existing = loader.loadFromFileOrDefault(Path.of("src/main/resources/level1.txt"));
    assertEquals(loader.createDefaultBoard(), existing);
  }

  @Test
  void testParseSkipsBlankLines() {
    Board board = loader.parse(List.of(
        "6 6",
        "",
        "EXIT RIGHT 2 A",
        "EXIT LEFT 3 B",
        "A 2 HORIZONTAL 2 1",
        "   ",
        "B 2 HORIZONTAL 3 2"
    ));

    assertEquals(2, board.getVehicles().size());
    assertEquals(2, board.getExits().size());
  }

  @Test
  void testParseValidationErrors() {
    // Empty / null / bad header / invalid dimensions
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of()));
    assertThrows(IllegalArgumentException.class, () -> loader.parse(null));
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of("6")));
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of("0 6")));
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of("6 27")));

    // Missing A or B
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 2 A",
        "A 2 HORIZONTAL 2 1"
    )));

    // Out of bounds vehicle
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 2 A",
        "EXIT LEFT 3 B",
        "A 2 HORIZONTAL 2 5",
        "B 2 HORIZONTAL 3 2"
    )));

    // Overlapping vehicles
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 2 A",
        "EXIT LEFT 3 B",
        "A 2 HORIZONTAL 2 1",
        "B 2 HORIZONTAL 3 2",
        "C 2 VERTICAL 1 2"
    )));

    // Duplicate vehicle symbol
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 2 A",
        "EXIT LEFT 3 B",
        "A 2 HORIZONTAL 2 1",
        "A 2 HORIZONTAL 0 1",
        "B 2 HORIZONTAL 3 2"
    )));

    // Invalid vehicle token count
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "A 2 HORIZONTAL 2"
    )));

    // Missing exits
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "A 2 HORIZONTAL 2 1",
        "B 2 HORIZONTAL 3 2"
    )));

    // Exit out of bounds or bad format
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 9 A",
        "EXIT LEFT 3 B",
        "A 2 HORIZONTAL 2 1",
        "B 2 HORIZONTAL 3 2"
    )));
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 2"
    )));

    // Exit pointing to missing vehicle or mismatched row
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 2 A",
        "EXIT LEFT 3 B",
        "EXIT RIGHT 1 Z",
        "A 2 HORIZONTAL 2 1",
        "B 2 HORIZONTAL 3 2"
    )));
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 1 A",
        "EXIT LEFT 3 B",
        "A 2 HORIZONTAL 2 1",
        "B 2 HORIZONTAL 3 2"
    )));

    // Duplicate exit target or duplicate exit side/row
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 2 A",
        "EXIT LEFT 2 A",
        "EXIT LEFT 3 B",
        "A 2 HORIZONTAL 2 1",
        "B 2 HORIZONTAL 3 2"
    )));
    assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of(
        "6 6",
        "EXIT RIGHT 2 A",
        "EXIT RIGHT 2 B",
        "A 2 HORIZONTAL 2 0",
        "B 2 HORIZONTAL 2 3"
    )));
  }
}
