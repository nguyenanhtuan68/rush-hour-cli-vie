package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AiServiceTest {

    @Test
    void testMakeRandomMoveNeverMovesPlayerTargetA() {
        MoveService moveService = new MoveService();
        AiService aiService = new AiService(moveService);

        Board board = new Board(6, 6, Map.of(
                'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1),
                'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 2),
                'C', new Vehicle('C', 2, Orientation.VERTICAL, 0, 0)
        ));

        var resultOpt = aiService.makeRandomMove(board);
        assertTrue(resultOpt.isPresent());

        var result = resultOpt.get();
        assertNotEquals('A', result.vehicleSymbol());
        assertEquals(1, result.newBoard().getVehicle('A').getCol());
    }

    @Test
    void testMakeRandomMoveReturnsEmptyWhenNoLegalMovesExist() {
        MoveService moveService = new MoveService();
        AiService aiService = new AiService(moveService);

        // 2x2 board completely blocked: A cannot be moved by AI, B has no space to move
        Board stuckBoard = new Board(2, 2, Map.of(
                'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 0, 0),
                'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 1, 0)
        ));

        assertTrue(aiService.makeRandomMove(stuckBoard).isEmpty());
    }
}