
package com.abhishek.tictactoe.game;

public class ComputerPlayer {

    private final char HUMAN = 'X';
    private final char COMPUTER = 'O';

    public int getBestMove(char[] board) {
        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;

        for (int i = 0; i < board.length; i++) {
            if (board[i] == '\0') {
                board[i] = COMPUTER;

                int score = minimax(board, false);

                board[i] = '\0';

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = i;
                }
            }
        }

        return bestMove;
    }

    private int minimax(char[] board, boolean isMaximizing) {
        if (checkWinner(board, COMPUTER)) return 10;
        if (checkWinner(board, HUMAN)) return -10;
        if (isFull(board)) return 0;

        if (isMaximizing) {
            int bestScore = Integer.MIN_VALUE;

            for (int i = 0; i < board.length; i++) {
                if (board[i] == '\0') {
                    board[i] = COMPUTER;
                    int score = minimax(board, false);
                    board[i] = '\0';
                    bestScore = Math.max(score, bestScore);
                }
            }

            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;

            for (int i = 0; i < board.length; i++) {
                if (board[i] == '\0') {
                    board[i] = HUMAN;
                    int score = minimax(board, true);
                    board[i] = '\0';
                    bestScore = Math.min(score, bestScore);
                }
            }

            return bestScore;
        }
    }

    private boolean checkWinner(char[] board, char player) {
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

    private boolean isFull(char[] board) {
        for (char cell : board) {
            if (cell == '\0') {
                return false;
            }
        }

        return true;
    }
}
