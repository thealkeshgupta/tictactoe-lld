package com.tictactoe.model;

import com.tictactoe.model.enums.CellState;
import com.tictactoe.model.player.Player;

public class Cell {
    private int row;
    private int col;
    private CellState cellState;
    private Player player;

    public Cell(int col, int row) {
        this.col = col;
        this.row = row;
        this.cellState = CellState.EMPTY;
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
