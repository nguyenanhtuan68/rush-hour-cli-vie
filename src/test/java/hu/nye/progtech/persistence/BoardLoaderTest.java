package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardLoaderTest {

    private final BoardLoader loader = new BoardLoader();

    @Test
    void testLoadFromFile() throws IOException {
        Board board = loader.loadFromFile(Path.of("src/main/resources/level1.txt"));

        assertEquals(6, board.getRows());
        assertEquals(6, board.getCols());
        assertEquals(9, board.getVehicles().size());
        assertEquals(Orientation.HORIZONTAL, board.getVehicle('A').getOrientation());
        assertEquals(Orientation.VERTICAL, board.getVehicle('C').getOrientation());
    }

    @Test
    void testParseSkipsBlankLines() {
        Board board = loader.parse(List.of(
                "6 6",
                "",
                "A 2 HORIZONTAL 2 1",
                "   "
        ));

        assertEquals(1, board.getVehicles().size());
        assertNotNull(board.getVehicle('A'));
    }

    @Test
    void testParseEmptyDataThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> loader.parse(List.of()));
        assertThrows(IllegalArgumentException.class, () -> loader.parse(null));
    }
}