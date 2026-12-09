package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads, validates, and serializes Rush Hour board configurations from files or classpath
 * resources.
 */
public class BoardLoader {

  private static final Logger LOGGER = LoggerFactory.getLogger(BoardLoader.class);
  private static final int MAX_COLS = 26;

  /**
   * Loads and validates a board from a classpath resource.
   *
   * @param resourcePath classpath resource path (for example, {@code "/level1.txt"})
   * @return the loaded {@link Board}
   * @throws IOException if the resource cannot be found or read
   */
  public Board loadFromResource(String resourcePath) throws IOException {
    try (InputStream is = BoardLoader.class.getResourceAsStream(resourcePath)) {
      if (is == null) {
        throw new IOException("Board resource not found: " + resourcePath);
      }
      try (BufferedReader reader =
          new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
        List<String> lines = reader.lines().toList();
        return parse(lines);
      }
    }
  }

  /**
   * Loads a board from a classpath resource, falling back to the default board if missing or
   * invalid.
   *
   * @param resourcePath classpath resource path
   * @return the loaded board or the built-in default board
   */
  public Board loadFromResourceOrDefault(String resourcePath) {
    try {
      return loadFromResource(resourcePath);
    } catch (IOException | IllegalArgumentException e) {
      LOGGER.warn("Failed to load board resource '{}': {}. Using default board.",
          resourcePath, e.getMessage());
      return createDefaultBoard();
    }
  }

  /**
   * Loads and validates a board from a filesystem path.
   *
   * @param filePath path to the text board file
   * @return the loaded {@link Board}
   * @throws IOException if the file cannot be read
   */
  public Board loadFromFile(Path filePath) throws IOException {
    List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
    return parse(lines);
  }

  /**
   * Loads a board from a file, falling back to the default board if missing or invalid.
   *
   * @param filePath path to the text board file
   * @return the loaded board or the built-in default board
   */
  public Board loadFromFileOrDefault(Path filePath) {
    try {
      return loadFromFile(filePath);
    } catch (IOException | IllegalArgumentException e) {
      LOGGER.warn("Failed to load board file '{}': {}. Using default board.",
          filePath, e.getMessage());
      return createDefaultBoard();
    }
  }

  /**
   * Saves a board to a plain-text file.
   *
   * @param board board to serialize
   * @param filePath destination file path
   * @throws IOException if writing fails
   */
  public void saveToFile(Board board, Path filePath) throws IOException {
    Path parent = filePath.getParent();
    if (parent != null) {
      Files.createDirectories(parent);
    }
    Files.write(filePath, serializeLines(board), StandardCharsets.UTF_8);
    LOGGER.info("Saved board to file '{}'", filePath);
  }

  /**
   * Serializes a board into text lines compatible with {@link #parse(List)}.
   *
   * @param board board to serialize
   * @return list of text lines representing the board
   */
  public List<String> serializeLines(Board board) {
    List<String> lines = new ArrayList<>();
    lines.add(board.getRows() + " " + board.getCols());

    board.getExits().stream()
        .sorted(Comparator.comparingInt(Exit::getTargetSymbol))
        .forEach(exit -> lines.add(String.format("EXIT %s %d %c",
            exit.getSide().name(), exit.getRow(), exit.getTargetSymbol())));

    board.getVehicles().values().stream()
        .sorted(Comparator.comparingInt(Vehicle::getSymbol))
        .forEach(v -> lines.add(String.format("%c %d %s %d %d",
            v.getSymbol(),
            v.getLength(),
            v.getOrientation().name(),
            v.getRow(),
            v.getCol())));

    return lines;
  }

  /**
   * Parses and validates a board from text lines.
   *
   * @param lines non-empty list of board definition lines
   * @return validated {@link Board}
   */
  public Board parse(List<String> lines) {
    if (lines == null || lines.isEmpty()) {
      throw new IllegalArgumentException("Board data is empty!");
    }

    String[] sizeParts = lines.get(0).trim().split("\\s+");
    if (sizeParts.length != 2) {
      throw new IllegalArgumentException("Board header must contain rows and cols");
    }

    int rows = Integer.parseInt(sizeParts[0]);
    int cols = Integer.parseInt(sizeParts[1]);
    if (rows <= 0 || cols <= 0 || cols > MAX_COLS) {
      throw new IllegalArgumentException("Invalid board dimensions: " + rows + "x" + cols);
    }

    Map<Character, Vehicle> vehicles = new HashMap<>();
    List<Exit> exits = new ArrayList<>();

    for (int i = 1; i < lines.size(); i++) {
      String line = lines.get(i).trim();
      if (line.isEmpty()) {
        continue;
      }

      String[] parts = line.split("\\s+");
      if ("EXIT".equalsIgnoreCase(parts[0])) {
        exits.add(parseExit(parts, rows));
      } else {
        Vehicle vehicle = parseVehicle(parts);
        if (vehicles.containsKey(vehicle.getSymbol())) {
          throw new IllegalArgumentException("Duplicate vehicle symbol: " + vehicle.getSymbol());
        }
        vehicles.put(vehicle.getSymbol(), vehicle);
      }
    }

    validateVehicles(rows, cols, vehicles);
    validateExits(vehicles, exits);

    return new Board(rows, cols, vehicles, exits);
  }

