package hu.nye.progtech;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.persistence.BoardLoader;
import hu.nye.progtech.persistence.DbInit;
import hu.nye.progtech.persistence.GameSaveDao;
import hu.nye.progtech.service.AiService;
import hu.nye.progtech.service.MoveService;
import hu.nye.progtech.ui.BoardRenderer;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DbInit.initDb();

        BoardLoader loader = new BoardLoader();
        GameSaveDao saveDao = new GameSaveDao(
                DbInit.getJdbcUrl(), DbInit.getUser(), DbInit.getPassword(), loader);
        BoardRenderer renderer = new BoardRenderer();
        MoveService moveService = new MoveService();
        AiService aiService = new AiService(moveService);
        Scanner scanner = new Scanner(System.in);

        Board board;
        try {
            board = loader.loadFromFile(Path.of("src/main/resources/level1.txt"));
        } catch (IOException e) {
            System.out.println("Failed to load board file: " + e.getMessage());
            DbInit.stopWebServer();
            return;
        }

        boolean isPlayerATurn = true;
        System.out.println("=== WELCOME TO RUSH HOUR CLI ===");
        System.out.println("Move command : <Vehicle> <U/D/L/R> [Steps] (e.g., A R 2 or C D)");
        System.out.println("DB commands  : list | save <name> | load <id>");
        System.out.println("Exit command : exit\n");

        while (true) {
            renderer.printBoard(board);

            if (!isPlayerATurn) {
                System.out.println("Computer [B] is thinking...");
                var aiMoveOpt = aiService.makeRandomMove(board);
                if (aiMoveOpt.isEmpty()) {
                    System.out.println("Computer has no legal moves left! Player [A] wins!");
                    break;
                }

                var aiMove = aiMoveOpt.get();
                board = aiMove.newBoard();
                System.out.printf(">> Computer moved vehicle [%c] to (%d, %d)%n%n",
                        aiMove.vehicleSymbol(), aiMove.targetRow(), aiMove.targetCol());
            } else {
                System.out.print("Player [A] (Red) turn > Enter command: ");
                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("exit")) {
                    System.out.println("Game exited. Goodbye!");
                    break;
                }

                if (input.equalsIgnoreCase("list")) {
                    handleList(saveDao);
                    continue;
                }

                if (input.toLowerCase().startsWith("save")) {
                    handleSave(input, saveDao, board, isPlayerATurn);
                    continue;
                }

                if (input.toLowerCase().startsWith("load")) {
                    var loadedOpt = handleLoad(input, saveDao);
                    if (loadedOpt.isPresent()) {
                        board = loadedOpt.get().board();
                        isPlayerATurn = loadedOpt.get().isPlayerATurn();
                    }
                    continue;
                }

                String[] parts = input.split("\\s+");
                if (parts.length < 2 || parts.length > 3) {
                    System.out.println(">> Invalid syntax! Use: <Vehicle> <U/D/L/R> [Steps] (e.g., A R 1)\n");
                    continue;
                }

                char symbol = Character.toUpperCase(parts[0].charAt(0));
                Vehicle vehicle = board.getVehicle(symbol);
                if (vehicle == null) {
                    System.out.println(">> Vehicle '" + symbol + "' not found on the board!\n");
                    continue;
                }

                if (vehicle.isAiTarget()) {
                    System.out.println(">> You are not allowed to move the computer's vehicle [B]!\n");
                    continue;
                }

                String dir = parts[1].toUpperCase();
                int steps = 1;
                if (parts.length == 3) {
                    try {
                        steps = Integer.parseInt(parts[2]);
                        if (steps <= 0) {
                            System.out.println(">> Number of steps must be greater than 0!\n");
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(">> Number of steps must be an integer!\n");
                        continue;
                    }
                }

                int targetRow = vehicle.getRow();
                int targetCol = vehicle.getCol();
                switch (dir) {
                    case "U" -> targetRow -= steps;
                    case "D" -> targetRow += steps;
                    case "L" -> targetCol -= steps;
                    case "R" -> targetCol += steps;
                    default -> {
                        System.out.println(">> Invalid direction! Use U (Up), D (Down), L (Left), R (Right).\n");
                        continue;
                    }
                }

                var nextBoardOpt = moveService.moveVehicle(board, vehicle, targetRow, targetCol);
                if (nextBoardOpt.isEmpty()) {
                    System.out.println(">> Illegal move (blocked, wrong direction, or out of bounds)!\n");
                    continue;
                }

                board = nextBoardOpt.get();
            }

            Vehicle carA = board.getVehicle('A');
            Vehicle carB = board.getVehicle('B');

            if (carA != null && moveService.isGameWon(board, carA)) {
                renderer.printBoard(board);
                System.out.println("CONGRATULATIONS! Player [A] escaped the board and WON!");
                break;
            }
            if (carB != null && moveService.isGameWon(board, carB)) {
                renderer.printBoard(board);
                System.out.println("GAME OVER! Computer [B] escaped the board and WON!");
                break;
            }

            isPlayerATurn = !isPlayerATurn;
        }

        DbInit.stopWebServer();
        scanner.close();
    }

    private static void handleList(GameSaveDao saveDao) {
        try {
            List<GameSaveDao.SavedGameSummary> saves = saveDao.listSavedGames();
            System.out.println("\n--- Saved Games in H2 Database ---");
            if (saves.isEmpty()) {
                System.out.println("(no saved games)");
            } else {
                for (var s : saves) {
                    System.out.printf("  ID: %-3d | Name: %-20s | Turn: %s%n",
                            s.id(), s.name(), s.isPlayerATurn() ? "Player [A]" : "Computer [B]");
                }
            }
            System.out.println("----------------------------------\n");
        } catch (SQLException e) {
            System.out.println(">> Failed to list saved games: " + e.getMessage() + "\n");
        }
    }

    private static void handleSave(String input, GameSaveDao saveDao, Board board, boolean isPlayerATurn) {
        String[] parts = input.split("\\s+", 2);
        if (parts.length < 2 || parts[1].isBlank()) {
            System.out.println(">> Usage: save <name>\n");
            return;
        }
        String name = parts[1].trim();
        try {
            saveDao.saveGame(name, board, isPlayerATurn);
            System.out.println(">> Game saved successfully as '" + name + "'!\n");
        } catch (SQLException e) {
            System.out.println(">> Failed to save game (name might already exist): " + e.getMessage() + "\n");
        }
    }

    private static Optional<GameSaveDao.LoadedGame> handleLoad(String input, GameSaveDao saveDao) {
        String[] parts = input.split("\\s+", 2);
        if (parts.length < 2) {
            System.out.println(">> Usage: load <id>\n");
            return Optional.empty();
        }
        try {
            int id = Integer.parseInt(parts[1].trim());
            var loaded = saveDao.loadGameById(id);
            if (loaded.isEmpty()) {
                System.out.println(">> No saved game found with ID " + id + ".\n");
            } else {
                System.out.println(">> Loaded saved game ID " + id + "!\n");
            }
            return loaded;
        } catch (NumberFormatException e) {
            System.out.println(">> Invalid ID! Please enter an integer.\n");
            return Optional.empty();
        } catch (SQLException e) {
            System.out.println(">> Failed to load game: " + e.getMessage() + "\n");
            return Optional.empty();
        }
    }
}