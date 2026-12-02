# Rush Hour CLI (NxM)

A command-line **Rush Hour** game implemented in Java for the *Programozási technológiák* course, featuring Player vs. AI gameplay, level loading, and in-memory H2 database persistence.

## Features

- **CLI Board Visualization:** Renders the game board, vehicle positions, and exit directions in the terminal (`BoardRenderer`).
- **Player vs. AI Gameplay:** Turn-based movement validation and computer opponent logic (`MoveService`, `AiService`).
- **Level Loading:** Loads initial board configurations from resource files (`BoardLoader`, `level1.txt`).
- **Persistence:** Saves and loads game states using an embedded in-memory H2 database (`DbInit`, `GameSaveDao`).
- **Automated Testing & Coverage:** Unit tests written with JUnit 5 and verified with JaCoCo (minimum 80% line coverage per class).

## Prerequisites

- **Java Development Kit (JDK):** 21
- **Apache Maven:** 3.x

## Build & Verify

Compile the project, run all unit tests, check JaCoCo coverage rules, and package the executable JAR:

~~~bash
mvn clean verify
~~~

## Run the Game

After building with Maven, launch the application using the packaged JAR with dependencies:

~~~bash
java -jar target/rush-hour-cli-vie-1.0-SNAPSHOT-jar-with-dependencies.jar
~~~

> **Note:** When initialized, the H2 Web Console may be available at `http://localhost:8082` (if port `8082` is free). Follow the on-screen CLI prompts to make your moves or save/load a game.

## Project Structure

~~~text
src/
├── main/
│   ├── java/hu/nye/progtech/
│   │   ├── Main.java
│   │   ├── model/         # Domain models (Board, Vehicle, etc.)
│   │   ├── persistence/   # BoardLoader, DbInit, GameSaveDao
│   │   ├── service/       # MoveService, AiService
│   │   └── ui/            # BoardRenderer
│   └── resources/         # createDbScript.txt, level1.txt
└── test/
    └── java/hu/nye/progtech/
        ├── persistence/   # BoardLoaderTest, DbInitTest, GameSaveDaoTest
        ├── service/       # AiServiceTest, MoveServiceTest
        └── ui/            # BoardRendererTest
~~~
