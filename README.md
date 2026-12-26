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
| **R5** | Bot difficulty: `easy` / `medium` / `hard` | `BotStrategy` + **Factory Pattern** |
| **R6** | Configurable winning rules | `WinningStrategy` + **Strategy Pattern** (`Client` wires the strategies) |
| **R7** | Global undo of the last move | `Move` list + `GameSnapshot` |

**Winning rules wired in `Client`:** a player wins by filling a **full row**, a **full column**, a **full diagonal**, **or all 4 cells of any 2×2 block** (`BlockWinningStrategy`). All four rules are checked after every move, and each strategy rolls back its own counters on undo via `onMoveUndone(...)`.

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
        -int playerId
        -Symbol symbol
        -PlayerType playerType
        +makeMove(board: Board) Move
    }

    class HumanPlayer {
        +makeMove(board: Board) Move
    }

    class BotPlayer {
        -BotStrategyLevel level
        -BotStrategy botStrategy
        +makeMove(board: Board) Move
    }

    class PlayerType {
        <<enumeration>>
        HUMAN
        BOT
    }

    class BotStrategyLevel {
        <<enumeration>>
        EASY
        MEDIUM
        HARD
    }

    class BotStrategyFactory {
        +getBotStrategy(level: BotStrategyLevel) BotStrategy
    }

    class BotStrategy {
        <<interface>>
        +makeMove(board: Board) Move
    }

    class EasyBotStrategy {
        +makeMove(board: Board) Move
    }

    class MediumBotStrategy {
        +makeMove(board: Board) Move
    }

    class HardBotStrategy {
        -int MAX_DEPTH_FOR_LARGE_BOARDS
        -long TIME_BUDGET_NANOS
        +makeMove(board: Board) Move
        -minimax(grid, depth, alpha, beta) int
    }

    class BotMoveHelper {
        +toGrid(board: Board) char[][]
        +getMarkers(board: Board) char[]
        +findWinningMove(grid, mark, size) Move
        +hasWon(grid, mark, size) boolean
        +evaluate(grid, botMark, opponentMark, size) int
    }

    Player <|-- HumanPlayer
    Player <|-- BotPlayer
    Player --> "1" PlayerType
    BotPlayer --> "1" BotStrategyLevel
    BotPlayer --> "1" BotStrategy
    BotPlayer ..> BotStrategyFactory : selects via

    BotStrategy <|.. EasyBotStrategy : first empty cell
    BotStrategy <|.. MediumBotStrategy : win, block, random
    BotStrategy <|.. HardBotStrategy : win, block, bounded look-ahead
    BotStrategyFactory ..> BotStrategy : returns one
    EasyBotStrategy ..> BotMoveHelper : uses
    MediumBotStrategy ..> BotMoveHelper : uses
    HardBotStrategy ..> BotMoveHelper : uses
```

`BotMoveHelper` is shared by the bot strategies. Its `hasWon(...)` mirrors every game rule — full row, full column, full diagonal, **and 2×2 block** — so the bot's immediate win/block checks agree with `Game`'s winning strategies. `evaluate(...)` scores unfinished positions for the bounded search used on larger boards.

---

### Part 3: Winning Rules (Strategy)

```mermaid
classDiagram
    class Game {
        -List~WinningStrategy~ winningStrategies
        +makeMove() void
        +checkMove(move: Move) boolean
    }

    class WinningStrategy {
        <<interface>>
        +checkWinner(board: Board, move: Move) boolean
        +onMoveUndone(board: Board, move: Move) void
    }

    class RowWinningStrategy {
        -List~Map~ rowLookupTable
        +checkWinner(board: Board, move: Move) boolean
        +onMoveUndone(board: Board, move: Move) void
    }

    class ColumnWinningStrategy {
        -List~Map~ columnLookupTable
        +checkWinner(board: Board, move: Move) boolean
        +onMoveUndone(board: Board, move: Move) void
    }

    class DiagonalWinningStrategy {
        -Map~Player, Integer~ onDiagonalMap
        -Map~Player, Integer~ offDiagonalMap
        +checkWinner(board: Board, move: Move) boolean
        +onMoveUndone(board: Board, move: Move) void
    }

    class BlockWinningStrategy {
        -List~List~Map~~ blockLookupTable
        +checkWinner(board: Board, move: Move) boolean
        +onMoveUndone(board: Board, move: Move) void
    }

    Game --> "1..*" WinningStrategy
    WinningStrategy <|.. RowWinningStrategy : full row
    WinningStrategy <|.. ColumnWinningStrategy : full column
    WinningStrategy <|.. DiagonalWinningStrategy : full diagonal
    WinningStrategy <|.. BlockWinningStrategy : full 2x2 block
