package hu.nye.progtech;

import hu.nye.progtech.persistence.BoardLoader;
import hu.nye.progtech.persistence.DbInit;
import hu.nye.progtech.persistence.GameSaveDao;
import hu.nye.progtech.persistence.HighScoreDao;
import hu.nye.progtech.service.AiService;
import hu.nye.progtech.service.MoveService;
import hu.nye.progtech.ui.BoardRenderer;
import java.util.Scanner;

/**
 * Application entry point that wires dependencies and starts the Rush Hour CLI game.
 */
public class Main {

  /**
   * Launches the Rush Hour CLI application.
   *
   * @param args command-line arguments (unused)
   */
  public static void main(String[] args) {
    DbInit.initDb();

    BoardLoader loader = new BoardLoader();
    GameSaveDao saveDao = new GameSaveDao(
        DbInit.getJdbcUrl(), DbInit.getUser(), DbInit.getPassword(), loader);
    HighScoreDao highScoreDao = new HighScoreDao(
        DbInit.getJdbcUrl(), DbInit.getUser(), DbInit.getPassword());
    BoardRenderer renderer = new BoardRenderer();
    MoveService moveService = new MoveService();
    AiService aiService = new AiService(moveService);

    try (Scanner scanner = new Scanner(System.in)) {
      Game game = new Game(
          loader, saveDao, highScoreDao, renderer, moveService, aiService, scanner, System.out);
      game.start();
    } finally {
      DbInit.stopWebServer();
    }
  }
}
