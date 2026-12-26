package com.tictactoe.strategy.winning;

import com.tictactoe.model.Board;
import com.tictactoe.model.Move;
import com.tictactoe.model.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BlockWinningStrategy implements WinningStrategy {
    private final int boardSize;
    private final List<List<Map<Player, Integer>>> blockLookupTable;

    public BlockWinningStrategy(int boardSize) {
        this.boardSize = boardSize;
        this.blockLookupTable = new ArrayList<>();

        int blocks = Math.max(0, boardSize - 1);
        for (int i = 0; i < blocks; i++) {
            blockLookupTable.add(new ArrayList<>());
            for (int j = 0; j < blocks; j++) {
                blockLookupTable.get(i).add(new HashMap<>());
            }
        }
    }

    @Override
    public boolean checkWinner(Board board, Move move) {
        Player currPlayer = move.getPlayer();
        int row = move.getCell().getRow();
        int col = move.getCell().getCol();

        boolean hasWon = false;

        for (int anchorRow = row - 1; anchorRow <= row; anchorRow++) {
            for (int anchorCol = col - 1; anchorCol <= col; anchorCol++) {
                if (isValidAnchor(anchorRow, anchorCol)) {
                    boolean blockWon = updateCount(anchorRow, anchorCol, currPlayer, 1) == 4;
                    hasWon = hasWon || blockWon;
                }
            }
        }

        return hasWon;
    }

    @Override
    public void onMoveUndone(Board board, Move move) {
        Player currPlayer = move.getPlayer();
        int row = move.getCell().getRow();
        int col = move.getCell().getCol();

        for (int anchorRow = row - 1; anchorRow <= row; anchorRow++) {
            for (int anchorCol = col - 1; anchorCol <= col; anchorCol++) {
                if (isValidAnchor(anchorRow, anchorCol)) {
                    updateCount(anchorRow, anchorCol, currPlayer, -1);
                }
            }
        }
    }

    private boolean isValidAnchor(int row, int col) {
        return row >= 0 && col >= 0 && row < boardSize - 1 && col < boardSize - 1;
    }

    private int updateCount(int anchorRow, int anchorCol, Player player, int delta) {
        Map<Player, Integer> blockMap = blockLookupTable.get(anchorRow).get(anchorCol);
        int newCount = blockMap.getOrDefault(player, 0) + delta;
        if (newCount <= 0) {
            blockMap.remove(player);
        } else {
            blockMap.put(player, newCount);
        }
        return newCount;
    }
}
