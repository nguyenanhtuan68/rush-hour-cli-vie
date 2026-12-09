package hu.nye.progtech.model;

import java.util.Objects;

/**
 * Represents an exit gate on the edge of the board for a specific target vehicle.
 */
public final class Exit {

  /**
   * Side of the board where an exit can be located.
   */
  public enum Side {
    LEFT,
    RIGHT
  }

  private final Side side;
  private final int row;
  private final char targetSymbol;

  /**
   * Creates a new immutable exit definition.
   *
   * @param side side of the board where the exit is located
   * @param row zero-based row index of the exit
   * @param targetSymbol symbol of the vehicle allowed to leave through this exit
   */
  public Exit(Side side, int row, char targetSymbol) {
    if (side == null) {
      throw new IllegalArgumentException("Exit side must not be null");
    }
    if (row < 0) {
      throw new IllegalArgumentException("Exit row must not be negative");
    }
    this.side = side;
    this.row = row;
    this.targetSymbol = targetSymbol;
  }

  public Side getSide() {
    return side;
  }

  public int getRow() {
    return row;
  }

  public char getTargetSymbol() {
    return targetSymbol;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Exit exit = (Exit) o;
    return row == exit.row
        && targetSymbol == exit.targetSymbol
        && side == exit.side;
  }

  @Override
  public int hashCode() {
    return Objects.hash(side, row, targetSymbol);
  }

  @Override
  public String toString() {
    return "Exit{"
        + "side=" + side
        + ", row=" + row
        + ", targetSymbol=" + targetSymbol
        + '}';
  }
}
