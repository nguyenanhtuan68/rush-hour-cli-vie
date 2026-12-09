# Rush Hour CLI (NxM)

A command-line **Rush Hour** game implemented in Java 21 for the *Programozási technológiák* course, featuring Player vs. AI gameplay, plain-text (`.txt`) board import/export, persistent file-based H2 database storage, and high-score tracking.

## Features

- **CLI Board Visualization:** Renders the NxM board in the terminal with ANSI colors, letter columns (`a..z`), 1-based rows, and dynamic exit arrows (`BoardRenderer`).
- **Player vs. AI Gameplay:** Interactive CLI loop (`Game`) with turn-based move validation, collision/exit checks (`MoveService`), and a random legal-move computer opponent (`AiService`).
- **Plain-Text Board I/O (`.txt`):** Loads and validates boards from classpath resources (`level1.txt`) or filesystem paths, supports saving/loading custom `.txt` boards (`savefile` / `loadfile`), and falls back to a built-in 6×6 board on startup errors (`BoardLoader`).
- **Persistent H2 Database (JDBC):** Stores saved games (`SavedGameRushHour`) and player win leaderboards (`PlayerScore`) in a file-based H2 database at `jdbc:h2:file:./data/rushhour` (`DbInit`, `GameSaveDao`, `HighScoreDao`).
- **Automated Testing & Code Quality:** Unit tests written with JUnit 5 and Mockito (35 tests across 10 test classes), verified with JaCoCo (minimum 80% line coverage per class) and Google Checkstyle (`google_checks.xml`).

## Prerequisites

- **Java Development Kit (JDK):** 21
- **Apache Maven:** 3.x

## Build & Verify

Compile the project, run all unit tests, generate the JaCoCo coverage report (`target/site/jacoco/index.html`), enforce JaCoCo coverage & Checkstyle rules, and package the executable JAR:

~~~bash
mvn clean verify
~~~

Or install the artifacts into your local Maven repository:

~~~bash
mvn clean install
~~~

## Run the Game

After building with Maven, launch the application using the packaged fat JAR (`jar-with-dependencies`):

~~~bash
java -jar target/rush-hour-cli-vie-1.0-SNAPSHOT-jar-with-dependencies.jar
~~~

> **Note:** On startup, the embedded H2 database is initialized at `./data/rushhour.mv.db`, and the H2 Web Console is available at `http://localhost:8082` (if port `8082` is free; JDBC URL: `jdbc:h2:file:./data/rushhour`, user: `sa`, empty password).

## CLI Commands

- **Move (coordinate):** `<Vehicle> <col><row>` (e.g., `A c3`, `C e4`)
- **Move (direction):** `<Vehicle> <U/D/L/R> [Steps]` (e.g., `A R 2`, `C U`)
- **File persistence (`.txt`):** `savefile <path>` | `loadfile <path>`
- **Database persistence (H2):** `list` | `save <name>` | `load <id>` | `scores` (or `highscores`)
- **Exit game:** `exit`

## Project Structure

~~~text
src/
├── main/
│   ├── java/hu/nye/progtech/
│   │   ├── Main.java            # Application entry point & dependency wiring
│   │   ├── Game.java            # Interactive CLI game loop & command handling
│   │   ├── model/               # Immutable domain models (Board, Exit, Orientation, Vehicle)
│   │   ├── persistence/         # BoardLoader, DbInit, GameSaveDao, HighScoreDao
│   │   ├── service/             # MoveService, AiService
│   │   └── ui/                  # BoardRenderer
│   └── resources/               # createDbScript.txt, level1.txt
└── test/
    ├── java/hu/nye/progtech/
    │   ├── GameTest.java        # Mockito-based CLI loop & command tests
    │   ├── model/               # BoardAndExitTest, VehicleTest
    │   ├── persistence/         # BoardLoaderTest, DbInitTest, GameSaveDaoTest, HighScoreDaoTest
    │   ├── service/             # AiServiceTest, MoveServiceTest
    │   └── ui/                  # BoardRendererTest
    └── resources/
        └── mockito-extensions/  # org.mockito.plugins.MockMaker
~~~
