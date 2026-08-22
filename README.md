# Connect 4 Game

A full-stack Connect 4 game built with Spring Boot and a polished browser UI. The application demonstrates backend game-state handling, move validation, winner detection, REST API design, and a responsive frontend for testing the game flow end to end.

## Project Highlights

- 7-column by 6-row Connect 4 board
- Two players:
  - User 1: Green
  - User 2: Yellow
- Automatic piece drop with Connect 4 gravity behavior
- Winner detection in all directions:
  - Horizontal
  - Vertical
  - Diagonal left-to-right
  - Diagonal right-to-left
- Draw detection when the board is full
- REST API endpoints for starting a game, playing a move, and fetching game state
- Static enterprise-style UI served directly by Spring Boot
- API activity panel in the UI to show backend success or error responses
- In-memory game storage for simple local execution and demonstration

## Tech Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1 |
| API | Spring Web MVC REST endpoints |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven Wrapper |
| Testing | Spring Boot Test, JUnit |

## Demo Flow

1. User opens the application in the browser.
2. User clicks **New game**.
3. Backend creates a new game ID and initializes a 6x7 board.
4. User 1 and User 2 take turns selecting columns.
5. Backend drops each piece into the next available row in that column.
6. Backend checks horizontal, vertical, and diagonal win conditions.
7. UI updates the board, current turn, winner message, and API activity log.

## Run Locally

### Prerequisites

- Java 21 or newer
- Maven is not required globally because this project includes the Maven Wrapper

### Start the Application

```bash
./mvnw spring-boot:run
```

Then open:

```text
http://localhost:8080/
```

### Run Tests

```bash
./mvnw test
```

## API Documentation

### Start a New Game

```http
GET /startGame
```

Example response:

```json
{
  "gameId": 776,
  "userid1": 1,
  "userid2": 2
}
```

### Play a Move

```http
POST /playGame
Content-Type: application/json
```

Example request:

```json
{
  "gameId": 776,
  "userId": 1,
  "column": 0,
  "row": 0
}
```

Note: `row` is accepted for compatibility with the model, but the backend calculates the actual row using Connect 4 gravity rules.

Example response:

```json
{
  "gameId": 776,
  "userId": 1,
  "column": 0,
  "row": 3,
  "board": [
    [1, 2, 0, 0, 0, 0, 0],
    [1, 2, 0, 0, 0, 0, 0],
    [1, 2, 0, 0, 0, 0, 0],
    [1, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0]
  ],
  "win": true,
  "winner": 1,
  "draw": false,
  "message": "User 1 wins"
}
```

### Get Game State

```http
GET /gameData?gameId=776
```

Example response:

```json
{
  "gameId": 776,
  "board": [
    [1, 2, 0, 0, 0, 0, 0],
    [1, 2, 0, 0, 0, 0, 0],
    [1, 2, 0, 0, 0, 0, 0],
    [1, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0]
  ],
  "winner": 1,
  "draw": false,
  "message": "User 1 wins"
}
```

## Board Representation

The board is stored as a 2D integer array:

```text
0 = empty cell
1 = User 1, green piece
2 = User 2, yellow piece
```

Rows are stored from bottom to top. For example, `board[0][0]` means the bottom-left cell.

## High-Level Design

```mermaid
flowchart TB
    User["Player in Browser"] --> UI["Static UI<br/>HTML, CSS, JavaScript"]
    UI --> API["Spring REST Controller<br/>PlayGameController"]
    API --> Service["Game Service<br/>PlayGame"]
    Service --> Memory["In-Memory State<br/>ConcurrentHashMap"]

    Service --> Validation["Move Validation"]
    Service --> Gravity["Column Gravity Logic"]
    Service --> WinCheck["Win and Draw Detection"]

    WinCheck --> API
    API --> UI
    UI --> User
```

## Activity Diagram

```mermaid
flowchart TD
    Start([Start]) --> NewGame["Player clicks New Game"]
    NewGame --> Init["Backend initializes 6x7 board"]
    Init --> Render["UI renders empty board"]
    Render --> SelectColumn["Current player selects a column"]
    SelectColumn --> Validate{"Is move valid?"}
    Validate -- No --> Error["Return validation error"]
    Error --> ShowError["UI shows backend error"]
    ShowError --> SelectColumn
    Validate -- Yes --> Drop["Drop piece into lowest empty row"]
    Drop --> CheckWin{"Four connected?"}
    CheckWin -- Yes --> Winner["Return winner"]
    Winner --> ShowWinner["UI shows winning player"]
    ShowWinner --> End([End])
    CheckWin -- No --> CheckDraw{"Board full?"}
    CheckDraw -- Yes --> Draw["Return draw result"]
    Draw --> End
    CheckDraw -- No --> SwitchTurn["Switch active player"]
    SwitchTurn --> SelectColumn
```

## Sequence Diagram

```mermaid
sequenceDiagram
    actor Player
    participant UI as Browser UI
    participant Controller as PlayGameController
    participant Service as PlayGame Service
    participant Store as In-Memory Board Store

    Player->>UI: Click New Game
    UI->>Controller: GET /startGame
    Controller->>Service: startGame(gameId)
    Service->>Store: Create empty 6x7 board
    Store-->>Service: Board initialized
    Service-->>Controller: Game state
    Controller-->>UI: gameId, user IDs
    UI-->>Player: Show empty board

    Player->>UI: Select column
    UI->>Controller: POST /playGame
    Controller->>Service: play(game)
    Service->>Store: Read board by gameId
    Service->>Service: Validate move
    Service->>Service: Drop piece
    Service->>Service: Check win/draw
    Service->>Store: Update board and winner if any
    Service-->>Controller: MoveResult
    Controller-->>UI: Updated board and status
    UI-->>Player: Render latest game state
```

## Class Responsibility Overview

| Class/File | Responsibility |
| --- | --- |
| `GameApplication.java` | Spring Boot application entry point |
| `PlayGameController.java` | Exposes REST endpoints and handles API errors |
| `PlayGame.java` | Owns game state, move validation, gravity logic, winner detection, and draw detection |
| `Game.java` | Request model for move input |
| `NewGame.java` | Response model for new game creation |
| `index.html` | Main browser UI structure |
| `styles.css` | Responsive enterprise-style visual design |
| `app.js` | Frontend state management and API integration |

## Win Detection Approach

After each move, the backend checks from the latest dropped piece in four direction pairs:

| Direction | Direction Pairs |
| --- | --- |
| Horizontal | left and right |
| Vertical | up and down |
| Diagonal 1 | bottom-left to top-right |
| Diagonal 2 | top-left to bottom-right |

If the count reaches 4 or more in any direction, the current user wins.

## Error Handling

The backend returns clear `400 Bad Request` responses for invalid game actions:

- Invalid user ID
- Invalid column
- Full column
- Attempt to play after a game already has a winner

The UI displays these backend errors in the game message area and API activity log.

## Current Scope

This project is intentionally lightweight and focused on demonstrating clean backend logic and an interactive UI. Game state is stored in memory, which is ideal for local demo and recruiter review.

## Future Improvements

- Add persistent storage for game history
- Add user authentication
- Add automated unit tests for horizontal and diagonal wins
- Add online multiplayer using WebSocket events
- Add scoreboard and replay history
- Add Docker support for easier deployment

## Recruiter Summary

This project demonstrates practical full-stack engineering skills:

- Designing REST APIs
- Implementing core game rules
- Managing in-memory state safely
- Building a responsive frontend without heavy frameworks
- Validating backend behavior through the UI
- Presenting system design through architecture, activity, and sequence diagrams
