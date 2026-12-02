package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GameSaveDaoTest {

    private static final String TEST_URL = "jdbc:h2:mem:rushhour_test;DB_CLOSE_DELAY=-1";
    private GameSaveDao dao;

    @BeforeEach
    void setUp() throws Exception {
        try (Connection conn = DriverManager.getConnection(TEST_URL, "sa", "")) {
            InputStream is = getClass().getResourceAsStream("/createDbScript.txt");
            assertNotNull(is);
            RunScript.execute(conn, new InputStreamReader(is, StandardCharsets.UTF_8));
        }
        dao = new GameSaveDao(TEST_URL, "sa", "", new BoardLoader());
    }

    @Test
    void testListInitialSavedGames() throws Exception {
        var list = dao.listSavedGames();
        assertEquals(2, list.size());
        assertEquals("level1_default", list.get(0).name());
        assertTrue(list.get(0).isPlayerATurn());
    }

    @Test
    void testSaveAndLoadGameById() throws Exception {
        Board board = new Board(6, 6, Map.of(
                'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 2),
                'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 1)
        ));

        dao.saveGame("custom_save", board, false);

        var list = dao.listSavedGames();
        assertEquals(3, list.size());

        int savedId = list.get(2).id();
        var loadedOpt = dao.loadGameById(savedId);
        assertTrue(loadedOpt.isPresent());

        var loaded = loadedOpt.get();
        assertFalse(loaded.isPlayerATurn());
        assertEquals(2, loaded.board().getVehicle('A').getCol());
        assertEquals(1, loaded.board().getVehicle('B').getCol());
    }

    @Test
    void testLoadGameByIdNotFound() throws Exception {
        assertTrue(dao.loadGameById(9999).isEmpty());
    }
}