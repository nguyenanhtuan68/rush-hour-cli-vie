package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Vehicle;

public class BoardRenderer {

    // Mã màu ANSI cho Terminal
    private static final String RESET = "\u001B[0m";
    private static final String GRAY = "\u001B[90m";
    private static final String RED_BOLD = "\u001B[1;31m";
    private static final String BLUE_BOLD = "\u001B[1;34m";
    private static final String GREEN_BOLD = "\u001B[1;32m";
    private static final String[] OTHER_COLORS = {
            "\u001B[1;33m", // Vàng
            "\u001B[1;36m", // Xanh ngọc (Cyan)
            "\u001B[1;35m", // Tím
            "\u001B[1;32m"  // Xanh lá
    };

    public String render(Board board) {
        StringBuilder sb = new StringBuilder();
        int rows = board.getRows();
        int cols = board.getCols();
        String leftPadding = "         "; // 9 dấu cách để chừa chỗ cho "EXIT <== "

        // 1. Tiêu đề chỉ số cột
        sb.append(leftPadding).append("    ");
        for (int c = 0; c < cols; c++) {
            sb.append(" ").append(c).append("  ");
        }
        sb.append("\n");

        // 2. Viền trên cùng
        sb.append(leftPadding).append("   ┌");
        for (int c = 0; c < cols; c++) {
            sb.append("───").append(c < cols - 1 ? "┬" : "┐");
        }
        sb.append("\n");

        // 3. Nội dung từng hàng
        for (int r = 0; r < rows; r++) {
            // Mép trái: hàng 3 mở cổng EXIT cho xe B
            if (r == 3) {
                sb.append(BLUE_BOLD + "EXIT <== " + RESET).append(String.format("%2d  ", r));
            } else {
                sb.append(leftPadding).append(String.format("%2d │", r));
            }

            for (int c = 0; c < cols; c++) {
                char symbol = getCellSymbol(board, r, c);
                sb.append(" ").append(colorize(symbol)).append(" ");

                // Mép phải: hàng 2 mở cổng EXIT cho xe A
                if (c == cols - 1 && r == 2) {
                    sb.append(RED_BOLD + " ==> EXIT" + RESET);
                } else {
                    sb.append("│");
                }
            }
            sb.append("\n");

            // Đường kẻ ngang phân cách giữa các hàng
            if (r < rows - 1) {
                sb.append(leftPadding).append("   ├");
                for (int c = 0; c < cols; c++) {
                    sb.append("───").append(c < cols - 1 ? "┼" : "┤");
                }
                sb.append("\n");
            }
        }

        // 4. Viền dưới cùng
        sb.append(leftPadding).append("   └");
        for (int c = 0; c < cols; c++) {
            sb.append("───").append(c < cols - 1 ? "┴" : "┘");
        }
        sb.append("\n");
        // 5. Chú thích xe của Người chơi và Máy
        // 5. Legend for Player and AI vehicles
        sb.append("\n");
        sb.append(RED_BOLD + "  [A] Player (Red)      ==> Exit RIGHT (row 2)\n" + RESET);
        sb.append(BLUE_BOLD + "  [B] Computer/AI (Blue) <== Exit LEFT (row 3)\n" + RESET);
        return sb.toString();
    }

    private char getCellSymbol(Board board, int r, int c) {
        for (Vehicle v : board.getVehicles().values()) {
            if (v.isOccupying(r, c)) {
                return v.getSymbol();
            }
        }
        return '·';
    }

    private String colorize(char symbol) {
        if (symbol == '·') {
            return GRAY + symbol + RESET;
        }
        if (symbol == 'A') {
            return RED_BOLD + symbol + RESET;
        }
        if (symbol == 'B') {
            return BLUE_BOLD + symbol + RESET;
        }
        // Tự động chia màu cho các xe khác (C, D, E...) dựa theo mã ASCII
        String color = OTHER_COLORS[symbol % OTHER_COLORS.length];
        return color + symbol + RESET;
    }

    public void printBoard(Board board) {
        System.out.println(render(board));
    }
}