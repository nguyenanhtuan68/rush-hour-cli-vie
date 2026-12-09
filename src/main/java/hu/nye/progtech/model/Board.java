package hu.nye.progtech.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Represents an immutable Rush Hour board state including dimensions, vehicles, and exits.
 */
public final class Board {

  private final int rows;
  private final int cols;
  private final Map<Character, Vehicle> vehicles;
  private final List<Exit> exits;

  /**
   * Creates a new immutable board with no exits.
   *
   * @param rows number of rows
   * @param cols number of columns
   * @param vehicles map of vehicles keyed by symbol
   */
  public Board(int rows, int cols, Map<Character, Vehicle> vehicles) {
    this(rows, cols, vehicles, List.of());
  }

  /**
   * Creates a new immutable board with vehicles and exit gates.
   *
   * @param rows number of rows
   * @param cols number of columns
   * @param vehicles map of vehicles keyed by symbol
   * @param exits list of exits on the board edges
   */
  public Board(int rows, int cols, Map<Character, Vehicle> vehicles, List<Exit> exits) {
    if (rows <= 0 || cols <= 0) {
      throw new IllegalArgumentException("Board dimensions must be positive");
    }
    this.rows = rows;
    this.cols = cols;
    this.vehicles = Map.copyOf(vehicles);
    this.exits = List.copyOf(exits);
  }

  public int getRows() {
    return rows;
  }

  public int getCols() {
    return cols;
  }

  public Map<Character, Vehicle> getVehicles() {
    return vehicles;
  }

  public List<Exit> getExits() {
    return exits;
  }

  public Vehicle getVehicle(char symbol) {
    return vehicles.get(symbol);
  }

  /**
   * Finds the exit associated with the given vehicle symbol, if any.
   *
   * @param symbol vehicle symbol
   * @return optional matching exit
   */
  public Optional<Exit> getExitForVehicle(char symbol) {
    for (Exit exit : exits) {
      if (exit.getTargetSymbol() == symbol) {
        return Optional.of(exit);
      }
    }
    return Optional.empty();
  }

  /**
   * Finds an exit at the specified board side and row, if any.
   *
   * @param side side of the board
   * @param row zero-based row index
   * @return optional matching exit
   */
  public Optional<Exit> getExitAt(Exit.Side side, int row) {
    for (Exit exit : exits) {
      if (exit.getSide() == side && exit.getRow() == row) {
        return Optional.of(exit);
      }
    }
    return Optional.empty();
  }

  /**
   * Checks whether the given coordinates lie within the board bounds.
   *
   * @param r zero-based row index
   * @param c zero-based column index
   * @return {@code true} if inside the board
   */
  public boolean isInsideBoard(int r, int c) {
    return 0 <= r && r < rows && 0 <= c && c < cols;
  }

  /**
   * Checks whether no vehicle currently occupies the specified cell.
   *
   * @param r zero-based row index
   * @param c zero-based column index
   * @return {@code true} if the cell is empty
   */
  public boolean isCellEmpty(int r, int c) {
    for (Vehicle v : vehicles.values()) {
      if (v.isOccupying(r, c)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Returns a new board with the specified vehicle added or updated.
   *
   * @param updatedVehicle updated vehicle instance
   * @return a new immutable {@link Board}
   */
  public Board withUpdatedVehicle(Vehicle updatedVehicle) {
    Map<Character, Vehicle> newVehicles = new HashMap<>(this.vehicles);
    newVehicles.put(updatedVehicle.getSymbol(), updatedVehicle);
    return new Board(this.rows, this.cols, newVehicles, this.exits);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Board board = (Board) o;
    return rows == board.rows
        && cols == board.cols
        && Objects.equals(vehicles, board.vehicles)
        && Objects.equals(exits, board.exits);
  }

  @Override
  public int hashCode() {
    return Objects.hash(rows, cols, vehicles, exits);
  }

  @Override
  public String toString() {
    return "Board{"
        + "rows=" + rows
        + ", cols=" + cols
        + ", vehicles=" + vehicles
        + ", exits=" + exits
        + '}';
  }
}
