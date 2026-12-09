package hu.nye.progtech.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.UUID;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HighScoreDaoTest {

  private HighScoreDao dao;

  @BeforeEach
  void setUp() throws Exception {
    String testUrl = "jdbc:h2:mem:rushhour_score_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
    try (Connection conn = DriverManager.getConnection(testUrl, "sa", "")) {
      InputStream is = getClass().getResourceAsStream("/createDbScript.txt");
      assertNotNull(is);
      RunScript.execute(conn, new InputStreamReader(is, StandardCharsets.UTF_8));
    }
    dao = new HighScoreDao(testUrl, "sa", "");
  }

  @Test
  void testInitiallyEmptyHighScores() throws Exception {
    assertTrue(dao.getHighScores().isEmpty());
  }

  @Test
  void testRecordWinInsertsIncrementsAndSorts() throws Exception {
    dao.recordWin("Charlie");
    dao.recordWin("Alice");
    dao.recordWin("Bob");
    dao.recordWin("Alice");
    dao.recordWin("Alice");
    dao.recordWin("Bob");

    List<HighScoreDao.PlayerScore> scores = dao.getHighScores();
    assertEquals(3, scores.size());
    assertEquals(new HighScoreDao.PlayerScore("Alice", 3), scores.get(0));
    assertEquals(new HighScoreDao.PlayerScore("Bob", 2), scores.get(1));
    assertEquals(new HighScoreDao.PlayerScore("Charlie", 1), scores.get(2));
  }
}
