
package com.abhishek.tictactoe.game;

public class GameManager {

    private final char[] board = new char[9];
    private char currentPlayer = 'X';
    private boolean gameOver = false;

    public boolean makeMove(int position) {
        if (gameOver || position < 0 || position >= 9 || board[position] != '\0') {
            return false;
        }

        board[position] = currentPlayer;

        if (checkWinner(currentPlayer) || isDraw()) {
            gameOver = true;
        } else {
            currentPlayer = currentPlayer == 'X' ? 'O' : 'X';
        }

        return true;
    }

    public int getBestComputerMove() {
        ComputerPlayer computerPlayer = new ComputerPlayer();
        return computerPlayer.getBestMove(board);
    }

    public char[] getBoard() {
        return board.clone();
    }

    public char getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean checkWinner(char player) {
        int[][] combinations = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
        };

        for (int[] combination : combinations) {
            if (board[combination[0]] == player &&
                    board[combination[1]] == player &&
                    board[combination[2]] == player) {
                return true;
            }
        }

        return false;
    }

    public boolean isDraw() {
        for (char cell : board) {
            if (cell == '\0') {
                return false;
            }
        }

        return !checkWinner('X') && !checkWinner('O');
    }

    public void resetGame() {
        for (int i = 0; i < board.length; i++) {
            board[i] = '\0';
        }

        currentPlayer = 'X';
        gameOver = false;
    }
}
