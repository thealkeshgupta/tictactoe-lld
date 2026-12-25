package com.tictactoe.model;

/**
 * Signal exception used when a human player requests undo from the input prompt.
 * Kept as a runtime exception to avoid changing the Player.makeMove() signature.
 */
public class UndoException extends RuntimeException {
    public UndoException() {
        super("Undo requested");
    }
}
