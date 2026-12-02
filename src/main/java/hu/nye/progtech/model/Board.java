package hu.nye.progtech.model;

import java.util.HashMap;
import java.util.Map;

public final class Board {
    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles;

    public Board(int rows, int cols, Map<Character, Vehicle> vehicles) {
        this.rows = rows;
        this.cols = cols;
        // Map.copyOf tạo ra bản sao bất biến (unmodifiable) - chuẩn Java 21
        this.vehicles = Map.copyOf(vehicles);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Map<Character, Vehicle> getVehicles() {
        return vehicles; // Đã bất biến sẵn nên trả về trực tiếp rất an toàn
    }

    public Vehicle getVehicle(char symbol) {
        return vehicles.get(symbol);
    }

    public boolean isInsideBoard(int r, int c) {
        return 0 <= r && r < rows && 0 <= c && c < cols;
    }

    public boolean isCellEmpty(int r, int c) {
        for (Vehicle v : vehicles.values()) {
            if (v.isOccupying(r, c)) {
                return false;
            }
        }
        return true;
    }

    // Tạo ra một Board mới với chiếc xe đã di chuyển, Board cũ giữ nguyên
    public Board withUpdatedVehicle(Vehicle updatedVehicle) {
        Map<Character, Vehicle> newVehicles = new HashMap<>(this.vehicles);
        newVehicles.put(updatedVehicle.getSymbol(), updatedVehicle);
        return new Board(this.rows, this.cols, newVehicles);
    }
}