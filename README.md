# Tic-Tac-Toe (LLD)

A structured Low Level Design Machine Coding for Tic-Tac-Toe game.

---

## Step 0: Alignment & Clarification
Before jumping into features or code, align on the problem scope and confirm the basic understanding of the domain. Ask **3 core system-level questions**:

1. **System Type:** Are we designing an **Entity-based system** or a **Simulation / Turn-based game**?
2. **Storage / Persistence:** Should data be **persisted in a Database**, or kept **In-Memory** (data structures in RAM)?
3. **User Interaction:** How will the user interact with the system?
   - REST **API**
   - **CLI** (Command Line Interface)
   - **Hardcoded `main()`** driver (often preferred in timed rounds for simplicity)

---

## Step 1: Requirements Gathering (Requirements -> Design)
List all functional requirements, constraints, and extensibility expectations, and immediately map each requirement to its corresponding design decision or pattern.


| ID | Requirement | Design Decision / Pattern |
| :--- | :--- | :--- |
| **R1** | `N x N` board of cells | `Board` owns its `N x N` `Cells` (**Composition**) |
| **R2** | `2` to `N - 1` players | `GameBuilder` validates (**Builder Pattern**) |
| **R3** | User-chosen symbols, no repeats | `GameBuilder` validates (**Builder Pattern**) |
| **R4** | At most `1` bot | `GameBuilder` validates (**Builder Pattern**) |
| **R5** | Bot difficulty: `easy` / `medium` / `hard` | `BotPlayingStrategy` + **Factory Pattern** |
| **R6** | Configurable winning rules | `WinningStrategy` + **Factory Pattern** |
| **R7** | Global undo of the last move | `Move` list + `GameSnapshot` |

### Deep Dive: Undo — The Trade-offs (R7)

| Algorithm | Undo Time | Extra Memory | Watch Out For |
| :--- | :--- | :--- | :--- |
| **1. Stack of moves** | `O(1)` | One `Move` per move | Moves that change several cells |
| **2. Replay `n - 1` moves** | `O(n)` | One `Move` per move | Slower as the game grows |
| **3. Snapshot per move** | `O(1)` | `N x N` cells per move | Memory: every move copies the board |

> **Decision for Tic-Tac-Toe:** The board is tiny, so **Approach 3 (Snapshot per move)** is simple and fast (while Stack also works). **We will proceed to implement the Snapshot algorithm for Undo.**

---

## Step 2: Class Diagrams & Design Patterns (UML)

### Part 1: Core Model (`Game`, `Board`, `Cell`)

```mermaid
classDiagram
    class Game {
        -Board board
        -List~Player~ players
        -List~WinningStrategy~ winningStrategies
        -List~Move~ moves
        -Deque~GameSnapshot~ snapshots
        -GameState gameState
        -int nextPlayerIndex
        -Player winner
        +makeMove(row: int, col: int) Move
        +makeBotMove() Move
        +undo() void
        +getCurrentPlayer() Player
    }

    class Board {
        -int size
        -List~List~Cell~~ cells
        +getCell(row: int, col: int) Cell
        +emptyCells() List~Cell~
        +isFull() boolean
        +copy() Board
    }

    class Cell {
        -int row
        -int col
        -CellState cellState
        -Symbol symbol
        +fill(symbol: Symbol) void
        +clear() void
        +block() void
    }

    class Move {
        -Player player
        -Cell cell
    }

    class GameSnapshot {
        -Board board
        -int nextPlayerIndex
        -GameState gameState
    }

    class Symbol {
        -char character
    }

    class GameState {
        <<enumeration>>
        IN_PROGRESS
        WON
        DRAW
    }

    class CellState {
        <<enumeration>>
        EMPTY
        FILLED
        BLOCKED
    }

    Game *-- "1" Board
    Game *-- "*" Move
    Game *-- "*" GameSnapshot
    Game --> "1" GameState
    Board *-- "*" Cell
    Cell --> "1" CellState
    Cell --> "0..1" Symbol
```

---

### Part 2: Players & Bots (Inheritance + Strategy + Factory)

