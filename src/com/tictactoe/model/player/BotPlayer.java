package com.tictactoe.model.player;

import com.tictactoe.model.Move;
import com.tictactoe.model.Symbol;
import com.tictactoe.model.enums.PlayerType;

public class BotPlayer extends Player {
    public BotPlayer(String name, int playerId, Symbol symbol) {
        super(name, playerId, symbol, PlayerType.BOT);
    }

    @Override
    public Move makeMove() {
        return null;
    }
}
