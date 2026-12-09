package hu.nye.progtech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class AiServiceTest {

  @Test
  void testMakeRandomMoveNeverMovesPlayerTargetA() {
    MoveService moveService = new MoveService();
    AiService aiService = new AiService(moveService);

    Board board = new Board(6, 6, Map.of(
        'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1),
        'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 2),
        'C', new Vehicle('C', 2, Orientation.VERTICAL, 0, 0)
    ), List.of(
        new Exit(Exit.Side.RIGHT, 2, 'A'),
        new Exit(Exit.Side.LEFT, 3, 'B')
    ));

    var resultOpt = aiService.makeRandomMove(board);
    assertTrue(resultOpt.isPresent());

    var result = resultOpt.get();
    assertNotEquals('A', result.vehicleSymbol());
    assertEquals(1, result.newBoard().getVehicle('A').getCol());
  }

  @Test
  void testMakeRandomMoveCanExitThroughLeftExit() {
    MoveService moveService = new MoveService();
    AiService aiService = new AiService(moveService, new Random(0));

    // Only legal AI move is B sliding off its LEFT exit at col -1
    Board board = new Board(2, 2, Map.of(
        'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 0, 0),
        'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 1, 0)
    ), List.of(
        new Exit(Exit.Side.RIGHT, 0, 'A'),
        new Exit(Exit.Side.LEFT, 1, 'B')
    ));

    var resultOpt = aiService.makeRandomMove(board);
    assertTrue(resultOpt.isPresent());
    assertEquals('B', resultOpt.get().vehicleSymbol());
    assertEquals(-1, resultOpt.get().targetCol());
    assertTrue(moveService.isGameWon(resultOpt.get().newBoard(),
        resultOpt.get().newBoard().getVehicle('B')));
  }

  @Test
  void testMakeRandomMoveReturnsEmptyWhenNoLegalMovesExist() {
    MoveService moveService = new MoveService();
    AiService aiService = new AiService(moveService);

    // 2x2 board with no exit for B: A cannot be moved by AI, B has no space
    Board stuckBoard = new Board(2, 2, Map.of(
        'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 0, 0),
        'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 1, 0)
    ));

    assertTrue(aiService.makeRandomMove(stuckBoard).isEmpty());
  }
}
