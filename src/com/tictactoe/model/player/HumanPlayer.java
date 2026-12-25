package com.tictactoe.model.player;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;
import com.tictactoe.model.Symbol;
import com.tictactoe.model.enums.PlayerType;

import java.util.Scanner;

public class HumanPlayer extends Player {

    private static final Scanner sc = new Scanner(System.in);

    private HumanPlayer(String name, int playerId, Symbol symbol) {
        super(name, playerId, symbol, PlayerType.HUMAN);
    }

    private HumanPlayer(Builder builder){
        this(builder.name, builder.playerId, builder.symbol);
    }

    @Override
    public Move makeMove(Board board) {
        System.out.print("Enter a row: ");
        int row = sc.nextInt();
        System.out.print("Enter a column: ");
        int col = sc.nextInt();

        return new Move(this, new Cell(row, col));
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
