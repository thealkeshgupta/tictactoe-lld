package com.tictactoe.model.player;

import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;
import com.tictactoe.model.Symbol;
import com.tictactoe.model.UndoException;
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
        System.out.print("Enter row (or 'u' to undo): ");
        String rowInput = sc.next();
        if (isUndo(rowInput)) {
            throw new UndoException();
        }

        System.out.print("Enter column (or 'u' to undo): ");
        String colInput = sc.next();
        if (isUndo(colInput)) {
            throw new UndoException();
        }

        try {
            int row = Integer.parseInt(rowInput);
            int col = Integer.parseInt(colInput);
            return new Move(this, new Cell(row, col));
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("Row and column must be numbers");
        }
    }

    private boolean isUndo(String input) {
        return input != null && input.equalsIgnoreCase("u");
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
