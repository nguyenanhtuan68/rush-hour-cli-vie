package hu.nye.progtech.model;

import java.util.Objects;

/**
 * Represents an immutable vehicle on the Rush Hour board.
 */
public final class Vehicle {

  private final char symbol;
  private final int length;
  private final Orientation orientation;
  private final int row;
  private final int col;

  /**
   * Creates a new immutable vehicle.
   *
   * @param symbol unique character identifier of the vehicle
   * @param length length of the vehicle in cells (at least 2)
   * @param orientation horizontal or vertical orientation
   * @param row zero-based top/left row index
   * @param col zero-based top/left column index
   */
  public Vehicle(char symbol, int length, Orientation orientation, int row, int col) {
    if (length < 2) {
      throw new IllegalArgumentException("Vehicle length must be at least 2");
    }
    if (orientation == null) {
      throw new IllegalArgumentException("Vehicle orientation must not be null");
    }
    this.symbol = symbol;
    this.length = length;
    this.orientation = orientation;
    this.row = row;
    this.col = col;
  }

  public char getSymbol() {
    return symbol;
  }

  public int getLength() {
    return length;
  }

  public Orientation getOrientation() {
    return orientation;
  }

  public int getRow() {
    return row;
  }

  public int getCol() {
    return col;
  }

  /**
   * Creates a new vehicle copy positioned at the specified coordinates.
   *
   * @param newRow new zero-based row index
   * @param newCol new zero-based column index
   * @return a new {@link Vehicle} instance at the updated position
   */
  public Vehicle withPosition(int newRow, int newCol) {
    return new Vehicle(this.symbol, this.length, this.orientation, newRow, newCol);
  }

  /**
   * Returns whether this vehicle is the human player's target car.
   *
   * @return {@code true} if the vehicle symbol is {@code 'A'}
   */
  public boolean isPlayerTarget() {
    return this.symbol == 'A';
  }

  /**
   * Returns whether this vehicle is the computer's target car.
   *
   * @return {@code true} if the vehicle symbol is {@code 'B'}
   */
  public boolean isAiTarget() {
    return this.symbol == 'B';
  }

  /**
   * Checks whether this vehicle occupies the given board cell.
   *
   * @param r zero-based row index
   * @param c zero-based column index
   * @return {@code true} if the vehicle covers {@code (r, c)}
   */
  public boolean isOccupying(int r, int c) {
    if (this.orientation == Orientation.HORIZONTAL) {
      return (r == this.row) && (c >= this.col) && (c <= this.col + this.length - 1);
    } else {
      return (c == this.col) && (r >= this.row) && (r <= this.row + this.length - 1);
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Vehicle vehicle = (Vehicle) o;
    return symbol == vehicle.symbol
        && length == vehicle.length
        && row == vehicle.row
        && col == vehicle.col
        && orientation == vehicle.orientation;
  }

  @Override
  public int hashCode() {
    return Objects.hash(symbol, length, orientation, row, col);
  }

  @Override
  public String toString() {
    return "Vehicle{"
        + "symbol=" + symbol
        + ", length=" + length
        + ", orientation=" + orientation
        + ", row=" + row
        + ", col=" + col
        + '}';
  }
}
