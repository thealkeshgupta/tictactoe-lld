package com.tictactoe.strategy.bot;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implements the Medium bot difficulty using a rule-based strategy
 * (win immediately, block the opponent's winning move, otherwise pick a random empty cell).
 *
 * Core strategy logic implemented with the assistance of an AI coding companion,
 * then reviewed and integrated into the project's BotStrategy interface.
 */
public class MediumBotStrategy implements BotStrategy {
    private static final Random RANDOM = new Random();

    @Override
    public Move makeMove(Board board) {
        int size = board.getSize();
        char[][] grid = BotMoveHelper.toGrid(board);
        char[] marks = BotMoveHelper.getMarkers(board);

        // Win if possible.
        Move move = BotMoveHelper.findWinningMove(grid, marks[0], size);
        if (move != null) {
            return move;
        }

        // Block the opponent's winning move if needed.
        move = BotMoveHelper.findWinningMove(grid, marks[1], size);
        if (move != null) {
            return move;
        }

        // Otherwise pick a random empty cell.
        List<int[]> emptyCells = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] == BotMoveHelper.EMPTY) {
                    emptyCells.add(new int[]{i, j});
                }
            }
        }

        if (emptyCells.isEmpty()) {
            throw new IllegalStateException("No valid moves found");
        }

        int[] choice = emptyCells.get(RANDOM.nextInt(emptyCells.size()));
        return new Move(null, new Cell(choice[0], choice[1]));
    }
}
