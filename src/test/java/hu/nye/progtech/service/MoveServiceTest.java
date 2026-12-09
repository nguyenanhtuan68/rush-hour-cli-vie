package hu.nye.progtech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MoveServiceTest {

  private MoveService moveService;
  private Board board;
  private Vehicle carA;
  private Vehicle carB;
  private Vehicle carC;

  @BeforeEach
  void setUp() {
    moveService = new MoveService();
    carA = new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1);
    carB = new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 2);
    carC = new Vehicle('C', 3, Orientation.VERTICAL, 1, 4);

    Map<Character, Vehicle> vehicles = new HashMap<>();
    vehicles.put(carA.getSymbol(), carA);
    vehicles.put(carB.getSymbol(), carB);
    vehicles.put(carC.getSymbol(), carC);

    List<Exit> exits = List.of(
        new Exit(Exit.Side.RIGHT, 2, 'A'),
        new Exit(Exit.Side.LEFT, 3, 'B')
    );

    board = new Board(6, 6, vehicles, exits);
  }

  @Test
  void testValidHorizontalMoveRightAndLeft() {
    Board rightBoard = moveService.moveVehicle(board, carA, 2, 2).orElseThrow();
    assertEquals(2, rightBoard.getVehicle('A').getCol());
    assertEquals(1, board.getVehicle('A').getCol());

    Board leftBoard =
        moveService.moveVehicle(rightBoard, rightBoard.getVehicle('A'), 2, 0).orElseThrow();
    assertEquals(0, leftBoard.getVehicle('A').getCol());
  }

  @Test
  void testValidVerticalMoveDownAndUp() {
    Board downBoard = moveService.moveVehicle(board, carC, 3, 4).orElseThrow();
    assertEquals(3, downBoard.getVehicle('C').getRow());
    assertEquals(1, board.getVehicle('C').getRow());

    Board upBoard =
        moveService.moveVehicle(downBoard, downBoard.getVehicle('C'), 0, 4).orElseThrow();
    assertEquals(0, upBoard.getVehicle('C').getRow());
  }

  @Test
  void testInvalidMoves() {
    // Collision horizontal right
    assertTrue(moveService.moveVehicle(board, carA, 2, 3).isEmpty());

    // Collision horizontal left
    Board boardWithLeftBlocker = board.withUpdatedVehicle(
        new Vehicle('F', 2, Orientation.VERTICAL, 3, 1));
    assertFalse(moveService.isValidMove(boardWithLeftBlocker, carB, 3, 0));

    // Same position (0 steps)
    assertFalse(moveService.isValidMove(board, carA, 2, 1));

    // Out of bounds / wrong exit side
    assertFalse(moveService.isValidMove(board, carA, -1, 1));
    assertFalse(moveService.isValidMove(board, carA, 2, -1));
    assertFalse(moveService.isValidMove(board, carB, 3, 5));
    assertFalse(moveService.isValidMove(board, carC, 4, 4));
    assertFalse(moveService.isValidMove(board, carC, -1, 4));

    // Too far past exit
    Board clearForA = moveService.moveVehicle(board, carC, 3, 4).orElseThrow();
    assertFalse(moveService.isValidMove(clearForA, clearForA.getVehicle('A'), 2, 7));
    assertFalse(moveService.isValidMove(board, carB, 3, -3));

    // Blocked path to exit
    assertFalse(moveService.isValidMove(board, carA, 2, 5));
    assertFalse(moveService.isValidMove(boardWithLeftBlocker, carB, 3, -1));

    // Wrong direction
    assertFalse(moveService.isValidMove(board, carA, 3, 1));
    assertFalse(moveService.isValidMove(board, carC, 1, 3));

    // Non-target horizontal car cannot slide off either edge
    Vehicle obstacleE = new Vehicle('E', 2, Orientation.HORIZONTAL, 0, 4);
    Board boardWithE = board.withUpdatedVehicle(obstacleE);
    assertFalse(moveService.isValidMove(boardWithE, obstacleE, 0, 5));
    assertFalse(moveService.isValidMove(boardWithE, obstacleE, 0, -1));
  }

  @Test
  void testVerticalCollision() {
    Vehicle blocker = new Vehicle('D', 2, Orientation.HORIZONTAL, 4, 3);
    Board blockedBoard = board.withUpdatedVehicle(blocker);
    assertFalse(moveService.isValidMove(blockedBoard, carC, 2, 4));
    assertFalse(moveService.isValidMove(
        blockedBoard, new Vehicle('C', 3, Orientation.VERTICAL, 5, 4), 3, 4));
  }

  @Test
  void testIsGameWonOnlyAfterLeavingThroughMatchingExit() {
    assertFalse(moveService.isGameWon(board, null));
    assertFalse(moveService.isGameWon(board, carA));
    assertFalse(moveService.isGameWon(board, carB));
    assertFalse(moveService.isGameWon(board, carC));

    // Move C out of the way, move A to the right edge (col 4) -> NOT won yet
    Board boardAfterC = moveService.moveVehicle(board, carC, 3, 4).orElseThrow();
    Board edgeABoard =
        moveService.moveVehicle(boardAfterC, boardAfterC.getVehicle('A'), 2, 4).orElseThrow();
    assertFalse(moveService.isGameWon(edgeABoard, edgeABoard.getVehicle('A')));

    // Slide A off through its RIGHT exit -> WON
    Board winABoard =
        moveService.moveVehicle(edgeABoard, edgeABoard.getVehicle('A'), 2, 5).orElseThrow();
    assertTrue(moveService.isGameWon(winABoard, winABoard.getVehicle('A')));

    // Move B to left edge (col 0) -> NOT won yet
    Board edgeBBoard = moveService.moveVehicle(board, carB, 3, 0).orElseThrow();
    assertFalse(moveService.isGameWon(edgeBBoard, edgeBBoard.getVehicle('B')));

    // Slide B off through its LEFT exit -> WON
    Board winBBoard =
        moveService.moveVehicle(edgeBBoard, edgeBBoard.getVehicle('B'), 3, -1).orElseThrow();
    assertTrue(moveService.isGameWon(winBBoard, winBBoard.getVehicle('B')));
  }
}