```mermaid
classDiagram
    class Player {
        <<abstract>>
        -String name
        -Symbol symbol
        -PlayerType playerType
    }

    class HumanPlayer {
    }

    class BotPlayer {
        -BotDifficultyLevel difficultyLevel
        -BotPlayingStrategy playingStrategy
        +decideMove(board: Board) Move
    }

    class PlayerType {
        <<enumeration>>
        HUMAN
        BOT
    }

    class BotDifficultyLevel {
        <<enumeration>>
        EASY
        MEDIUM
        HARD
    }

    class PlayerFactory {
        +createHumanPlayer(name: String, symbol: Symbol) HumanPlayer
        +createBotPlayer(name: String, symbol: Symbol, level: BotDifficultyLevel) BotPlayer
    }

    class BotPlayingStrategy {
        <<interface>>
        +decideMove(board: Board, botSymbol: Symbol) Move
    }

    class EasyBotPlayingStrategy {
        +decideMove(board: Board, botSymbol: Symbol) Move
    }

    class MediumBotPlayingStrategy {
        +decideMove(board: Board, botSymbol: Symbol) Move
    }

    class HardBotPlayingStrategy {
        +decideMove(board: Board, botSymbol: Symbol) Move
    }

    class BotPlayingStrategyFactory {
        +get(level: BotDifficultyLevel) BotPlayingStrategy
    }

    Player <|-- HumanPlayer
    Player <|-- BotPlayer
    Player --> "1" PlayerType
    BotPlayer --> "1" BotDifficultyLevel
    BotPlayer --> "1" BotPlayingStrategy

    PlayerFactory ..> HumanPlayer : creates
    PlayerFactory ..> BotPlayer : creates

    BotPlayingStrategy <|.. EasyBotPlayingStrategy : first empty cell
    BotPlayingStrategy <|.. MediumBotPlayingStrategy : win if it can
    BotPlayingStrategy <|.. HardBotPlayingStrategy : win, block, centre, corner
    BotPlayingStrategyFactory ..> BotPlayingStrategy : returns one
```

---

### Part 3: Winning Rules (Strategy + Factory)

```mermaid
classDiagram
    class Game {
        -List~WinningStrategy~ winningStrategies
        +makeMove(row: int, col: int) Move
    }

    class WinningStrategy {
        <<interface>>
        +isWinningMove(board: Board, move: Move) boolean
    }

    class RowWinningStrategy {
        +isWinningMove(board: Board, move: Move) boolean
    }

    class ColumnWinningStrategy {
        +isWinningMove(board: Board, move: Move) boolean
    }

    class DiagonalWinningStrategy {
        +isWinningMove(board: Board, move: Move) boolean
    }

    class BlockWinningStrategy {
        +isWinningMove(board: Board, move: Move) boolean
    }

    class WinningStrategyType {
        <<enumeration>>
        ROW
        COLUMN
        DIAGONAL
        BLOCK_2X2
    }

    class WinningStrategyFactory {
        +get(type: WinningStrategyType) WinningStrategy
    }

    Game --> "1..*" WinningStrategy
    WinningStrategy <|.. RowWinningStrategy : full row
    WinningStrategy <|.. ColumnWinningStrategy : full column
    WinningStrategy <|.. DiagonalWinningStrategy : full diagonal
    WinningStrategy <|.. BlockWinningStrategy : full 2x2 block
    WinningStrategyFactory ..> WinningStrategy : returns one
    WinningStrategyFactory ..> WinningStrategyType : uses
```

---

### Part 4: Full System Overview

```mermaid
classDiagram
    %% Creation
    class GameBuilder {
        -int boardSize
        -List~Player~ players
        -List~WinningStrategy~ winningStrategies
        +build() Game
    }

    GameBuilder ..> Game : validates & creates

    %% Core Model Relationships
    Game *-- "1" Board
    Game *-- "*" Move
    Game *-- "*" GameSnapshot
    Game o-- "2..N-1" Player
    Game --> "1..*" WinningStrategy
    Board *-- "*" Cell
    Cell --> "0..1" Symbol

    %% Players & Bots
    class Player {
        <<abstract>>
    }
    Player <|-- HumanPlayer
    Player <|-- BotPlayer
    PlayerFactory ..> HumanPlayer : creates
    PlayerFactory ..> BotPlayer : creates

    BotPlayer --> "1" BotPlayingStrategy
    BotPlayingStrategyFactory ..> BotPlayingStrategy : returns one

    class BotPlayingStrategy {
        <<interface>>
    }
    BotPlayingStrategy <|.. EasyBotPlayingStrategy
    BotPlayingStrategy <|.. MediumBotPlayingStrategy
    BotPlayingStrategy <|.. HardBotPlayingStrategy

    %% Winning Rules
    WinningStrategyFactory ..> WinningStrategy : returns one

    class WinningStrategy {
        <<interface>>
    }
    WinningStrategy <|.. RowWinningStrategy
    WinningStrategy <|.. ColumnWinningStrategy
    WinningStrategy <|.. DiagonalWinningStrategy
    WinningStrategy <|.. BlockWinningStrategy
```

---
