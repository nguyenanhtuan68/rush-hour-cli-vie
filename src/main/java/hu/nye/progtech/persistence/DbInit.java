package hu.nye.progtech.persistence;

import org.h2.tools.RunScript;
import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbInit {

    private static final Logger LOGGER = LoggerFactory.getLogger(DbInit.class);
    private static final String JDBC_URL = "jdbc:h2:mem:rushhour;DB_CLOSE_DELAY=-1";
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

    public static void initDb() {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, USER, PASSWORD)) {
            InputStream is = DbInit.class.getResourceAsStream("/createDbScript.txt");
            if (is == null) {
                throw new IllegalStateException("createDbScript.txt not found in resources!");
            }
            RunScript.execute(conn, new InputStreamReader(is, StandardCharsets.UTF_8));
            LOGGER.info("In-memory H2 DB initialized.");
        } catch (SQLException e) {
            LOGGER.error("DB INIT FAILED: {}", e.getMessage());
            return;
        }

        try {
            if (webServer == null) {
                webServer = Server.createWebServer("-web", "-webPort", "8082").start();
                LOGGER.info("H2 Console started at: http://localhost:8082");
            }
        } catch (SQLException e) {
            LOGGER.warn("H2 Console warning (port 8082 may be in use): {}", e.getMessage());
        }
    }

    public static void stopWebServer() {
        if (webServer != null) {
            webServer.stop();
            webServer = null;
            LOGGER.info("H2 Console stopped.");
        }
    }
}
