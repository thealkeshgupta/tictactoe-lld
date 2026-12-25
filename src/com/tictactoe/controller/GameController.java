package com.tictactoe.controller;

import com.tictactoe.model.Game;
import com.tictactoe.model.player.Player;
import com.tictactoe.strategy.WinningStrategy;

import java.util.List;

public class GameController {

    public Game startGame(int boardSize, List<Player> players, List<WinningStrategy> winningStrategies){
        return Game.getBuilder()
                .setBoardSize(boardSize)
                .setPlayers(players)
                .setWinningStrategies(winningStrategies)
                .build();
    }
}
