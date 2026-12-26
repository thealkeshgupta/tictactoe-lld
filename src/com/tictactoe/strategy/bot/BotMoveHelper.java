package com.tictactoe.strategy.bot;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;
import com.tictactoe.model.enums.CellState;
import com.tictactoe.model.enums.PlayerType;
import com.tictactoe.model.player.Player;

import java.util.LinkedHashMap;
import java.util.Map;

class BotMoveHelper {
    static final char EMPTY = '\0';
    static final int WIN_SCORE = 1_000_000;

    private BotMoveHelper() {
    }

    static char[][] toGrid(Board board) {
        int size = board.getSize();
        char[][] grid = new char[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                Cell cell = board.getCells().get(i).get(j);
                grid[i][j] = cell.getCellState().equals(CellState.FILLED) && cell.getPlayer() != null
                        ? cell.getPlayer().getSymbol().getX()
                        : EMPTY;
            }
        }
        return grid;
    }

    // Returns {botMark, opponentMark} inferred from the filled cells on the board.
    static char[] getMarkers(Board board) {
        Map<Character, Integer> counts = new LinkedHashMap<>();
        char botMark = EMPTY;
        char humanMark = EMPTY;

        for (int i = 0; i < board.getSize(); i++) {
            for (int j = 0; j < board.getSize(); j++) {
                Cell cell = board.getCells().get(i).get(j);
                if (!cell.getCellState().equals(CellState.FILLED) || cell.getPlayer() == null) {
                    continue;
                }
                Player player = cell.getPlayer();
                char mark = player.getSymbol().getX();
                counts.put(mark, counts.getOrDefault(mark, 0) + 1);
                if (player.getPlayerType() == PlayerType.BOT) {
                    botMark = mark;
                } else if (humanMark == EMPTY) {
                    humanMark = mark;
                }
            }
        }

        if (botMark == EMPTY) {
            if (counts.isEmpty()) {
                return new char[]{'X', 'O'};
            }
            // Bot has not played yet, so the player with the most marks just moved.
            char opponentMark = mostFrequentMark(counts);
            return new char[]{otherMark(opponentMark, counts), opponentMark};
        }

        char opponentMark = (humanMark == EMPTY || humanMark == botMark)
                ? otherMark(botMark, counts)
                : humanMark;
        return new char[]{botMark, opponentMark};
    }

    // Returns the first empty cell that would complete a line for mark, or null.
    static Move findWinningMove(char[][] grid, char mark, int size) {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] != EMPTY) {
                    continue;
                }
                grid[i][j] = mark;
                boolean winning = hasWon(grid, mark, size);
                grid[i][j] = EMPTY;
                if (winning) {
                    return new Move(null, new Cell(i, j));
                }
            }
        }
        return null;
    }

    static boolean hasWon(char[][] grid, char mark, int size) {
        for (int i = 0; i < size; i++) {
            boolean rowWon = true;
            boolean columnWon = true;
            for (int j = 0; j < size; j++) {
                rowWon &= grid[i][j] == mark;
                columnWon &= grid[j][i] == mark;
            }
            if (rowWon || columnWon) {
                return true;
            }
        }

        boolean mainDiagonal = true;
        boolean offDiagonal = true;
        for (int i = 0; i < size; i++) {
            mainDiagonal &= grid[i][i] == mark;
            offDiagonal &= grid[i][size - 1 - i] == mark;
        }
        if (mainDiagonal || offDiagonal) {
            return true;
        }

        // Mirror BlockWinningStrategy: four marks in any 2x2 block also wins.
        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - 1; j++) {
                if (grid[i][j] == mark && grid[i][j + 1] == mark
                        && grid[i + 1][j] == mark && grid[i + 1][j + 1] == mark) {
                    return true;
                }
            }
        }
        return false;
    }

    // Heuristic score for non-terminal positions (positive favours botMark).
    static int evaluate(char[][] grid, char botMark, char opponentMark, int size) {
        int score = 0;
        for (int i = 0; i < size; i++) {
            score += evaluateLine(grid, i, 0, 0, 1, size, botMark, opponentMark);
            score += evaluateLine(grid, 0, i, 1, 0, size, botMark, opponentMark);
        }
        score += evaluateLine(grid, 0, 0, 1, 1, size, botMark, opponentMark);
        score += evaluateLine(grid, 0, size - 1, 1, -1, size, botMark, opponentMark);

        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - 1; j++) {
                int bot = 0;
                int opponent = 0;
                for (int r = 0; r < 2; r++) {
                    for (int c = 0; c < 2; c++) {
                        char cell = grid[i + r][j + c];
                        if (cell == botMark) bot++;
                        else if (cell == opponentMark) opponent++;
                    }
                }
                score += lineScore(bot, opponent);
            }
        }
        return score;
    }

    private static int evaluateLine(char[][] grid, int row, int col, int rowStep, int colStep,
                                    int length, char botMark, char opponentMark) {
        int bot = 0;
        int opponent = 0;
        for (int k = 0; k < length; k++) {
            char cell = grid[row + k * rowStep][col + k * colStep];
            if (cell == botMark) bot++;
            else if (cell == opponentMark) opponent++;
        }
        return lineScore(bot, opponent);
    }

    private static int lineScore(int bot, int opponent) {
        if (bot > 0 && opponent > 0) {
            return 0; // Contested line cannot be completed by either player.
        }
        int marks = Math.max(bot, opponent);
        int weight = marks * marks * marks;
        return bot > 0 ? weight : -weight;
    }

    static boolean isFull(char[][] grid, int size) {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    private static char mostFrequentMark(Map<Character, Integer> counts) {
        char best = EMPTY;
        int bestCount = -1;
        for (Map.Entry<Character, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > bestCount) {
                bestCount = entry.getValue();
                best = entry.getKey();
            }
        }
        return best;
    }

    private static char otherMark(char mark, Map<Character, Integer> counts) {
        for (char candidate : counts.keySet()) {
            if (candidate != mark) {
                return candidate;
            }
        }
        return mark == 'X' ? 'O' : 'X';
    }
}
