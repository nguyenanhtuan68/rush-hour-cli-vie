package hu.nye.progtech;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.persistence.BoardLoader;
import hu.nye.progtech.persistence.GameSaveDao;
import hu.nye.progtech.persistence.HighScoreDao;
import hu.nye.progtech.service.AiService;
import hu.nye.progtech.service.MoveService;
import hu.nye.progtech.ui.BoardRenderer;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Coordinates the Rush Hour CLI game loop, command handling, persistence, and win tracking.
 */
public class Game {

  private static final String DEFAULT_LEVEL_RESOURCE = "/level1.txt";
  private static final String COMPUTER_NAME = "Computer";
  private static final Pattern COORD_PATTERN = Pattern.compile("^[a-zA-Z]\\d+$");

  private final BoardLoader boardLoader;
  private final GameSaveDao saveDao;
  private final HighScoreDao highScoreDao;
  private final BoardRenderer renderer;
  private final MoveService moveService;
  private final AiService aiService;
  private final Scanner scanner;
  private final PrintStream out;

  /**
   * Creates a new game instance with injected dependencies and I/O streams.
   *
   * @param boardLoader loader for reading and saving text board files
   * @param saveDao DAO for saving and loading games in H2
   * @param highScoreDao DAO for tracking player win counts
   * @param renderer renderer for printing the board
   * @param moveService service for move validation and win detection
   * @param aiService service for computer moves
   * @param scanner input scanner for CLI commands
   * @param out output stream for CLI messages
   */
  public Game(
      BoardLoader boardLoader,
      GameSaveDao saveDao,
      HighScoreDao highScoreDao,
      BoardRenderer renderer,
      MoveService moveService,
      AiService aiService,
      Scanner scanner,
      PrintStream out) {
    this.boardLoader = boardLoader;
    this.saveDao = saveDao;
    this.highScoreDao = highScoreDao;
    this.renderer = renderer;
    this.moveService = moveService;
    this.aiService = aiService;
    this.scanner = scanner;
    this.out = out;
  }

  /**
   * Starts the interactive Rush Hour game loop.
   */
  public void start() {
    Board board = boardLoader.loadFromResourceOrDefault(DEFAULT_LEVEL_RESOURCE);
    String playerName = askPlayerName();
    boolean playerTurn = true;

    printWelcome(playerName);

    while (true) {
      renderer.printBoard(board, out);

      if (!playerTurn) {
        out.println("Computer [B] is thinking...");
        Optional<AiService.AiMoveResult> aiMoveOpt = aiService.makeRandomMove(board);
        if (aiMoveOpt.isEmpty()) {
          out.println("Computer has no legal moves left and passes its turn.\n");
          playerTurn = true;
          continue;
        }

        AiService.AiMoveResult aiMove = aiMoveOpt.get();
        board = aiMove.newBoard();
        String targetLabel = formatCoordinate(board, aiMove.targetRow(), aiMove.targetCol());
        out.printf(">> Computer moved vehicle [%c] to %s%n%n",
            aiMove.vehicleSymbol(), targetLabel);
      } else {
        out.print(playerName + " [A] (Red) turn > Enter command: ");
        if (!scanner.hasNextLine()) {
          break;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
          continue;
        }

        if ("exit".equalsIgnoreCase(input)) {
          out.println("Game exited. Goodbye!");
          break;
        }

        String lower = input.toLowerCase();
        if ("list".equals(lower)) {
          handleList();
          continue;
        }

        if ("scores".equals(lower) || "highscores".equals(lower)) {
          handleScores();
          continue;
        }

        if (lower.startsWith("savefile")) {
          handleSaveFile(input, board);
          continue;
        }

        if (lower.startsWith("loadfile")) {
          Optional<Board> loadedFileOpt = handleLoadFile(input);
          if (loadedFileOpt.isPresent()) {
            board = loadedFileOpt.get();
          }
          continue;
        }

        if (lower.startsWith("save")) {
          handleSave(input, board, playerTurn);
          continue;
        }

        if (lower.startsWith("load")) {
          Optional<GameSaveDao.LoadedGame> loadedOpt = handleLoad(input);
          if (loadedOpt.isPresent()) {
            board = loadedOpt.get().board();
            playerTurn = loadedOpt.get().playerTurn();
          }
          continue;
        }

        Optional<Board> nextBoardOpt = handlePlayerMove(input, board);
        if (nextBoardOpt.isEmpty()) {
          continue;
        }
        board = nextBoardOpt.get();
      }

      if (checkAndHandleWin(board, playerName)) {
        break;
      }

      playerTurn = !playerTurn;
    }
  }

