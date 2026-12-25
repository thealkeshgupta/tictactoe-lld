package com.tictactoe.strategy.winning;

import com.tictactoe.model.Board;
import com.tictactoe.model.Move;

public interface WinningStrategy {
    boolean checkWinner(Board board, Move move);
}
