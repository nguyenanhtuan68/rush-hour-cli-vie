package hu.nye.progtech.persistence;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.ServerSocket;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DbInitTest {

  @AfterEach
  void tearDown() {
    DbInit.stopWebServer();
  }

  @Test
  void testConstructorAndFileBasedGetters() {
    assertNotNull(new DbInit());
    assertNotNull(DbInit.getJdbcUrl());
    assertTrue(DbInit.getJdbcUrl().startsWith("jdbc:h2:file:"));
    assertNotNull(DbInit.getUser());
    assertNotNull(DbInit.getPassword());
  }

  @Test
  void testInitDbPersistsDataAcrossRuns(@TempDir Path tempDir) throws Exception {
    String fileJdbcUrl = "jdbc:h2:file:" + tempDir.resolve("rushhour_test").toAbsolutePath();

    assertDoesNotThrow(DbInit::stopWebServer);
    assertDoesNotThrow(() -> DbInit.initDb(fileJdbcUrl, "sa", ""));

    HighScoreDao scoreDao = new HighScoreDao(fileJdbcUrl, "sa", "");
    scoreDao.recordWin("Alice");

    // Re-running initDb should preserve existing persisted scores and cover webServer != null
    assertDoesNotThrow(() -> DbInit.initDb(fileJdbcUrl, "sa", ""));
    assertEquals(1, scoreDao.getHighScores().size());
    assertEquals("Alice", scoreDao.getHighScores().get(0).playerName());
    assertEquals(1, scoreDao.getHighScores().get(0).wins());

    assertDoesNotThrow(DbInit::stopWebServer);
  }

  @Test
  void testInitDbWhenPort8082IsBusy(@TempDir Path tempDir) throws Exception {
    String fileJdbcUrl = "jdbc:h2:file:" + tempDir.resolve("rushhour_busy").toAbsolutePath();
    try (ServerSocket ignored = new ServerSocket(8082)) {
      assertDoesNotThrow(() -> DbInit.initDb(fileJdbcUrl, "sa", ""));
    }
  }

  @Test
  void testInitDbHandlesInvalidJdbcUrlGracefully() {
    assertDoesNotThrow(() -> DbInit.initDb("jdbc:invalid:url", "sa", ""));
  }
}
