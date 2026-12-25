package com.tictactoe.model.player;

import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;
import com.tictactoe.model.Symbol;
import com.tictactoe.model.enums.CellState;
import com.tictactoe.model.enums.PlayerType;

import java.util.Scanner;

public class HumanPlayer extends Player {

    private static final Scanner sc = new Scanner(System.in);

    public HumanPlayer(String name, int playerId, Symbol symbol) {
        super(name, playerId, symbol, PlayerType.HUMAN);
    }

    public HumanPlayer(Builder builder){
        this(builder.name, builder.playerId, builder.symbol);
    }

    @Override
    public Move makeMove() {
        System.out.print("Enter a row: ");
        int row = sc.nextInt();
        System.out.print("Enter a column: ");
        int col = sc.nextInt();

        Cell cell = new Cell(row, col);
        cell.setCellState(CellState.FILLED);
        cell.setPlayer(this);

        return new Move(this, cell);
    }

    public static Builder getBuilder(){
        return new Builder();
    }

    public static class Builder {
        private String name;
        private int playerId;
        private Symbol symbol;

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setPlayerId(int playerId) {
            this.playerId = playerId;
            return this;
        }

        public Builder setSymbol(Symbol symbol) {
            this.symbol = symbol;
            return this;
        }

        public HumanPlayer build(){
            validate();
            return new HumanPlayer(this);
        }

        private void validate(){
            if(this.name.equals("")){
                throw new IllegalArgumentException("Player name cannot be empty");
            }

            if(this.playerId <= 0){
                throw new IllegalArgumentException("Player Id must be a positive number");
            }

            if(this.symbol == null){
                throw new IllegalArgumentException("Symbol cannot be null");
            }
        }
    }
}
