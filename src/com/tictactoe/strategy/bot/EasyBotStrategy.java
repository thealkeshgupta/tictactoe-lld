package com.tictactoe.strategy.bot;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;
import com.tictactoe.model.enums.CellState;

public class EasyBotStrategy implements BotStrategy {
    @Override
    public Move makeMove(Board board) {
        for(int i = 0; i<board.getSize(); i++){
            for(int j = 0; j<board.getSize(); j++){
                if(board.getCells().get(i).get(j).getCellState().equals(CellState.EMPTY)){
                    return new Move(null, new Cell(i, j));
                }
            }
        }

        throw new IllegalStateException("No valid moves found");
    }
}
