package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class AiService {

    private final MoveService moveService;
    private final Random random;

    // Record mặc định là Immutable trong Java 21
    public record AiMoveResult(Board newBoard, char vehicleSymbol, int targetRow, int targetCol) {}

    public AiService(MoveService moveService) {
        this.moveService = moveService;
        this.random = new Random();
    }

    /**
     * Tìm tất cả nước đi hợp lệ của máy (xe B và các xe cản đường, trừ xe A)
     * rồi chọn ngẫu nhiên 1 nước đi.
     */
    public Optional<AiMoveResult> makeRandomMove(Board board) {
        List<AiMoveResult> possibleMoves = new ArrayList<>();

        for (Vehicle v : board.getVehicles().values()) {
            // Máy không được phép di chuyển xe A của người chơi
            if (v.isPlayerTarget()) {
                continue;
            }

            if (v.getOrientation() == Orientation.HORIZONTAL) {
                for (int c = 0; c < board.getCols(); c++) {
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