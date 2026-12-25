package com.tictactoe.model;

import com.tictactoe.model.enums.GameStatus;
import com.tictactoe.model.player.Player;
import com.tictactoe.strategy.winning.WinningStrategy;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private Board board;
    private List<Player> players;
    private List<Move> moves;
    private Player winner;
    private int currentPlayer;
    private GameStatus gameStatus;
    private List<WinningStrategy> winningStrategies;

    private Game(int boardSize, List<Player> players, List<WinningStrategy> winningStrategies) {
        this.board = new Board(boardSize);
        this.players = players;
        this.moves = new ArrayList<Move>();
        this.currentPlayer = 0;
        this.gameStatus = GameStatus.IN_PROGRESS;
        this.winningStrategies = winningStrategies;
    }

    private Game(Builder builder){
        this(builder.boardSize, builder.players, builder.winningStrategies);
    }

    public void makeMove() {
        Player player = players.get(currentPlayer);

        System.out.println("It's " + player.getName() + "'s turn");
        Move move = player.makeMove(board);

        try {
            board.updateBoard(move);
            moves.add(move);

            if(checkMove(move)){
                gameStatus = GameStatus.WON;
                winner = player;
                return;
            }

            if(gameDrawn()){
                gameStatus = GameStatus.DRAW;
                return;
            }

            currentPlayer = (currentPlayer + 1) % players.size();
        } catch(IllegalStateException ex){
            System.out.println("Wrong Move : " + ex.getMessage());
            System.out.println("Try again!");
            this.makeMove();
        }
    }

    public boolean checkMove(Move move){
        boolean hasWon = false;

        for(WinningStrategy winningStrategy : winningStrategies){
            hasWon = hasWon || winningStrategy.checkWinner(board, move);
        }

        return hasWon;
    }

    public boolean gameDrawn(){
        int size = board.getSize();
        return moves.size() == size * size;
    }

    public static Builder getBuilder(){
        return new Builder();
    }

    public static class Builder {
        private int boardSize;
        private List<Player> players;
        private List<WinningStrategy> winningStrategies;

        public Builder setWinningStrategies(List<WinningStrategy> winningStrategies) {
            this.winningStrategies = winningStrategies;
            return this;
        }

        public Builder setPlayers(List<Player> players) {
            this.players = players;
            return this;
        }

        public Builder setBoardSize(int boardSize) {
            this.boardSize = boardSize;
            return this;
        }

        public Game build(){
            validate();
            return new Game(this);
        }

        public void validate(){
            if(this.boardSize < 3 || this.boardSize > 15){
                throw new IllegalArgumentException("Board size should be in range of 3 to 15");
            }

            if(this.players.size() < 2 || this.players.size() >= this.boardSize){
                throw new IllegalArgumentException("Number of Players cannot exceed or equal board size or be less than 3");
            }

            if(this.winningStrategies.isEmpty()){
                throw new IllegalArgumentException("Winning Strategy cannot be empty");
            }
        }
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public void setMoves(List<Move> moves) {
        this.moves = moves;
    }

    public Player getWinner() {
        return winner;
    }

    public void setWinner(Player winner) {
        this.winner = winner;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(int currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }

    public List<WinningStrategy> getWinningStrategies() {
        return winningStrategies;
    }

    public void setWinningStrategies(List<WinningStrategy> winningStrategies) {
        this.winningStrategies = winningStrategies;
    }
}
