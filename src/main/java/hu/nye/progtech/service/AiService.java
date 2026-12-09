package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Computes random legal moves for the computer opponent.
 */
public class AiService {

  private final MoveService moveService;
  private final Random random;

  /**
   * Immutable result of an AI move.
   *
   * @param newBoard board state after the move
   * @param vehicleSymbol symbol of the moved vehicle
   * @param targetRow destination zero-based row
   * @param targetCol destination zero-based column
   */
  public record AiMoveResult(Board newBoard, char vehicleSymbol, int targetRow, int targetCol) {}

  /**
   * Creates an AI service backed by the given move service.
   *
   * @param moveService service used to validate and perform moves
   */
  public AiService(MoveService moveService) {
    this(moveService, new Random());
  }

  /**
   * Creates an AI service with a custom random generator.
   *
   * @param moveService service used to validate and perform moves
   * @param random random generator used to pick among legal moves
   */
  public AiService(MoveService moveService, Random random) {
    this.moveService = moveService;
    this.random = random;
  }

  /**
   * Finds all legal moves for non-player-target vehicles and picks one at random.
   *
   * @param board current board state
   * @return optional containing the chosen move, or empty if no legal move exists
   */
  public Optional<AiMoveResult> makeRandomMove(Board board) {
    List<AiMoveResult> possibleMoves = new ArrayList<>();

    for (Vehicle v : board.getVehicles().values()) {
      if (v.isPlayerTarget()) {
        continue;
      }

      if (v.getOrientation() == Orientation.HORIZONTAL) {
        for (int c = -1; c <= board.getCols(); c++) {
          Optional<Board> nextBoard = moveService.moveVehicle(board, v, v.getRow(), c);
          if (nextBoard.isPresent()) {
            possibleMoves.add(new AiMoveResult(nextBoard.get(), v.getSymbol(), v.getRow(), c));
          }
        }
      } else {
        for (int r = 0; r < board.getRows(); r++) {
          Optional<Board> nextBoard = moveService.moveVehicle(board, v, r, v.getCol());
          if (nextBoard.isPresent()) {
            possibleMoves.add(new AiMoveResult(nextBoard.get(), v.getSymbol(), r, v.getCol()));
          }
        }
      }
    }

    if (possibleMoves.isEmpty()) {
      return Optional.empty();
    }

    return Optional.of(possibleMoves.get(random.nextInt(possibleMoves.size())));
  }
}
