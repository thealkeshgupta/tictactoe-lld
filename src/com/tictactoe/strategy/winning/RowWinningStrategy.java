package com.tictactoe.strategy.winning;

import com.tictactoe.model.Board;
import com.tictactoe.model.Move;
import com.tictactoe.model.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RowWinningStrategy implements WinningStrategy {
    int boardSize;
    private List<Map<Player, Integer>> rowLookupTable;

    public RowWinningStrategy(int boardSize) {
        this.boardSize = boardSize;
        this.rowLookupTable = new ArrayList<>();

        for(int i = 0; i<boardSize; i++){
            rowLookupTable.add(new HashMap<>());
        }
    }

    @Override
    public boolean checkWinner(Board board, Move move) {
        Player currPlayer = move.getPlayer();
        int currRow = move.getCell().getRow();

        Map<Player, Integer> currRowMap = rowLookupTable.get(currRow);

        int cellsOccupied = currRowMap.getOrDefault(currPlayer, 0);
        currRowMap.put(currPlayer, cellsOccupied + 1);

        return currRowMap.get(currPlayer) == boardSize;
    }
}
