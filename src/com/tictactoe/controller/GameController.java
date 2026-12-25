package com.tictactoe.controller;

import com.tictactoe.model.Board;
import com.tictactoe.model.Game;
import com.tictactoe.model.enums.GameStatus;
import com.tictactoe.model.player.Player;
import com.tictactoe.strategy.winning.WinningStrategy;

import java.util.List;

public class GameController {

    public Game startGame(int boardSize, List<Player> players, List<WinningStrategy> winningStrategies){
        return Game.getBuilder()
                .setBoardSize(boardSize)
                .setPlayers(players)
                .setWinningStrategies(winningStrategies)
                .build();
    }

    public GameStatus getGameStatus(Game game){
        return game.getGameStatus();
    }

    public void printBoard(Game game){
        Board board = game.getBoard();
        board.printBoard();
    }

    public void makeMove(Game game){
        game.makeMove();
    }

    public String getWinner(Game game){
        return game.getWinner().getName();
    }
}
