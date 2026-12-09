package hu.nye.progtech.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data access object for persisting and querying player win counts in the PlayerScore table.
 */
public class HighScoreDao {

  private static final Logger LOGGER = LoggerFactory.getLogger(HighScoreDao.class);

  private final String jdbcUrl;
  private final String user;
  private final String password;

  /**
   * Immutable score entry for a player.
   *
   * @param playerName player's display name
   * @param wins total number of wins
   */
  public record PlayerScore(String playerName, int wins) {}

  /**
   * Creates a new high score DAO.
   *
   * @param jdbcUrl JDBC connection URL
   * @param user database username
   * @param password database password
   */
  public HighScoreDao(String jdbcUrl, String user, String password) {
    this.jdbcUrl = jdbcUrl;
    this.user = user;
    this.password = password;
  }

  /**
   * Records a win for the given player, inserting a new row or incrementing the existing win count.
   *
   * @param playerName winner's name
   * @throws SQLException if updating the database fails
   */
  public void recordWin(String playerName) throws SQLException {
    String updateSql = "UPDATE PlayerScore SET WINS = WINS + 1 WHERE PLAYER_NAME = ?";
    String insertSql = "INSERT INTO PlayerScore (PLAYER_NAME, WINS) VALUES (?, 1)";

    try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
        PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
      updateStmt.setString(1, playerName);
      int updated = updateStmt.executeUpdate();
      if (updated == 0) {
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
          insertStmt.setString(1, playerName);
          insertStmt.executeUpdate();
        }
      }
      LOGGER.info("Recorded win for player '{}'", playerName);
    }
  }

  /**
   * Retrieves all player scores sorted by wins descending, then player name ascending.
   *
   * @return sorted list of player scores
   * @throws SQLException if querying fails
   */
  public List<PlayerScore> getHighScores() throws SQLException {
    String sql = "SELECT PLAYER_NAME, WINS FROM PlayerScore ORDER BY WINS DESC, PLAYER_NAME ASC";
    List<PlayerScore> scores = new ArrayList<>();

    try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery()) {
      while (rs.next()) {
        scores.add(new PlayerScore(rs.getString("PLAYER_NAME"), rs.getInt("WINS")));
      }
    }
    return scores;
  }
}