  private String askPlayerName() {
    out.print("Enter your name: ");
    if (!scanner.hasNextLine()) {
      return "Player";
    }
    String name = scanner.nextLine().trim();
    return name.isEmpty() ? "Player" : name;
  }

  private void printWelcome(String playerName) {
    out.println("\n=== WELCOME TO RUSH HOUR CLI, " + playerName + "! ===");
    out.println("Move (coord) : <Vehicle> <col><row> (e.g., A c3 or C e4)");
    out.println("Move (dir)   : <Vehicle> <U/D/L/R> [Steps] (e.g., A R 2 or B L 1)");
    out.println("File commands: savefile <path> | loadfile <path>");
    out.println("DB commands  : list | save <name> | load <id> | scores");
    out.println("Exit command : exit\n");
  }

  private Optional<Board> handlePlayerMove(String input, Board board) {
    String[] parts = input.split("\\s+");
    if (parts.length < 2 || parts.length > 3 || parts[0].length() != 1) {
      out.println(">> Invalid syntax! Use: <Vehicle> <col><row> (e.g., A c3)"
          + " or <Vehicle> <U/D/L/R> [Steps] (e.g., A R 1)\n");
      return Optional.empty();
    }

    char symbol = Character.toUpperCase(parts[0].charAt(0));
    Vehicle vehicle = board.getVehicle(symbol);
    if (vehicle == null) {
      out.println(">> Vehicle '" + symbol + "' not found on the board!\n");
      return Optional.empty();
    }

    int targetRow;
    int targetCol;
    if (parts.length == 2 && COORD_PATTERN.matcher(parts[1]).matches()) {
      targetCol = Character.toLowerCase(parts[1].charAt(0)) - 'a';
      targetRow = Integer.parseInt(parts[1].substring(1)) - 1;
    } else {
      Optional<int[]> targetOpt = parseDirectionMove(vehicle, parts);
      if (targetOpt.isEmpty()) {
        return Optional.empty();
      }
      targetRow = targetOpt.get()[0];
      targetCol = targetOpt.get()[1];
    }

    Optional<Board> nextBoardOpt = moveService.moveVehicle(board, vehicle, targetRow, targetCol);
    if (nextBoardOpt.isEmpty()) {
      out.println(">> Illegal move (blocked, wrong direction, or out of bounds)!\n");
    }
    return nextBoardOpt;
  }

  private Optional<int[]> parseDirectionMove(Vehicle vehicle, String[] parts) {
    String dir = parts[1].toUpperCase();
    int steps = 1;
    if (parts.length == 3) {
      try {
        steps = Integer.parseInt(parts[2]);
        if (steps <= 0) {
          out.println(">> Number of steps must be greater than 0!\n");
          return Optional.empty();
        }
      } catch (NumberFormatException e) {
        out.println(">> Number of steps must be an integer!\n");
        return Optional.empty();
      }
    }

    int targetRow = vehicle.getRow();
    int targetCol = vehicle.getCol();
    switch (dir) {
      case "U" -> targetRow -= steps;
      case "D" -> targetRow += steps;
      case "L" -> targetCol -= steps;
      case "R" -> targetCol += steps;
      default -> {
        out.println(">> Invalid direction! Use U, D, L, R or coordinate like c3.\n");
        return Optional.empty();
      }
    }
    return Optional.of(new int[] {targetRow, targetCol});
  }

  private boolean checkAndHandleWin(Board board, String playerName) {
    Vehicle carA = board.getVehicle('A');
    if (carA != null && moveService.isGameWon(board, carA)) {
      renderer.printBoard(board, out);
      out.println("CONGRATULATIONS! " + playerName + " [A] escaped the board and WON!");
      recordWinSafely(playerName);
      return true;
    }

    Vehicle carB = board.getVehicle('B');
    if (carB != null && moveService.isGameWon(board, carB)) {
      renderer.printBoard(board, out);
      out.println("GAME OVER! Computer [B] escaped the board and WON!");
      recordWinSafely(COMPUTER_NAME);
      return true;
    }

    return false;
  }

