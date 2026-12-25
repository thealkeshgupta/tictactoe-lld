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
    static final int WIN_SCORE = 10;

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
        return mainDiagonal || offDiagonal;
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
