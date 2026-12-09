package hu.nye.progtech;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.persistence.BoardLoader;
import hu.nye.progtech.persistence.GameSaveDao;
import hu.nye.progtech.persistence.HighScoreDao;
import hu.nye.progtech.service.AiService;
import hu.nye.progtech.service.MoveService;
import hu.nye.progtech.ui.BoardRenderer;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameTest {

  @Mock
  private BoardLoader boardLoader;
  @Mock
  private GameSaveDao saveDao;
  @Mock
  private HighScoreDao highScoreDao;
  @Mock
  private BoardRenderer renderer;
  @Mock
  private MoveService moveService;
  @Mock
  private AiService aiService;

  private Board initialBoard;
  private ByteArrayOutputStream outputBuffer;

  @BeforeEach
  void setUp() {
    initialBoard = new Board(6, 6, Map.of(
        'A', new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 1),
        'B', new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 2),
        'C', new Vehicle('C', 3, Orientation.VERTICAL, 1, 4)
    ), List.of(
        new Exit(Exit.Side.RIGHT, 2, 'A'),
        new Exit(Exit.Side.LEFT, 3, 'B')
    ));
    outputBuffer = new ByteArrayOutputStream();
    when(boardLoader.loadFromResourceOrDefault("/level1.txt")).thenReturn(initialBoard);
  }

  private Game createGame(String inputLines) {
    Scanner scanner = new Scanner(
        new ByteArrayInputStream(inputLines.getBytes(StandardCharsets.UTF_8)),
        StandardCharsets.UTF_8);
    PrintStream out = new PrintStream(outputBuffer, true, StandardCharsets.UTF_8);
    return new Game(
        boardLoader, saveDao, highScoreDao, renderer, moveService, aiService, scanner, out);
  }

  private String getOutput() {
    return outputBuffer.toString(StandardCharsets.UTF_8);
  }

  @Test
  void givenCoordinateMoveToWin_whenPlayerMovesA_thenRecordWinAndEndGame() throws Exception {
    Board winningBoard = initialBoard.withUpdatedVehicle(
        new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 5));
    when(moveService.moveVehicle(initialBoard, initialBoard.getVehicle('A'), 2, 5))
        .thenReturn(Optional.of(winningBoard));
    when(moveService.isGameWon(winningBoard, winningBoard.getVehicle('A'))).thenReturn(true);

    Game game = createGame("Alice\nA f3\n");
    game.start();

    verify(highScoreDao).recordWin("Alice");
    assertTrue(getOutput().contains("CONGRATULATIONS! Alice [A] escaped the board and WON!"));
  }

  @Test
  void givenHumanMovesVehicleB_whenBExits_thenComputerWinIsRecorded() throws Exception {
    Board bWinBoard = initialBoard.withUpdatedVehicle(
        new Vehicle('B', 2, Orientation.HORIZONTAL, 3, -1));
    when(moveService.moveVehicle(initialBoard, initialBoard.getVehicle('B'), 3, -1))
        .thenReturn(Optional.of(bWinBoard));
    when(moveService.isGameWon(bWinBoard, bWinBoard.getVehicle('A'))).thenReturn(false);
    when(moveService.isGameWon(bWinBoard, bWinBoard.getVehicle('B'))).thenReturn(true);

    Game game = createGame("Bob\nB L 3\n");
    game.start();

    verify(highScoreDao).recordWin("Computer");
    assertTrue(getOutput().contains("GAME OVER! Computer [B] escaped the board and WON!"));
  }

  @Test
  void givenAiHasNoLegalMoves_whenAiTurnRuns_thenDoNotDeclareHumanWinner() throws Exception {
    Board afterPlayerMove = initialBoard.withUpdatedVehicle(
        new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 2));
    when(moveService.moveVehicle(initialBoard, initialBoard.getVehicle('A'), 2, 2))
        .thenReturn(Optional.of(afterPlayerMove));
    when(moveService.isGameWon(eq(afterPlayerMove), any())).thenReturn(false);
    when(aiService.makeRandomMove(afterPlayerMove)).thenReturn(Optional.empty());

    Game game = createGame("Alice\nA c3\nexit\n");
    game.start();

    verify(highScoreDao, never()).recordWin(any());
    assertTrue(getOutput().contains("Computer has no legal moves left and passes its turn."));
    assertFalse(getOutput().contains("WON!"));
    assertTrue(getOutput().contains("Game exited. Goodbye!"));
  }

  @Test
  void givenAiMakesWinningMove_whenAiTurnRuns_thenRecordComputerWin() throws Exception {
    Board afterPlayerMove = initialBoard.withUpdatedVehicle(
        new Vehicle('C', 3, Orientation.VERTICAL, 2, 4));
    Board afterAiWin = afterPlayerMove.withUpdatedVehicle(
        new Vehicle('B', 2, Orientation.HORIZONTAL, 3, -1));

    when(moveService.moveVehicle(initialBoard, initialBoard.getVehicle('C'), 2, 4))
        .thenReturn(Optional.of(afterPlayerMove));
    when(moveService.isGameWon(eq(afterPlayerMove), any())).thenReturn(false);
    when(aiService.makeRandomMove(afterPlayerMove))
        .thenReturn(Optional.of(new AiService.AiMoveResult(afterAiWin, 'B', 3, -1)));
    when(moveService.isGameWon(afterAiWin, afterAiWin.getVehicle('A'))).thenReturn(false);
    when(moveService.isGameWon(afterAiWin, afterAiWin.getVehicle('B'))).thenReturn(true);

    Game game = createGame("\nC D 1\n");
    game.start();

    verify(highScoreDao).recordWin("Computer");
    assertTrue(getOutput().contains("WELCOME TO RUSH HOUR CLI, Player!"));
    assertTrue(getOutput().contains("Computer moved vehicle [B] to EXIT (row 4)"));
    assertTrue(getOutput().contains("GAME OVER!"));
  }

  @Test
  void givenDbAndFileCommands_whenExecuted_thenInvokeDaosAndBoardLoader() throws Exception {
    Board loadedBoard = initialBoard.withUpdatedVehicle(
        new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 2));
    when(saveDao.listSavedGames()).thenReturn(List.of(
        new GameSaveDao.SavedGameSummary(1, "slot1", true)));
    when(highScoreDao.getHighScores()).thenReturn(List.of(
        new HighScoreDao.PlayerScore("Alice", 3)));
    when(saveDao.loadGameById(1))
        .thenReturn(Optional.of(new GameSaveDao.LoadedGame(loadedBoard, true)));
    when(saveDao.loadGameById(99)).thenReturn(Optional.empty());
    when(boardLoader.loadFromFile(Path.of("board.txt"))).thenReturn(loadedBoard);

    String commands = String.join("\n",
        "Alice",
        "list",
        "scores",
        "save mysave",
        "load 1",
        "load 99",
        "load abc",
        "savefile board.txt",
        "loadfile board.txt",
        "exit"
    ) + "\n";

    Game game = createGame(commands);
    game.start();

    verify(saveDao).listSavedGames();
    verify(highScoreDao).getHighScores();
    verify(saveDao).saveGame("mysave", initialBoard, true);
    verify(saveDao).loadGameById(1);
    verify(saveDao).loadGameById(99);
    verify(boardLoader).saveToFile(loadedBoard, Path.of("board.txt"));
    verify(boardLoader).loadFromFile(Path.of("board.txt"));
    assertTrue(getOutput().contains("Alice"));
    assertTrue(getOutput().contains("Wins: 3"));
    assertTrue(getOutput().contains("Loaded saved game ID 1!"));
    assertTrue(getOutput().contains("No saved game found with ID 99."));
    assertTrue(getOutput().contains("Invalid ID!"));
  }

  @Test
  void givenInvalidInputsAndErrors_whenHandled_thenPrintHelpfulMessagesAndContinue()
      throws Exception {
    when(saveDao.listSavedGames()).thenThrow(new SQLException("db list error"));
    when(highScoreDao.getHighScores()).thenThrow(new SQLException("db score error"));
    doThrow(new SQLException("dup")).when(saveDao).saveGame(eq("dup"), any(), eq(true));
    when(saveDao.loadGameById(5)).thenThrow(new SQLException("db load error"));
    doThrow(new IOException("disk full"))
        .when(boardLoader).saveToFile(any(), eq(Path.of("bad.txt")));
    when(boardLoader.loadFromFile(Path.of("missing.txt")))
        .thenThrow(new IOException("not found"));
    when(moveService.moveVehicle(initialBoard, initialBoard.getVehicle('A'), 2, 3))
        .thenReturn(Optional.empty());

    String commands = String.join("\n",
        "Alice",
        "   ",
        "bad",
        "Z R 1",
        "A R 0",
        "A R abc",
        "A X 1",
        "A R 2",
        "save",
        "save dup",
        "load",
        "load 5",
        "savefile",
        "savefile bad.txt",
        "loadfile",
        "loadfile missing.txt",
        "list",
        "highscores",
        "exit"
    ) + "\n";

    Game game = createGame(commands);
    game.start();

    String out = getOutput();
    assertTrue(out.contains("Invalid syntax!"));
    assertTrue(out.contains("Vehicle 'Z' not found"));
    assertTrue(out.contains("Number of steps must be greater than 0!"));
    assertTrue(out.contains("Number of steps must be an integer!"));
    assertTrue(out.contains("Invalid direction!"));
    assertTrue(out.contains("Illegal move"));
    assertTrue(out.contains("Usage: save <name>"));
    assertTrue(out.contains("Failed to save game"));
    assertTrue(out.contains("Usage: load <id>"));
    assertTrue(out.contains("Failed to load game"));
    assertTrue(out.contains("Usage: savefile <path>"));
    assertTrue(out.contains("Failed to save board file"));
    assertTrue(out.contains("Usage: loadfile <path>"));
    assertTrue(out.contains("Failed to load board file"));
    assertTrue(out.contains("Failed to list saved games"));
    assertTrue(out.contains("Failed to load high scores"));
  }

  @Test
  void givenValidDirectionMovesAndNormalAiMove_whenPlayed_thenAlternateTurnsAndHandleScoreError()
      throws Exception {
    Board afterPlayer = initialBoard.withUpdatedVehicle(
        new Vehicle('C', 3, Orientation.VERTICAL, 0, 4));
    Board afterAi = afterPlayer.withUpdatedVehicle(
        new Vehicle('B', 2, Orientation.HORIZONTAL, 3, 1));
    Board afterWin = afterAi.withUpdatedVehicle(
        new Vehicle('A', 2, Orientation.HORIZONTAL, 2, 5));

    when(moveService.moveVehicle(initialBoard, initialBoard.getVehicle('C'), 0, 4))
        .thenReturn(Optional.of(afterPlayer));
    when(moveService.isGameWon(eq(afterPlayer), any())).thenReturn(false);
    when(aiService.makeRandomMove(afterPlayer))
        .thenReturn(Optional.of(new AiService.AiMoveResult(afterAi, 'B', 3, 1)));
    when(moveService.isGameWon(eq(afterAi), any())).thenReturn(false);
    when(moveService.moveVehicle(afterAi, afterAi.getVehicle('A'), 2, 5))
        .thenReturn(Optional.of(afterWin));
    when(moveService.isGameWon(afterWin, afterWin.getVehicle('A'))).thenReturn(true);
    doThrow(new SQLException("score write failed")).when(highScoreDao).recordWin("Alice");

    Game game = createGame("Alice\nC U\nA R 4\n");
    game.start();

    verify(aiService, times(1)).makeRandomMove(afterPlayer);
    assertTrue(getOutput().contains("Computer moved vehicle [B] to b4"));
    assertTrue(getOutput().contains("Failed to record high score"));
  }
}
