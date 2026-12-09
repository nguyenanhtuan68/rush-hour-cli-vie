package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data access object for saving and loading Rush Hour games in H2.
 */
public class GameSaveDao {

  private static final Logger LOGGER = LoggerFactory.getLogger(GameSaveDao.class);

  private final String jdbcUrl;
  private final String user;
  private final String password;
  private final BoardLoader boardLoader;

  /**
   * Summary entry of a saved game in the database.
   *
   * @param id database identifier
   * @param name save slot name
   * @param playerTurn whether it is the human player's turn
   */
  public record SavedGameSummary(int id, String name, boolean playerTurn) {}

  /**
   * Loaded game state restored from the database.
   *
   * @param board deserialized board
   * @param playerTurn whether it is the human player's turn
   */
  public record LoadedGame(Board board, boolean playerTurn) {}

  /**
   * Creates a new DAO instance.
   *
   * @param jdbcUrl JDBC connection URL
   * @param user database username
   * @param password database password
   * @param boardLoader loader used to serialize and deserialize boards
   */
  public GameSaveDao(String jdbcUrl, String user, String password, BoardLoader boardLoader) {
    this.jdbcUrl = jdbcUrl;
    this.user = user;
    this.password = password;
    this.boardLoader = boardLoader;
  }

  /**
   * Saves the current game state under the specified unique name.
   *
   * @param name unique save slot name
   * @param board current board state
   * @param playerTurn whether it is player A's turn
   * @throws SQLException if saving fails
   */
  public void saveGame(String name, Board board, boolean playerTurn) throws SQLException {
    String sql =
        "INSERT INTO SavedGameRushHour (NAME, IS_PLAYER_A_TURN, BOARD_DATA) VALUES (?, ?, ?)";
    String boardData = serializeBoard(board);

    try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
        PreparedStatement pst = conn.prepareStatement(sql)) {
      pst.setString(1, name);
      pst.setBoolean(2, playerTurn);
      pst.setString(3, boardData);
      pst.executeUpdate();
      LOGGER.info("Saved game '{}' (playerTurn={})", name, playerTurn);
    }
  }

  /**
   * Lists all saved games ordered by ID.
   *
   * @return list of saved game summaries
   * @throws SQLException if querying fails
   */
  public List<SavedGameSummary> listSavedGames() throws SQLException {
    String sql = "SELECT ID, NAME, IS_PLAYER_A_TURN FROM SavedGameRushHour ORDER BY ID";
    List<SavedGameSummary> result = new ArrayList<>();

    try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        result.add(new SavedGameSummary(
            rs.getInt("ID"),
            rs.getString("NAME"),
            rs.getBoolean("IS_PLAYER_A_TURN")
        ));
      }
    }
    return result;
  }

  /**
   * Loads a saved game by its ID.
   *
   * @param id database ID of the saved game
   * @return optional loaded game, or empty if not found
   * @throws SQLException if querying fails
   */
  public Optional<LoadedGame> loadGameById(int id) throws SQLException {
    String sql = "SELECT IS_PLAYER_A_TURN, BOARD_DATA FROM SavedGameRushHour WHERE ID = ?";

    try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
        PreparedStatement pst = conn.prepareStatement(sql)) {
      pst.setInt(1, id);
      try (ResultSet rs = pst.executeQuery()) {
        if (!rs.next()) {
          LOGGER.warn("Saved game not found for ID: {}", id);
          return Optional.empty();
        }
        boolean playerTurn = rs.getBoolean("IS_PLAYER_A_TURN");
        String boardData = rs.getString("BOARD_DATA");
        List<String> lines = Arrays.asList(boardData.split(";"));
        Board board = boardLoader.parse(lines);
        LOGGER.info("Loaded game ID {} (playerTurn={})", id, playerTurn);
        return Optional.of(new LoadedGame(board, playerTurn));
      }
    }
  }

  String serializeBoard(Board board) {
    return String.join(";", boardLoader.serializeLines(board));
  }
}
