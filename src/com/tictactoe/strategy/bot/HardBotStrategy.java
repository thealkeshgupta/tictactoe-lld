package com.tictactoe.strategy.bot;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;

import java.util.concurrent.TimeUnit;

/**
 * Implements the Hard bot difficulty using the Minimax algorithm to evaluate
 * optimal moves (win immediately, block opponent wins, or minimize loss).
 *
 * Core Minimax logic implemented with the assistance of an AI coding companion,
 * then reviewed and integrated into the project's BotStrategy interface.
 *
 * Exhaustive search is used for 3x3 boards. Larger boards use a depth- and
 * time-bounded search with a line heuristic, because searching the full game
 * tree of an NxN board (e.g. 5x5) is computationally infeasible.
 */
public class HardBotStrategy implements BotStrategy {

    private static final int MAX_DEPTH_FOR_LARGE_BOARDS = 3;
    private static final long TIME_BUDGET_NANOS = TimeUnit.MILLISECONDS.toNanos(250);

    @Override
    public Move makeMove(Board board) {
        int size = board.getSize();
        char[][] grid = BotMoveHelper.toGrid(board);
        char[] marks = BotMoveHelper.getMarkers(board);
        char botMark = marks[0];
        char opponentMark = marks[1];

        // Take an immediate win if one exists.
        Move move = BotMoveHelper.findWinningMove(grid, botMark, size);
        if (move != null) {
            return move;
        }

        // Block the opponent's immediate win if they have one.
        move = BotMoveHelper.findWinningMove(grid, opponentMark, size);
        if (move != null) {
            return move;
        }

        int maxDepth = size == 3 ? size * size : MAX_DEPTH_FOR_LARGE_BOARDS;
        long deadline = System.nanoTime() + TIME_BUDGET_NANOS;

        // Otherwise pick the best move assuming the opponent plays optimally.
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = null;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] != BotMoveHelper.EMPTY) {
                    continue;
                }
                if (bestMove != null && System.nanoTime() >= deadline) {
                    return bestMove;
                }
                grid[i][j] = botMark;
                int score = minimax(grid, 1, false, botMark, opponentMark, size,
                        maxDepth, deadline, Integer.MIN_VALUE, Integer.MAX_VALUE);
                grid[i][j] = BotMoveHelper.EMPTY;
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = new Move(null, new Cell(i, j));
                }
            }
        }

        if (bestMove == null) {
            throw new IllegalStateException("No valid moves found");
        }
        return bestMove;
    }

    private int minimax(char[][] grid, int depth, boolean maximizing, char botMark,
                        char opponentMark, int size, int maxDepth, long deadline,
                        int alpha, int beta) {
        if (BotMoveHelper.hasWon(grid, botMark, size)) {
            return BotMoveHelper.WIN_SCORE - depth;
        }
        if (BotMoveHelper.hasWon(grid, opponentMark, size)) {
            return depth - BotMoveHelper.WIN_SCORE;
        }
        if (BotMoveHelper.isFull(grid, size)) {
            return 0;
        }
        if (depth >= maxDepth || System.nanoTime() >= deadline) {
            return BotMoveHelper.evaluate(grid, botMark, opponentMark, size);
        }

        if (maximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (grid[i][j] != BotMoveHelper.EMPTY) {
                        continue;
                    }
                    grid[i][j] = botMark;
                    int score = minimax(grid, depth + 1, false, botMark, opponentMark, size,
                            maxDepth, deadline, Math.max(alpha, bestScore), beta);
                    grid[i][j] = BotMoveHelper.EMPTY;
                    bestScore = Math.max(bestScore, score);
                    if (bestScore >= beta) {
                        return bestScore;
                    }
                }
            }
            return bestScore;
        }

        int bestScore = Integer.MAX_VALUE;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] != BotMoveHelper.EMPTY) {
                    continue;
                }
                grid[i][j] = opponentMark;
                int score = minimax(grid, depth + 1, true, botMark, opponentMark, size,
                        maxDepth, deadline, alpha, Math.min(beta, bestScore));
                grid[i][j] = BotMoveHelper.EMPTY;
                bestScore = Math.min(bestScore, score);
                if (bestScore <= alpha) {
                    return bestScore;
                }
            }
        }
        return bestScore;
    }
}