```

`BlockWinningStrategy` looks at every 2×2 block that contains the move just played and counts that player's marks in those blocks; reaching **4** marks in any 2×2 block wins. Like the other three strategies, it keeps lookup maps so checking a move is `O(1)` (up to 4 blocks per move) and undo rolls back its counters via `onMoveUndone(...)`. `Client` constructs and passes the four strategies directly to `Game`.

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

    BotPlayer --> "1" BotStrategy
    BotPlayer ..> BotStrategyFactory : selects via

    class BotStrategy {
        <<interface>>
    }
    BotStrategy <|.. EasyBotStrategy
    BotStrategy <|.. MediumBotStrategy
    BotStrategy <|.. HardBotStrategy

    class BotMoveHelper {
        +hasWon(...) boolean
        +evaluate(...) int
    }
    EasyBotStrategy ..> BotMoveHelper
    MediumBotStrategy ..> BotMoveHelper
    HardBotStrategy ..> BotMoveHelper
    BotStrategyFactory ..> BotStrategy : returns one

    %% Winning Rules
    class WinningStrategy {
        <<interface>>
    }
    WinningStrategy <|.. RowWinningStrategy
    WinningStrategy <|.. ColumnWinningStrategy
    WinningStrategy <|.. DiagonalWinningStrategy
    WinningStrategy <|.. BlockWinningStrategy
```

---

## Step 3: Project Structure (Current Implementation)

```text
src/com/tictactoe/
├── Client.java                         # Entry point / game setup
├── controller/
│   └── GameController.java             # Facade for game operations
├── model/
│   ├── Board.java                      # N x N grid, validation, board update/print, deep copy
│   ├── Cell.java                       # Row/col + state + occupying player, deep copy
│   ├── Game.java                       # Core game loop + move/undo/win-draw handling
│   ├── GameSnapshot.java               # Snapshot of board/turn/status/winner/moves for undo
│   ├── Move.java                       # Player + target cell
│   ├── Symbol.java                     # Symbol metadata (char + name)
│   ├── UndoException.java              # Signal used when human requests undo
│   ├── enums/
│   │   ├── BotStrategyLevel.java       # EASY, MEDIUM, HARD
│   │   ├── CellState.java              # EMPTY, FILLED, BLOCKED
│   │   ├── GameStatus.java             # IN_PROGRESS, WON, DRAW
│   │   └── PlayerType.java             # HUMAN, BOT
│   └── player/
│       ├── Player.java                 # Abstract base (name, id, symbol, type)
│       ├── HumanPlayer.java            # Reads row/col from console (or 'u' for undo)
│       └── BotPlayer.java              # Delegates move decision to BotStrategy
├── factory/
│   └── BotStrategyFactory.java         # Maps BotStrategyLevel -> BotStrategy
└── strategy/
    ├── bot/
    │   ├── BotStrategy.java            # Strategy interface
    │   ├── BotMoveHelper.java          # Grid/markers, win checks (incl. 2x2), position scoring
    │   ├── EasyBotStrategy.java        # First empty cell
    │   ├── MediumBotStrategy.java      # Win > Block > Random
    │   └── HardBotStrategy.java        # Win > Block > bounded look-ahead
    └── winning/
        ├── WinningStrategy.java        # Strategy interface (+ onMoveUndone hook)
        ├── RowWinningStrategy.java     # Full row check (O(1) map + undo rollback)
        ├── ColumnWinningStrategy.java  # Full column check (O(1) map + undo rollback)
        ├── DiagonalWinningStrategy.java# Main/off diagonal check (O(1) map + undo rollback)
        └── BlockWinningStrategy.java   # Full 2x2 block check (O(1) maps + undo rollback)
```

