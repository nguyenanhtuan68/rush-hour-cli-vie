package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class GameSaveDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameSaveDao.class);

    private final String jdbcUrl;
    private final String user;
    private final String password;
    private final BoardLoader boardLoader;

    public record SavedGameSummary(int id, String name, boolean isPlayerATurn) {}

    public record LoadedGame(Board board, boolean isPlayerATurn) {}

    public GameSaveDao(String jdbcUrl, String user, String password, BoardLoader boardLoader) {
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
        this.boardLoader = boardLoader;
    }

    public void saveGame(String name, Board board, boolean isPlayerATurn) throws SQLException {
        String sql = "INSERT INTO SavedGameRushHour (NAME, IS_PLAYER_A_TURN, BOARD_DATA) VALUES (?, ?, ?)";
        String boardData = serializeBoard(board);

        try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setBoolean(2, isPlayerATurn);
            pst.setString(3, boardData);
            pst.executeUpdate();
            LOGGER.info("Saved game '{}' (isPlayerATurn={})", name, isPlayerATurn);
        }
    }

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
                boolean isPlayerATurn = rs.getBoolean("IS_PLAYER_A_TURN");
                String boardData = rs.getString("BOARD_DATA");
                List<String> lines = Arrays.asList(boardData.split(";"));
                Board board = boardLoader.parse(lines);
                LOGGER.info("Loaded game ID {} (isPlayerATurn={})", id, isPlayerATurn);
                return Optional.of(new LoadedGame(board, isPlayerATurn));
            }
        }
    }

    String serializeBoard(Board board) {
        String header = board.getRows() + " " + board.getCols();
        String vehicleLines = board.getVehicles().values().stream()
                .sorted(Comparator.comparingInt(Vehicle::getSymbol))
                .map(v -> String.format("%c %d %s %d %d",
                        v.getSymbol(),
                        v.getLength(),
                        v.getOrientation().name(),
                        v.getRow(),
                        v.getCol()))
                .collect(Collectors.joining(";"));
        return header + ";" + vehicleLines;
    }
}
