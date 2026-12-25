package com.tictactoe.model.player;

import com.tictactoe.model.Board;
import com.tictactoe.model.Move;
import com.tictactoe.model.Symbol;
import com.tictactoe.model.enums.PlayerType;

public abstract class Player {
    private String name;
    private int playerId;
    private Symbol symbol;
    private PlayerType playerType;

    public abstract Move makeMove(Board board);

    public Player(String name, int playerId, Symbol symbol, PlayerType playerType) {
        this.name = name;
        this.playerId = playerId;
        this.symbol = symbol;
        this.playerType = playerType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public void setSymbol(Symbol symbol) {
        this.symbol = symbol;
    }

    public PlayerType getPlayerType() {
        return playerType;
    }

    public void setPlayerType(PlayerType playerType) {
        this.playerType = playerType;
    }
}