---

## Step 4: Game Execution Flow

The current implementation uses a `main()` driver (`Client`) and a `GameController` facade.

```mermaid
flowchart TD
    A[Client.main] --> B[Create Players / Symbols / Strategies]
    B --> C[GameController.startGame]
    C --> D[Game.Builder validates & builds Game]
    D --> E{GameStatus == IN_PROGRESS?}
    E -- Yes --> F[GameController.printBoard]
    F --> G[GameController.makeMove]
    G --> H[Game.makeMove]
    H --> E
    E -- No --> I{GameStatus}
    I -- DRAW --> J[Print draw message]
    I -- WON --> K[Print winner name]
```

**Key responsibilities:**
- `Client`: wires concrete players, strategies, and starts the loop.
- `GameController`: thin facade over `Game`/`Board` operations.
- `Game`: owns turn order, move validation flow, win/draw evaluation, and state transitions.
- `Board`: validates bounds/occupied cells and applies the move to the grid.

---

## Step 5: `makeMove()` Flow

### 5.1 Common `Game.makeMove()` flow (used for both Human and Bot)

`Game.makeMove()` is the central turn executor. It asks the current `Player` (polymorphically) to produce a `Move`, applies it to the board, evaluates game state, and advances turn.

```mermaid
flowchart TD
    A[Game.makeMove called] --> B[Get current player by turn index]
    B --> C[Call player.makeMove board]
    C --> D[Receive Move with target cell]
    D --> E[Board.updateBoard validates and applies move]
    E --> F{Valid move?}
    F -- No: out of bounds / filled cell --> G[Print error and retry makeMove]
    F -- Yes --> H[Mark cell as FILLED and store player]
    H --> I[Add move to moves list]
    I --> J[Check all configured WinningStrategies]
    J --> K{Any strategy returns win?}
    K -- Yes --> L[Set gameStatus = WON and winner = player]
    K -- No --> M{Board full? moves == size * size}
    M -- Yes --> N[Set gameStatus = DRAW]
    M -- No --> O[Advance currentPlayer to next player]
```

### 5.2 Human player `makeMove()` flow

`HumanPlayer.makeMove()` takes input from console and returns a `Move` pointing to the selected cell. The `Game`/`Board` performs actual validation.

```mermaid
flowchart TD
    A[Game.makeMove calls HumanPlayer.makeMove] --> B[Prompt: Enter a row]
    B --> C[Read row from Scanner]
    C --> D[Prompt: Enter a column]
    D --> E[Read col from Scanner]
    E --> F[Create Move with HumanPlayer + new Cell row,col]
    F --> G[Return Move to Game]
    G --> H[Board.updateBoard validates bounds and cell state]
    H --> I{Valid?}
    I -- No --> J[Game catches exception and retries makeMove]
    I -- Yes --> K[Cell marked FILLED and move recorded]
```

### 5.3 Bot player `makeMove()` flow

`BotPlayer.makeMove()` delegates the decision to the configured `BotStrategy` (selected by `BotStrategyFactory` based on `BotStrategyLevel`), then attaches the bot as the move owner.

```mermaid
flowchart TD
    A[Game.makeMove calls BotPlayer.makeMove] --> B[BotPlayer selects strategy via BotStrategyFactory/constructor]
    B --> C[Delegate to BotStrategy.makeMove board]
    C --> D{Bot difficulty}
    D -- EASY --> E[EasyBotStrategy picks first empty cell]
    D -- MEDIUM --> F[MediumBotStrategy: win, block, then random]
    D -- HARD --> G[HardBotStrategy: win/block, then bounded look-ahead]
    E --> H[Strategy returns Move with selected cell]
    F --> H
    G --> H
    H --> I[BotPlayer sets move.player = this bot]
    I --> J[Return Move to Game for validation and apply]
```

> For the detailed decision logic inside each strategy — including why the hard bot uses bounded look-ahead on boards larger than 3x3 — see **Step 6** below.

---

## Step 6: Bot Strategy Decision Flows

### 6.1 Easy Bot (`EasyBotStrategy`)
Picks the first available empty cell (row-wise scan).

