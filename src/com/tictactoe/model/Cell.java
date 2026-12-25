package com.tictactoe.model;

import com.tictactoe.model.enums.CellState;
import com.tictactoe.model.player.Player;

public class Cell {
    private int row;
    private int col;
    private CellState cellState;
    private Player player;

    public Cell(int row, int col) {
        this.col = col;
        this.row = row;
        this.cellState = CellState.EMPTY;
    }

    // Copy constructor used for deep-copying board snapshots during undo.
    public Cell(Cell other) {
        this.row = other.row;
        this.col = other.col;
        this.cellState = other.cellState;
        this.player = other.player; // Safe to share player reference (players are not mutated per move)
    }

    public void printCell(){
        if(this.cellState.equals(CellState.EMPTY)){
            System.out.print("|     |");
        } else {
            System.out.print("|  " + player.getSymbol().getX() + "  |");
        }
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public CellState getCellState() {
        return cellState;
    }

    public void setCellState(CellState cellState) {
        this.cellState = cellState;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
}
