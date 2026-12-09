package hu.nye.progtech.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BoardRendererTest {

  @Test
  void testRenderDisplaysDynamicExitsLetterColumnsAndOneBasedRows() {
    BoardRenderer renderer = new BoardRenderer();
    Board board = new Board(6, 6, Map.of(
        'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 1, 1),
        'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 4, 2),
        'C', new Vehicle('C', 3, Orientation.VERTICAL, 0, 4)
    ), List.of(
        new Exit(Exit.Side.RIGHT, 1, 'A'),
        new Exit(Exit.Side.LEFT, 4, 'B')
    ));

    String output = renderer.render(board);

    assertTrue(output.contains(" a   b   c   d   e   f"));
    assertTrue(output.contains(" 1 │"));
    assertTrue(output.contains(" 6 │"));
    assertTrue(output.contains("EXIT <=="));
    assertTrue(output.contains("==> EXIT"));
    assertTrue(output.contains("(row 2)"));
    assertTrue(output.contains("(row 5)"));
    assertTrue(output.contains("A"));
    assertTrue(output.contains("B"));
    assertTrue(output.contains("C"));
    assertTrue(output.contains("·"));
    assertTrue(output.contains("[A] Player (Red)"));
    assertTrue(output.contains("[B] Computer/AI (Blue)"));

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    renderer.printBoard(board, new PrintStream(baos, true, StandardCharsets.UTF_8));
    assertTrue(baos.toString(StandardCharsets.UTF_8).contains("EXIT <=="));
    assertDoesNotThrow(() -> renderer.printBoard(board));
  }
}
