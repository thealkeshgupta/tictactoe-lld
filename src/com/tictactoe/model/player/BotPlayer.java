package com.tictactoe.model.player;

import com.tictactoe.factory.BotStrategyFactory;
import com.tictactoe.model.Board;
import com.tictactoe.model.Cell;
import com.tictactoe.model.Move;
import com.tictactoe.model.Symbol;
import com.tictactoe.model.enums.BotStrategyLevel;
import com.tictactoe.model.enums.CellState;
import com.tictactoe.model.enums.PlayerType;
import com.tictactoe.strategy.bot.BotStrategy;

public class BotPlayer extends Player {
    private final BotStrategyLevel level;
    private final BotStrategy botStrategy;

    public BotPlayer(String name, int playerId, Symbol symbol, BotStrategyLevel level) {
        super(name, playerId, symbol, PlayerType.BOT);
        this.level = level;
        this.botStrategy = BotStrategyFactory.getBotStrategy(level);
    }

    public BotPlayer(Builder builder){
        this(builder.name, builder.playerId, builder.symbol, builder.level);
    }

    @Override
    public Move makeMove(Board board) {
        Move move = botStrategy.makeMove(board);
        move.setPlayer(this);
        return move;
    }

    public static Builder getBuilder(){
        return new Builder();
    }

    public static class Builder {
        private String name;
        private int playerId;
        private Symbol symbol;
        private BotStrategyLevel level;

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

        public Builder setLevel(BotStrategyLevel level) {
            this.level = level;
            return this;
        }

        public BotPlayer build(){
            validate();
            return new BotPlayer(this);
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

            if(this.level == null){
                throw new IllegalArgumentException("Bot Level cannot be null");
            }
        }
    }
}