  private void recordWinSafely(String winnerName) {
    try {
      highScoreDao.recordWin(winnerName);
    } catch (SQLException e) {
      out.println(">> Failed to record high score: " + e.getMessage());
    }
  }

  private String formatCoordinate(Board board, int row, int col) {
    if (col < 0 || col >= board.getCols()) {
      return "EXIT (row " + (row + 1) + ")";
    }
    char colLetter = (char) ('a' + col);
    return "" + colLetter + (row + 1);
  }

  private void handleList() {
    try {
      List<GameSaveDao.SavedGameSummary> saves = saveDao.listSavedGames();
      out.println("\n--- Saved Games in H2 Database ---");
      if (saves.isEmpty()) {
        out.println("(no saved games)");
      } else {
        for (GameSaveDao.SavedGameSummary s : saves) {
          out.printf("  ID: %-3d | Name: %-20s | Turn: %s%n",
              s.id(), s.name(), s.playerTurn() ? "Player [A]" : "Computer [B]");
        }
      }
      out.println("----------------------------------\n");
    } catch (SQLException e) {
      out.println(">> Failed to list saved games: " + e.getMessage() + "\n");
    }
  }

  private void handleScores() {
    try {
      List<HighScoreDao.PlayerScore> scores = highScoreDao.getHighScores();
      out.println("\n--- High Scores ---");
      if (scores.isEmpty()) {
        out.println("(no scores recorded yet)");
      } else {
        int rank = 1;
        for (HighScoreDao.PlayerScore score : scores) {
          out.printf("  %2d. %-20s | Wins: %d%n", rank++, score.playerName(), score.wins());
        }
      }
      out.println("-------------------\n");
    } catch (SQLException e) {
      out.println(">> Failed to load high scores: " + e.getMessage() + "\n");
    }
  }

  private void handleSave(String input, Board board, boolean playerTurn) {
    String[] parts = input.split("\\s+", 2);
    if (parts.length < 2 || parts[1].isBlank()) {
      out.println(">> Usage: save <name>\n");
      return;
    }
    String name = parts[1].trim();
    try {
      saveDao.saveGame(name, board, playerTurn);
      out.println(">> Game saved successfully as '" + name + "'!\n");
    } catch (SQLException e) {
      out.println(">> Failed to save game (name might already exist): " + e.getMessage() + "\n");
    }
  }

  private Optional<GameSaveDao.LoadedGame> handleLoad(String input) {
    String[] parts = input.split("\\s+", 2);
    if (parts.length < 2 || parts[1].isBlank()) {
      out.println(">> Usage: load <id>\n");
      return Optional.empty();
    }
    try {
      int id = Integer.parseInt(parts[1].trim());
      Optional<GameSaveDao.LoadedGame> loaded = saveDao.loadGameById(id);
      if (loaded.isEmpty()) {
        out.println(">> No saved game found with ID " + id + ".\n");
      } else {
        out.println(">> Loaded saved game ID " + id + "!\n");
      }
      return loaded;
    } catch (NumberFormatException e) {
      out.println(">> Invalid ID! Please enter an integer.\n");
      return Optional.empty();
    } catch (SQLException e) {
      out.println(">> Failed to load game: " + e.getMessage() + "\n");
      return Optional.empty();
    }
  }

  private void handleSaveFile(String input, Board board) {
    String[] parts = input.split("\\s+", 2);
    if (parts.length < 2 || parts[1].isBlank()) {
      out.println(">> Usage: savefile <path>\n");
      return;
    }
    Path filePath = Path.of(parts[1].trim());
    try {
      boardLoader.saveToFile(board, filePath);
      out.println(">> Board saved to file '" + filePath + "'!\n");
    } catch (IOException e) {
      out.println(">> Failed to save board file: " + e.getMessage() + "\n");
    }
  }

  private Optional<Board> handleLoadFile(String input) {
    String[] parts = input.split("\\s+", 2);
    if (parts.length < 2 || parts[1].isBlank()) {
      out.println(">> Usage: loadfile <path>\n");
      return Optional.empty();
    }
    Path filePath = Path.of(parts[1].trim());
    try {
      Board loaded = boardLoader.loadFromFile(filePath);
      out.println(">> Board loaded from file '" + filePath + "'!\n");
      return Optional.of(loaded);
    } catch (IOException | IllegalArgumentException e) {
      out.println(">> Failed to load board file: " + e.getMessage() + "\n");
      return Optional.empty();
    }
  }
}
