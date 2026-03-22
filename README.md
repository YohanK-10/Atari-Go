# Capture Go

Capture Go is a Java implementation of the board game variant where the first captured stone or group ends the match. The project includes a local terminal mode, a simple Swing GUI, AI opponents with two difficulty levels, and a socket-based multiplayer mode for network play.

## Features

- Local terminal gameplay for two players or human-vs-AI matches
- Swing-based graphical interface for quick local play
- Socket server and client for multiplayer matches over a local network
- Easy and smart AI strategies
- JUnit test coverage for core board and game logic

## Architecture

The codebase is organized into a few focused modules:

- `GameLogic`: board state, moves, win detection, and game flow
- `Players` and `AI`: human and AI move selection
- `Server` and `client`: socket protocol, matchmaking, and multiplayer sessions
- `GUI`: local Swing interface for playing on a 7x7 board
- `Protocol` and `Lock`: shared multiplayer message definitions and synchronization helpers

```mermaid
flowchart LR
    A["GUI / TUI Clients"] --> B["Client Layer"]
    B --> C["Socket Protocol"]
    C --> D["ChatServer"]
    D --> E["CaptureGoGame"]
    E --> F["Board + Rules Engine"]
    E --> G["Human / AI Players"]
```

## Tech Stack

- Java 17
- Maven
- JUnit 5
- Java Swing
- TCP sockets

## Getting Started

### Requirements

- Java 17 or newer
- Maven 3.9+ recommended

### Run Tests

```bash
mvn test
```

### Start the Multiplayer Server

```bash
mvn exec:java -Dexec.mainClass="Server.ChatServer"
```

### Start the Terminal Client

```bash
mvn exec:java -Dexec.mainClass="client.ChatClientTUI"
```

### Start the AI Client

```bash
mvn exec:java -Dexec.mainClass="client.AITUI"
```

### Start the Local GUI

```bash
mvn exec:java -Dexec.mainClass="GUI.CaptureGoGUI"
```

### Start the Local TUI

```bash
mvn exec:java -Dexec.mainClass="GameLogic.CaptureGoTUI"
```

## Project Structure

```text
src/
  AI/
  GUI/
  GameLogic/
  Lock/
  Players/
  Protocol/
  Server/
  client/
Tests/
```

## Notes

- The networking mode is designed for local or lab-style multiplayer sessions rather than internet deployment.
- The repository is prepared as a portfolio project, so generated IDE files and compiled output are intentionally excluded from version control.

## License

No open-source license has been applied to this repository at this time.
