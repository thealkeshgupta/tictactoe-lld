package com.tictactoe.strategy.winning;

import com.tictactoe.model.Board;
import com.tictactoe.model.Move;

public interface WinningStrategy {
    boolean checkWinner(Board board, Move move);

    /**
     * Roll back strategy state when a move is undone.
     * Needed for stateful O(1) strategies.
     */
    default void onMoveUndone(Board board, Move move) {
    }
}
