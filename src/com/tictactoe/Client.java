package com.tictactoe;


import com.tictactoe.controller.GameController;
import com.tictactoe.model.Game;
import com.tictactoe.model.Symbol;
import com.tictactoe.model.enums.BotStrategyLevel;
import com.tictactoe.model.enums.GameStatus;
import com.tictactoe.model.player.BotPlayer;
import com.tictactoe.model.player.HumanPlayer;
import com.tictactoe.model.player.Player;
import com.tictactoe.strategy.winning.*;

import java.util.List;

public class Client {
    public static void main(String[] args) {
        int boardSize = 5;

        HumanPlayer player1 = HumanPlayer.getBuilder()
                                .setPlayerId(123)
                                .setName("Alex")
                                .setSymbol(new Symbol('X', "Cross"))
                                .build();

        HumanPlayer player2 = HumanPlayer.getBuilder()
                .setPlayerId(123)
                .setName("Bob")
                .setSymbol(new Symbol('O', "Naught"))
                .build();

        BotPlayer hardBot = BotPlayer.getBuilder()
                .setPlayerId(456)
                .setName("Mark")
                .setSymbol(new Symbol('O', "Naught"))
                .setLevel(BotStrategyLevel.HARD)
                .build();

        List<Player> players = List.of(
                player1,
                hardBot
        );

        List<WinningStrategy> winningStrategies = List.of(
                                                    new RowWinningStrategy(boardSize),
                                                    new ColumnWinningStrategy(boardSize),
                                                    new DiagonalWinningStrategy(boardSize),
                                                    new BlockWinningStrategy(boardSize)
                                                );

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