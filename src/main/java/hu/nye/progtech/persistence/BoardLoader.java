package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BoardLoader {

    public Board loadFromFile(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath);
        return parse(lines);
    }

    public Board parse(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Board data is empty!");
        }

        String[] sizeParts = lines.get(0).trim().split("\\s+");
        int rows = Integer.parseInt(sizeParts[0]);
        int cols = Integer.parseInt(sizeParts[1]);

        Map<Character, Vehicle> vehicles = new HashMap<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            char symbol = parts[0].charAt(0);
            int length = Integer.parseInt(parts[1]);
            Orientation orientation = Orientation.valueOf(parts[2].toUpperCase());
            int row = Integer.parseInt(parts[3]);
            int col = Integer.parseInt(parts[4]);

            Vehicle vehicle = new Vehicle(symbol, length, orientation, row, col);
            vehicles.put(symbol, vehicle);
        }

        return new Board(rows, cols, vehicles);
    }
}