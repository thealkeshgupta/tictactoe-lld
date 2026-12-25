package com.tictactoe.strategy.bot;

import com.tictactoe.model.Board;
import com.tictactoe.model.Move;

public interface BotStrategy {

    Move makeMove(Board board);
}
