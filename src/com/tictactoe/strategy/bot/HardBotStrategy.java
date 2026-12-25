package com.tictactoe.strategy.bot;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;

/**
 * Implements the Hard bot difficulty using the Minimax algorithm to evaluate
 * optimal moves (win immediately, block opponent wins, or minimize loss).
 *
 * Core Minimax logic implemented with the assistance of an AI coding companion,
 * then reviewed and integrated into the project's BotStrategy interface.
 */
public class HardBotStrategy implements BotStrategy {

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

        // Otherwise pick the best move assuming the opponent plays optimally.
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = null;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (grid[i][j] != BotMoveHelper.EMPTY) {
                    continue;
                }
                grid[i][j] = botMark;
                int score = minimax(grid, 1, false, botMark, opponentMark, size,
                        Integer.MIN_VALUE, Integer.MAX_VALUE);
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
                        char opponentMark, int size, int alpha, int beta) {
        if (BotMoveHelper.hasWon(grid, botMark, size)) {
            return BotMoveHelper.WIN_SCORE - depth;
        }
        if (BotMoveHelper.hasWon(grid, opponentMark, size)) {
            return depth - BotMoveHelper.WIN_SCORE;
        }
        if (BotMoveHelper.isFull(grid, size)) {
            return 0;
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
                            Math.max(alpha, bestScore), beta);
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
                        alpha, Math.min(beta, bestScore));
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
