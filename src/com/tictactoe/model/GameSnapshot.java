package com.tictactoe.model;

import com.tictactoe.model.enums.GameStatus;
import com.tictactoe.model.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot of the game state before a move is applied.
 * Used to support O(1) undo by restoring the previous state.
 */
public class GameSnapshot {
    private final Board board;
    private final int currentPlayer;
    private final GameStatus gameStatus;
    private final Player winner;
    private final List<Move> moves;

    public GameSnapshot(Board board, int currentPlayer, GameStatus gameStatus, Player winner, List<Move> moves) {
        this.board = board;
        this.currentPlayer = currentPlayer;
        this.gameStatus = gameStatus;
        this.winner = winner;
        this.moves = new ArrayList<>(moves);
    }

    public Board getBoard() {
        return board;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public Player getWinner() {
        return winner;
    }

    public List<Move> getMoves() {
        return moves;
    }
}
