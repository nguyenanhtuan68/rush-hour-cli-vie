package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.Optional;

/**
 * Validates and executes vehicle movements and evaluates win conditions.
 */
public class MoveService {

  /**
   * Checks whether moving the given vehicle to the target anchor coordinates is legal.
   *
   * <p>A vehicle may slide off the board only when it moves through a matching {@link Exit}
   * on its row with no obstacles in the way.
   *
   * @param board current board state
   * @param vehicle vehicle to move
   * @param targetRow desired zero-based row index
   * @param targetCol desired zero-based column index
   * @return {@code true} if the move is legal
   */
  public boolean isValidMove(Board board, Vehicle vehicle, int targetRow, int targetCol) {
    int currentRow = vehicle.getRow();
    int currentCol = vehicle.getCol();

    if (targetRow == currentRow && targetCol == currentCol) {
      return false;
    }

    if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
      return isValidHorizontalMove(board, vehicle, currentRow, currentCol, targetRow, targetCol);
    }
    return isValidVerticalMove(board, vehicle, currentRow, currentCol, targetRow, targetCol);
  }

  /**
   * Moves the given vehicle to the target coordinates if the move is legal.
   *
   * @param board current board state
   * @param vehicle vehicle to move
   * @param targetRow desired zero-based row index
   * @param targetCol desired zero-based column index
   * @return optional containing the new board state, or empty if the move is illegal
   */
  public Optional<Board> moveVehicle(Board board, Vehicle vehicle, int targetRow, int targetCol) {
    if (!isValidMove(board, vehicle, targetRow, targetCol)) {
      return Optional.empty();
    }

    Vehicle movedVehicle = vehicle.withPosition(targetRow, targetCol);
    Board newBoard = board.withUpdatedVehicle(movedVehicle);
    return Optional.of(newBoard);
  }

  /**
   * Checks whether the given vehicle has left the board through its matching exit.
   *
   * @param board current board state
   * @param targetVehicle vehicle to check
   * @return {@code true} if the vehicle has exited through its matching exit
   */
  public boolean isGameWon(Board board, Vehicle targetVehicle) {
    if (targetVehicle == null || targetVehicle.getOrientation() != Orientation.HORIZONTAL) {
      return false;
    }

    Optional<Exit> exitOpt = board.getExitForVehicle(targetVehicle.getSymbol());
    if (exitOpt.isEmpty()) {
      return false;
    }

    Exit exit = exitOpt.get();
    if (targetVehicle.getRow() != exit.getRow()) {
      return false;
    }

    if (exit.getSide() == Exit.Side.RIGHT) {
      return targetVehicle.getCol() + targetVehicle.getLength() > board.getCols();
    }
    return targetVehicle.getCol() < 0;
  }

  private boolean isValidHorizontalMove(
      Board board,
      Vehicle vehicle,
      int currentRow,
      int currentCol,
      int targetRow,
      int targetCol) {
    if (targetRow != currentRow || currentRow < 0 || currentRow >= board.getRows()) {
      return false;
    }

    int length = vehicle.getLength();
    int cols = board.getCols();

    if (targetCol + length > cols) {
      if (targetCol <= currentCol || targetCol > cols) {
        return false;
      }
      if (!hasMatchingExit(board, vehicle, Exit.Side.RIGHT)) {
        return false;
      }
      return isHorizontalPathClear(board, currentRow, currentCol + length, cols - 1);
    }

    if (targetCol < 0) {
      if (targetCol >= currentCol || targetCol < -length) {
        return false;
      }
      if (!hasMatchingExit(board, vehicle, Exit.Side.LEFT)) {
        return false;
      }
      return isHorizontalPathClear(board, currentRow, 0, currentCol - 1);
    }

    if (targetCol > currentCol) {
      return isHorizontalPathClear(
          board, currentRow, currentCol + length, targetCol + length - 1);
    }
    return isHorizontalPathClear(board, currentRow, targetCol, currentCol - 1);
  }

  private boolean isValidVerticalMove(
      Board board,
      Vehicle vehicle,
      int currentRow,
      int currentCol,
      int targetRow,
      int targetCol) {
    if (targetCol != currentCol) {
      return false;
    }
    if (!board.isInsideBoard(targetRow, targetCol)
        || !board.isInsideBoard(targetRow + vehicle.getLength() - 1, targetCol)) {
      return false;
    }

    if (targetRow > currentRow) {
      return isVerticalPathClear(
          board, currentCol, currentRow + vehicle.getLength(), targetRow + vehicle.getLength() - 1);
    }
    return isVerticalPathClear(board, currentCol, targetRow, currentRow - 1);
  }

  private boolean hasMatchingExit(Board board, Vehicle vehicle, Exit.Side side) {
    return board.getExitAt(side, vehicle.getRow())
        .map(exit -> exit.getTargetSymbol() == vehicle.getSymbol())
        .orElse(false);
  }

  private boolean isHorizontalPathClear(Board board, int row, int fromCol, int toCol) {
    for (int c = fromCol; c <= toCol; c++) {
      if (!board.isCellEmpty(row, c)) {
        return false;
      }
    }
    return true;
  }

  private boolean isVerticalPathClear(Board board, int col, int fromRow, int toRow) {
    for (int r = fromRow; r <= toRow; r++) {
      if (!board.isCellEmpty(r, col)) {
        return false;
      }
    }
    return true;
  }
}