```mermaid
flowchart TD
    A[Start] --> B[Scan board row by row, col by col]
    B --> C{Cell is EMPTY?}
    C -- Yes --> D[Return Move to that cell]
    C -- No --> E[Check next cell]
    E --> B
    B --> F{No empty cell found}
    F --> G[Throw IllegalStateException]
```

### 6.2 Medium Bot (`MediumBotStrategy`)
Tries to win, then block opponent, else chooses a random empty cell. Win/block checks use `BotMoveHelper.hasWon(...)`, which covers full rows, full columns, full diagonals, **and 2×2 blocks**.

```mermaid
flowchart TD
    A[Start] --> B[Build char grid + infer bot/opponent marks]
    B --> C{Can bot win now?}
    C -- Yes --> D[Return winning move]
    C -- No --> E{Can opponent win next?}
    E -- Yes --> F[Return blocking move]
    E -- No --> G[Collect all empty cells]
    G --> H{Any empty cell?}
    H -- No --> I[Throw IllegalStateException]
    H -- Yes --> J[Pick random empty cell]
    J --> K[Return move]
```

### 6.3 Hard Bot (`HardBotStrategy`)
First checks for an immediate win or block (using `BotMoveHelper`, which knows about all four winning rules including 2×2 blocks). Then it looks ahead at possible future moves:

