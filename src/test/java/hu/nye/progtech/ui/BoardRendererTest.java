package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BoardRendererTest {

    @Test
    void testRenderContainsExitsAndVehicles() {
        BoardRenderer renderer = new BoardRenderer();
        Board board = new Board(6, 6, Map.of(
                'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1),
                'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 2),
                'C', new Vehicle('C', 3, Orientation.VERTICAL, 1, 4)
        ));

        String output = renderer.render(board);

        assertTrue(output.contains("EXIT <=="));
        assertTrue(output.contains("==> EXIT"));
        assertTrue(output.contains("A"));
        assertTrue(output.contains("B"));
        assertTrue(output.contains("C"));
        assertTrue(output.contains("·"));
        assertTrue(output.contains("[A] Player (Red)"));
        assertDoesNotThrow(() -> renderer.printBoard(board));
    }
}