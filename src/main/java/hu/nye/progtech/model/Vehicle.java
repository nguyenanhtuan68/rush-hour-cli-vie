package hu.nye.progtech.model;

import java.util.Objects;

public final class Vehicle {
    private final char symbol;
    private final int length;
    private final Orientation orientation;
    private final int row;
    private final int col;

    public Vehicle(char symbol, int length, Orientation orientation, int row, int col) {
        if (length < 2) {
            throw new IllegalArgumentException("Vehicle length must be at least 2");
        }
        this.symbol = symbol;
        this.length = length;
        this.orientation = orientation;
        this.row = row;
        this.col = col;
    }

    public char getSymbol() {
        return symbol;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    // Tạo ra một đối tượng Vehicle mới ở vị trí mới thay vì sửa đối tượng cũ
    public Vehicle withPosition(int newRow, int newCol) {
        return new Vehicle(this.symbol, this.length, this.orientation, newRow, newCol);
    }

    public boolean isPlayerTarget() {
        return this.symbol == 'A';
    }

    public boolean isAiTarget() {
        return this.symbol == 'B';
    }

    public boolean isOccupying(int r, int c) {
        if (this.orientation == Orientation.HORIZONTAL) {
            return (r == this.row) && (c >= this.col) && (c <= this.col + this.length - 1);
        } else {
            return (c == this.col) && (r >= this.row) && (r <= this.row + this.length - 1);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Vehicle vehicle = (Vehicle) o;
        return symbol == vehicle.symbol
                && length == vehicle.length
                && row == vehicle.row
                && col == vehicle.col
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(symbol, length, orientation, row, col);
    }
}