  /**
   * Creates the built-in default 6x6 board.
   *
   * @return default valid {@link Board}
   */
  public Board createDefaultBoard() {
    Map<Character, Vehicle> vehicles = new HashMap<>();
    vehicles.put('A', new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1));
    vehicles.put('B', new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 2));
    vehicles.put('C', new Vehicle('C', 3, Orientation.VERTICAL, 1, 4));
    vehicles.put('D', new Vehicle('D', 2, Orientation.VERTICAL, 0, 0));
    vehicles.put('E', new Vehicle('E', 3, Orientation.HORIZONTAL, 0, 1));
    vehicles.put('F', new Vehicle('F', 2, Orientation.VERTICAL, 3, 0));
    vehicles.put('G', new Vehicle('G', 3, Orientation.HORIZONTAL, 4, 2));
    vehicles.put('H', new Vehicle('H', 2, Orientation.HORIZONTAL, 5, 0));
    vehicles.put('I', new Vehicle('I', 2, Orientation.VERTICAL, 0, 5));

    List<Exit> exits = List.of(
        new Exit(Exit.Side.RIGHT, 2, 'A'),
        new Exit(Exit.Side.LEFT, 3, 'B')
    );

    return new Board(6, 6, vehicles, exits);
  }

  private Exit parseExit(String[] parts, int rows) {
    if (parts.length != 4 || parts[3].length() != 1) {
      throw new IllegalArgumentException("Invalid EXIT definition");
    }
    Exit.Side side = Exit.Side.valueOf(parts[1].toUpperCase());
    int row = Integer.parseInt(parts[2]);
    if (row < 0 || row >= rows) {
      throw new IllegalArgumentException("Exit row out of bounds: " + row);
    }
    char targetSymbol = Character.toUpperCase(parts[3].charAt(0));
    return new Exit(side, row, targetSymbol);
  }

  private Vehicle parseVehicle(String[] parts) {
    if (parts.length != 5 || parts[0].length() != 1) {
      throw new IllegalArgumentException("Invalid vehicle definition");
    }
    char symbol = Character.toUpperCase(parts[0].charAt(0));
    int length = Integer.parseInt(parts[1]);
    Orientation orientation = Orientation.valueOf(parts[2].toUpperCase());
    int row = Integer.parseInt(parts[3]);
    int col = Integer.parseInt(parts[4]);
    return new Vehicle(symbol, length, orientation, row, col);
  }

  private void validateVehicles(int rows, int cols, Map<Character, Vehicle> vehicles) {
    if (!vehicles.containsKey('A') || !vehicles.containsKey('B')) {
      throw new IllegalArgumentException("Board must contain both target vehicles A and B");
    }

    boolean[][] occupied = new boolean[rows][cols];
    for (Vehicle v : vehicles.values()) {
      for (int step = 0; step < v.getLength(); step++) {
        int r = v.getOrientation() == Orientation.VERTICAL ? v.getRow() + step : v.getRow();
        int c = v.getOrientation() == Orientation.HORIZONTAL ? v.getCol() + step : v.getCol();
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
          throw new IllegalArgumentException(
              "Vehicle '" + v.getSymbol() + "' is out of board bounds");
        }
        if (occupied[r][c]) {
          throw new IllegalArgumentException(
              "Vehicles overlap at (" + r + ", " + c + ")");
        }
        occupied[r][c] = true;
      }
    }
  }

  private void validateExits(Map<Character, Vehicle> vehicles, List<Exit> exits) {
    Set<Character> seenTargets = new HashSet<>();
    Set<String> seenPositions = new HashSet<>();

    for (Exit exit : exits) {
      Vehicle target = vehicles.get(exit.getTargetSymbol());
      if (target == null) {
        throw new IllegalArgumentException(
            "Exit references missing vehicle: " + exit.getTargetSymbol());
      }
      if (target.getOrientation() != Orientation.HORIZONTAL || target.getRow() != exit.getRow()) {
        throw new IllegalArgumentException(
            "Exit for vehicle '" + exit.getTargetSymbol() + "' does not match its row/orientation");
      }
      if (!seenTargets.add(exit.getTargetSymbol())) {
        throw new IllegalArgumentException(
            "Duplicate exit for vehicle: " + exit.getTargetSymbol());
      }
      if (!seenPositions.add(exit.getSide() + ":" + exit.getRow())) {
        throw new IllegalArgumentException(
            "Duplicate exit at " + exit.getSide() + " row " + exit.getRow());
      }
    }

    if (!seenTargets.contains('A') || !seenTargets.contains('B')) {
      throw new IllegalArgumentException("Board must define exits for both A and B");
    }
  }
}
