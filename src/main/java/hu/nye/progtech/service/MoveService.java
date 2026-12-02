package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.Optional;
public class MoveService {

    public boolean isValidMove(Board board, Vehicle vehicle, int targetRow, int targetCol) {
        // 1. Kiểm tra tọa độ gốc có nằm trong bàn cờ không
        if (!board.isInsideBoard(targetRow, targetCol)) {
            return false;
        }

        // Lấy tọa độ hiện tại làm mốc
        int currentRow = vehicle.getRow();
        int currentCol = vehicle.getCol();

        // 2. [MỚI THÊM] Không cho phép đứng yên tại chỗ (đi 0 bước)
        if (targetRow == currentRow && targetCol == currentCol) {
            return false;
        }

        // 3. Kiểm tra đi sai hướng VÀ kiểm tra phần đuôi/mũi xe có thò ra ngoài bàn cờ không
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if (targetRow != currentRow) {
                return false;
            }
            // [MỚI THÊM] Kiểm tra mũi xe ngang có bị văng ra ngoài mép phải không
            if (!board.isInsideBoard(targetRow, targetCol + vehicle.getLength() - 1)) {
                return false;
            }
        } else {
            if (targetCol != currentCol) {
                return false;
            }
            // [MỚI THÊM] Kiểm tra mũi xe dọc có bị văng ra ngoài mép dưới không
            if (!board.isInsideBoard(targetRow + vehicle.getLength() - 1, targetCol)) {
                return false;
            }
        }

        // 4. Kiểm tra vật cản trên đường đi (Giữ nguyên toàn bộ code bạn đã viết)
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if (targetCol > currentCol) {
                // Trượt sang phải
                for (int c = currentCol + vehicle.getLength(); c <= targetCol + vehicle.getLength() - 1; c++) {
                    if (!board.isCellEmpty(currentRow, c)) {
                        return false;
                    }
                }
            } else if (targetCol < currentCol) {
                // Trượt sang trái
                for (int c = currentCol - 1; c >= targetCol; c--) {
                    if (!board.isCellEmpty(currentRow, c)) {
                        return false;
                    }
                }
            }
        } else {
            if (targetRow > currentRow) {
                // Trượt xuống dưới
                for (int r = currentRow + vehicle.getLength(); r <= targetRow + vehicle.getLength() - 1; r++) {
                    if (!board.isCellEmpty(r, currentCol)) {
                        return false;
                    }
                }
            } else if (targetRow < currentRow) {
                // Trượt lên trên
                for (int r = currentRow - 1; r >= targetRow; r--) {
                    if (!board.isCellEmpty(r, currentCol)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public Optional<Board> moveVehicle(Board board, Vehicle vehicle, int targetRow, int targetCol) {
        if (!isValidMove(board, vehicle, targetRow, targetCol)) {
            return Optional.empty();
        }

        Vehicle movedVehicle = vehicle.withPosition(targetRow, targetCol);
        Board newBoard = board.withUpdatedVehicle(movedVehicle);
        return Optional.of(newBoard);
    }

    public boolean isGameWon(Board board, Vehicle targetVehicle) {
        if (targetVehicle.isPlayerTarget()) {
            // Xe A: mũi xe chạm mép phải
            return targetVehicle.getCol() + targetVehicle.getLength() == board.getCols();
        }
        if (targetVehicle.isAiTarget()) {
            // Xe B: đầu xe chạm mép trái (cột 0)
            return targetVehicle.getCol() == 0;
        }
        return false;
    }
}