- **3×3 board:** checks the whole game to the end (exhaustive minimax with alpha-beta pruning), so it plays optimally.
- **Larger boards (e.g. 5×5):** checking every possible continuation is far too slow, so it only looks **3 moves ahead** and stops after **250 ms**, then picks the best move found so far. Unfinished positions are scored by `BotMoveHelper.evaluate(...)`, which rewards rows, columns, diagonals, and 2×2 blocks where only that player has marks (and penalizes the opponent's such lines).

```mermaid
flowchart TD
    A[Start] --> B[Build char grid + infer bot/opponent marks]
    B --> C{Immediate winning move?}
    C -- Yes --> D[Return winning move]
    C -- No --> E{Immediate blocking move?}
    E -- Yes --> F[Return blocking move]
    E -- No --> G{Board size == 3?}
    G -- Yes --> H[Search full game to the end]
    G -- No: larger board --> I[Set limit: 3 moves ahead + 250 ms]
    H --> J[For each empty cell: simulate bot move]
    I --> J
    J --> K[Look ahead, alternating bot and opponent]
    K --> L{Reached end, depth/time limit?}
    L -- End of game --> M[Win / loss / draw score]
    L -- Cut off early --> N[Score board with BotMoveHelper.evaluate]
    M --> O[Undo simulation]
    N --> O
    O --> P{More empty cells and time left?}
    P -- Yes --> J
    P -- No --> Q[Select move with best score]
    Q --> R[Return best move]
```

**Scoring (as implemented):**
- Bot win: `WIN_SCORE - depth` (`WIN_SCORE = 1_000_000`, prefers faster wins)
- Opponent win: `depth - WIN_SCORE` (prefers slower losses)
- Draw/full board: `0`
- Cut-off position: `BotMoveHelper.evaluate(...)` scores unblocked rows, columns, diagonals, and 2×2 blocks by how many marks of one player they contain (`marks³`), always well below `WIN_SCORE` so a real win beats a good-looking position.
- Alpha-beta pruning skips branches that cannot improve the final decision.

### Why the 5×5 board used to appear stuck on the bot's turn
`Client` uses the `HARD` bot. Previously the hard bot tried to check **every possible way the rest of the game could play out** from every empty cell. On 3×3 that is small enough, but on 5×5 the number of possibilities explodes and the bot never returned a move — so the game looked frozen at `It's Mark's turn`.

The fix caps how far (3 moves) and how long (250 ms) the hard bot searches on boards larger than 3×3, and gives it a simple way to judge a position when it stops early. The bot now responds in a few milliseconds on 5×5. Since `BlockWinningStrategy` was also added to `Client`, `BotMoveHelper.hasWon(...)` was updated to recognize 2×2 block wins so the bot's win/block checks match the actual game rules.

---

## Step 7: Winning Evaluation Flow

After a valid move is applied, `Game` checks all configured winning strategies: `RowWinningStrategy` (full row), `ColumnWinningStrategy` (full column), `DiagonalWinningStrategy` (full main/off diagonal), and `BlockWinningStrategy` (4 marks in a 2×2 block). The bot strategies use the same four rules via `BotMoveHelper.hasWon(...)`, so what the bot tries to win or block always matches what `Game` accepts as a win.

```mermaid
flowchart TD
    A[Move applied to board] --> B[hasWon = false]
    B --> C[Iterate winningStrategies]
    C --> D[strategy.checkWinner board, move]
    D --> E[hasWon = hasWon OR result]
    E --> F{More strategies?}
    F -- Yes --> C
    F -- No --> G{hasWon?}
    G -- Yes --> H[Set status WON and winner]
    G -- No --> I{moves == size * size?}
    I -- Yes --> J[Set status DRAW]
    I -- No --> K[Advance to next player]
```

---

## Step 8: Undo Flow (Snapshot Approach)

Undo is implemented using the **Snapshot approach** (R7): before each valid move is applied, the game saves a `GameSnapshot` containing the previous state. Undo restores that snapshot in `O(1)`.

### What is stored in a snapshot
- Deep copy of `Board` (new `Board` + copied `Cell` objects)
- `currentPlayer` index
- `gameStatus`
- `winner`
- Copy of `moves` list

### Why this works well here
- Tic-Tac-Toe state is small, so copying the board is cheap.
- Restoring a snapshot is simple and safe (no risk of forgetting to revert one field).
- Winning strategies are `O(1)` and stateful (row/column/diagonal/2×2 block maps), so undo also rolls back strategy counters via `WinningStrategy.onMoveUndone(...)` before restoring the snapshot.

### Generic undo rule (implemented)
- **Undo primitive:** undo exactly **1 last move** (pop one snapshot and restore state).
- **Human undo request:** when a human types `u`, `Game` undoes 1 move, then keeps undoing while the current turn is not that same human (or until no history remains).
- This is generic (no special case for "bot moved last" vs "human moved last") and supports back-to-back undo.

### 8.1 Snapshot save + undo trigger during `makeMove()`

```mermaid
flowchart TD
    A[Current player.makeMove board] --> B{Human typed 'u'?}
    B -- Yes --> C[HumanPlayer throws UndoException]
    C --> D[Game catches UndoException]
    D --> E[handleUndoRequest requester]
    B -- No / Bot move --> F[Move returned]
    F --> G[Create GameSnapshot from current state]
    G --> H[Board.updateBoard validates and applies move]
    H --> I{Valid move?}
    I -- No --> J[No snapshot pushed; show error and retry]
    I -- Yes --> K[Push snapshot to snapshots stack]
    K --> L[Add move / check win / check draw / advance turn]
```

### 8.2 `handleUndoRequest()` (generic human-undo rule)

```mermaid
flowchart TD
    A[handleUndoRequest requester] --> B[undoLastMove]
    B --> C{Move undone?}
    C -- No --> D[Print: Nothing to undo]
    C -- Yes --> E{History exists AND current player != requester?}
    E -- Yes --> F[undoLastMove]
    F --> E
    E -- No --> G{current player != requester AND no history?}
    G -- Yes --> H[Print: reached earliest state + whose turn]
    G -- No --> I[Return to game loop; requester can play]
```

### 8.3 `undoLastMove()` (snapshot restore + strategy rollback)

```mermaid
flowchart TD
    A[undoLastMove] --> B{snapshots stack empty?}
    B -- Yes --> C[Return false]
    B -- No --> D[Get last move from moves list]
    D --> E[For each WinningStrategy: onMoveUndone board, lastMove]
    E --> F[Pop snapshot]
    F --> G[Restore board/currentPlayer/gameStatus/winner/moves]
    G --> H[Return true]
```

### Example outcomes (same generic rule)
- **Human vs Bot, bot moved last (now human's turn):** undo bot move, then undo human move -> human's turn again.
- **Human vs Bot, human moved last but bot already responded:** same result when human gets control next (undo bot move, then undo human move).
- **Human vs Human:** undo until the requesting human's turn is restored (usually undoes 2 plies so the same player can replay).
---
