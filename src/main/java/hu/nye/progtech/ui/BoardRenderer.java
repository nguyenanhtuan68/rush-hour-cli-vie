package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Vehicle;
import java.io.PrintStream;
import java.util.Comparator;
import java.util.Optional;

/**
 * Renders the Rush Hour board with ANSI colors, letter columns, 1-based rows, and dynamic exits.
 */
public class BoardRenderer {

  private static final String RESET = "\u001B[0m";
  private static final String GRAY = "\u001B[90m";
  private static final String RED_BOLD = "\u001B[1;31m";
  private static final String BLUE_BOLD = "\u001B[1;34m";
  private static final String[] OTHER_COLORS = {
    "\u001B[1;33m",
    "\u001B[1;36m",
    "\u001B[1;35m",
    "\u001B[1;32m"
  };

  /**
   * Renders the board state as a formatted string.
   *
   * @param board board to render
   * @return string representation of the board
   */
  public String render(Board board) {
    final StringBuilder sb = new StringBuilder();
    final int rows = board.getRows();
    final int cols = board.getCols();
    final String leftPadding = "         ";

    sb.append(leftPadding).append("    ");
    for (int c = 0; c < cols; c++) {
      char colLabel = (char) ('a' + c);
      sb.append(" ").append(colLabel).append("  ");
    }
    sb.append("\n");

    sb.append(leftPadding).append("   ┌");
    for (int c = 0; c < cols; c++) {
      sb.append("───").append(c < cols - 1 ? "┬" : "┐");
    }
    sb.append("\n");

    for (int r = 0; r < rows; r++) {
      Optional<Exit> leftExit = board.getExitAt(Exit.Side.LEFT, r);
      if (leftExit.isPresent()) {
        String color = colorForSymbol(leftExit.get().getTargetSymbol());
        sb.append(color).append("EXIT <== ").append(RESET)
            .append(String.format("%2d  ", r + 1));
      } else {
        sb.append(leftPadding).append(String.format("%2d │", r + 1));
      }

      for (int c = 0; c < cols; c++) {
        char symbol = getCellSymbol(board, r, c);
        sb.append(" ").append(colorize(symbol)).append(" ");

        if (c == cols - 1) {
          Optional<Exit> rightExit = board.getExitAt(Exit.Side.RIGHT, r);
          if (rightExit.isPresent()) {
            String color = colorForSymbol(rightExit.get().getTargetSymbol());
            sb.append(color).append(" ==> EXIT").append(RESET);
          } else {
            sb.append("│");
          }
        } else {
          sb.append("│");
        }
      }
      sb.append("\n");

      if (r < rows - 1) {
        sb.append(leftPadding).append("   ├");
        for (int c = 0; c < cols; c++) {
          sb.append("───").append(c < cols - 1 ? "┼" : "┤");
        }
        sb.append("\n");
      }
    }

    sb.append(leftPadding).append("   └");
    for (int c = 0; c < cols; c++) {
      sb.append("───").append(c < cols - 1 ? "┴" : "┘");
    }
    sb.append("\n");

    appendLegend(sb, board);
    return sb.toString();
  }

  /**
   * Prints the rendered board to standard output.
   *
   * @param board board to print
   */
  public void printBoard(Board board) {
    printBoard(board, System.out);
  }

  /**
   * Prints the rendered board to the specified output stream.
   *
   * @param board board to print
   * @param out target output stream
   */
  public void printBoard(Board board, PrintStream out) {
    out.println(render(board));
  }

  private void appendLegend(StringBuilder sb, Board board) {
    sb.append("\n");
    board.getExits().stream()
        .sorted(Comparator.comparingInt(Exit::getTargetSymbol))
        .forEach(exit -> {
          char symbol = exit.getTargetSymbol();
          String color = colorForSymbol(symbol);
          String label = describeTarget(symbol);
          String direction = exit.getSide() == Exit.Side.RIGHT
              ? "==> Exit RIGHT"
              : "<== Exit LEFT";
          sb.append(color)
              .append(String.format("  [%c] %-19s %s (row %d)%n",
                  symbol, label, direction, exit.getRow() + 1))
              .append(RESET);
        });
  }

  private String describeTarget(char symbol) {
    if (symbol == 'A') {
      return "Player (Red)";
    }
    if (symbol == 'B') {
      return "Computer/AI (Blue)";
    }
    return "Target";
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
    return colorForSymbol(symbol) + symbol + RESET;
  }

  private String colorForSymbol(char symbol) {
    if (symbol == 'A') {
      return RED_BOLD;
    }
    if (symbol == 'B') {
      return BLUE_BOLD;
    }
    return OTHER_COLORS[symbol % OTHER_COLORS.length];
  }
}
