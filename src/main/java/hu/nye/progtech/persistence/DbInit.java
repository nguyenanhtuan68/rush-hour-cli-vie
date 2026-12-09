package hu.nye.progtech.persistence;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.h2.tools.RunScript;
import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Initializes the persistent file-based H2 database and optional H2 web console.
 */
public class DbInit {

  private static final Logger LOGGER = LoggerFactory.getLogger(DbInit.class);
  private static final String JDBC_URL = "jdbc:h2:file:./data/rushhour";
  private static final String USER = "sa";
  private static final String PASSWORD = "";
  private static Server webServer;

  public static String getJdbcUrl() {
    return JDBC_URL;
  }

  public static String getUser() {
    return USER;
  }

  public static String getPassword() {
    return PASSWORD;
  }

  /**
   * Initializes the default file-based H2 database and starts the H2 web console.
   */
  public static void initDb() {
    initDb(JDBC_URL, USER, PASSWORD);
  }

  /**
   * Initializes the H2 database at the specified JDBC URL and starts the H2 web console.
   *
   * @param jdbcUrl JDBC connection URL
   * @param user database username
   * @param password database password
   */
  public static void initDb(String jdbcUrl, String user, String password) {
    try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password)) {
      InputStream is = DbInit.class.getResourceAsStream("/createDbScript.txt");
      if (is == null) {
        throw new IllegalStateException("createDbScript.txt not found in resources!");
      }
      RunScript.execute(conn, new InputStreamReader(is, StandardCharsets.UTF_8));
      LOGGER.info("H2 database initialized at {}", jdbcUrl);
    } catch (SQLException e) {
      LOGGER.error("DB INIT FAILED: {}", e.getMessage());
      return;
    }

    if (webServer == null) {
      Server candidate = null;
      try {
        candidate = Server.createWebServer("-web", "-webPort", "8082");
        candidate.start();
        webServer = candidate;
        LOGGER.info("H2 Console started at: http://localhost:8082");
      } catch (SQLException e) {
        if (candidate != null) {
          candidate.stop();
        }
        LOGGER.warn("H2 Console warning (port 8082 may be in use): {}", e.getMessage());
      }
    }
  }

  /**
   * Stops the H2 web console if it is currently running.
   */
  public static void stopWebServer() {
    if (webServer != null) {
      webServer.stop();
      webServer = null;
      LOGGER.info("H2 Console stopped.");
    }
  }
}
