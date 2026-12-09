package hu.nye.progtech.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameSaveDaoTest {

  private GameSaveDao dao;

  @BeforeEach
  void setUp() throws Exception {
    String testUrl = "jdbc:h2:mem:rushhour_save_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
    try (Connection conn = DriverManager.getConnection(testUrl, "sa", "")) {
      InputStream is = getClass().getResourceAsStream("/createDbScript.txt");
      assertNotNull(is);
      RunScript.execute(conn, new InputStreamReader(is, StandardCharsets.UTF_8));
    }
    dao = new GameSaveDao(testUrl, "sa", "", new BoardLoader());
  }

  @Test
  void testListInitialSavedGames() throws Exception {
    var list = dao.listSavedGames();
    assertEquals(2, list.size());
    assertEquals("level1_default", list.get(0).name());
    assertTrue(list.get(0).playerTurn());
  }

  @Test
  void testSaveAndLoadGameById() throws Exception {
    Board board = new Board(6, 6, Map.of(
        'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 2),
        'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 1)
    ), List.of(
        new Exit(Exit.Side.RIGHT, 2, 'A'),
        new Exit(Exit.Side.LEFT, 3, 'B')
    ));

    dao.saveGame("custom_save", board, false);

    var list = dao.listSavedGames();
    assertEquals(3, list.size());

    int savedId = list.get(2).id();
    var loadedOpt = dao.loadGameById(savedId);
    assertTrue(loadedOpt.isPresent());

    var loaded = loadedOpt.get();
    assertFalse(loaded.playerTurn());
    assertEquals(board, loaded.board());
  }

  @Test
  void testLoadGameByIdNotFound() throws Exception {
    assertTrue(dao.loadGameById(9999).isEmpty());
  }
}
