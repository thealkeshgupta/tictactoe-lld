package com.tictactoe.strategy.winning;

import com.tictactoe.model.Board;
import com.tictactoe.model.Move;
import com.tictactoe.model.player.Player;

import java.util.HashMap;
import java.util.Map;

public class DiagonalWinningStrategy implements WinningStrategy {
    private final int boardSize;
    private final Map<Player, Integer> onDiagonalMap;
    private final Map<Player, Integer> offDiagonalMap;

    public DiagonalWinningStrategy(int boardSize) {
        this.boardSize = boardSize;
        this.onDiagonalMap = new HashMap<>();
        this.offDiagonalMap = new HashMap<>();
    }

    @Override
    public boolean checkWinner(Board board, Move move) {
        boolean hasWon = false;
        Player currPlayer = move.getPlayer();
        int currRow = move.getCell().getRow();
        int currCol = move.getCell().getCol();

        if(currRow == currCol){
            hasWon = hasWon || updateCount(this.onDiagonalMap, currPlayer);
        }

        if(currRow + currCol == boardSize - 1){
            hasWon = hasWon || updateCount(this.offDiagonalMap, currPlayer);
        }

        return hasWon;
    }

    public boolean updateCount(Map<Player, Integer> diagonalMap, Player currPlayer){
        int currCount = diagonalMap.getOrDefault(currPlayer, 0);
        diagonalMap.put(currPlayer, currCount + 1);

        return diagonalMap.get(currPlayer) == boardSize;
    }

    @Override
    public void onMoveUndone(Board board, Move move) {
        Player currPlayer = move.getPlayer();
        int currRow = move.getCell().getRow();
        int currCol = move.getCell().getCol();

        if (currRow == currCol) {
            decrementCount(this.onDiagonalMap, currPlayer);
        }

        if (currRow + currCol == boardSize - 1) {
            decrementCount(this.offDiagonalMap, currPlayer);
        }
    }

    private void decrementCount(Map<Player, Integer> diagonalMap, Player currPlayer) {
        int currCount = diagonalMap.getOrDefault(currPlayer, 0);
        if (currCount <= 1) {
            diagonalMap.remove(currPlayer);
        } else {
            diagonalMap.put(currPlayer, currCount - 1);
        }
    }
}
