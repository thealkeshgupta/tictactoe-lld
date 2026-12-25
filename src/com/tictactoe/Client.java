package com.tictactoe;


import com.tictactoe.controller.GameController;
import com.tictactoe.model.Game;
import com.tictactoe.model.Symbol;
import com.tictactoe.model.enums.GameStatus;
import com.tictactoe.model.player.HumanPlayer;
import com.tictactoe.model.player.Player;
import com.tictactoe.strategy.ColumnWinningStrategy;
import com.tictactoe.strategy.DiagonalWinningStrategy;
import com.tictactoe.strategy.RowWinningStrategy;
import com.tictactoe.strategy.WinningStrategy;

import java.util.ArrayList;
import java.util.List;

public class Client {
    public static void main(String[] args) {
        int boardSize = 3;

        List<Player> players = List.of(
                new HumanPlayer("Alex", 123,
                        new Symbol('X', "Cross")),
                new HumanPlayer("Bob", 456,
                        new Symbol('O', "Naught"))
        );

        List<WinningStrategy> winningStrategies = List.of(new RowWinningStrategy(boardSize), new ColumnWinningStrategy(boardSize), new DiagonalWinningStrategy(boardSize));

        GameController gameController = new GameController();

        Game game = gameController.startGame(boardSize, players, winningStrategies);

        while(gameController.getGameStatus(game).equals(GameStatus.IN_PROGRESS)){
            gameController.printBoard(game);
            gameController.makeMove(game);
        }

        if(gameController.getGameStatus(game).equals(GameStatus.DRAW)){
            System.out.println("The Game is a DRAW!");
        }

        if(gameController.getGameStatus(game).equals(GameStatus.WON)){
            System.out.println(gameController.getWinner(game) + " has WON!!");
        }
    }
}