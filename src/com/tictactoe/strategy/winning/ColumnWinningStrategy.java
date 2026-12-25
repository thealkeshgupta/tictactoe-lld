package com.tictactoe.strategy.winning;

import com.tictactoe.model.Board;
import com.tictactoe.model.Move;
import com.tictactoe.model.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ColumnWinningStrategy implements WinningStrategy {
    private final int boardSize;
    private final List<Map<Player, Integer>> columnLookupTable;

    public ColumnWinningStrategy(int boardSize) {
        this.boardSize = boardSize;
        this.columnLookupTable = new ArrayList<>();

        for(int i = 0; i<boardSize; i++){
            columnLookupTable.add(new HashMap<>());
        }
    }

    @Override
    public boolean checkWinner(Board board, Move move) {
        Player currPlayer = move.getPlayer();
        int currColumn = move.getCell().getCol();

        Map<Player, Integer> currColumnMap = columnLookupTable.get(currColumn);
        int cellsOccupied = currColumnMap.getOrDefault(currPlayer, 0);
        currColumnMap.put(currPlayer, cellsOccupied + 1);

        return currColumnMap.get(currPlayer) == boardSize;
    }

    @Override
    public void onMoveUndone(Board board, Move move) {
        Player currPlayer = move.getPlayer();
        int currColumn = move.getCell().getCol();

        Map<Player, Integer> currColumnMap = columnLookupTable.get(currColumn);
        int cellsOccupied = currColumnMap.getOrDefault(currPlayer, 0);
        if (cellsOccupied <= 1) {
            currColumnMap.remove(currPlayer);
        } else {
            currColumnMap.put(currPlayer, cellsOccupied - 1);
        }
    }
}
