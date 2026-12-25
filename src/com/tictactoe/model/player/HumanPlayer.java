package com.tictactoe.model.player;

import com.tictactoe.model.Symbol;
import com.tictactoe.model.enums.PlayerType;

public class HumanPlayer extends Player {
    public HumanPlayer(String name, int playerId, Symbol symbol) {
        super(name, playerId, symbol, PlayerType.HUMAN);
    }
}
