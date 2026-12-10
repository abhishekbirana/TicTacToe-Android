
package com.abhishek.tictactoe.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.abhishek.tictactoe.R;
import com.abhishek.tictactoe.game.GameManager;

public class GameActivity extends AppCompatActivity {

    private Button[] buttons;
    private TextView tvTurn;
    private TextView tvScoreX;
    private TextView tvScoreO;

    private final GameManager gameManager = new GameManager();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private int scoreX = 0;
    private int scoreO = 0;

    private boolean singlePlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        singlePlayer = getIntent().getBooleanExtra("singlePlayer", false);

        tvTurn = findViewById(R.id.tvTurn);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);

        buttons = new Button[]{
                findViewById(R.id.btn0),
                findViewById(R.id.btn1),
                findViewById(R.id.btn2),
                findViewById(R.id.btn3),
                findViewById(R.id.btn4),
                findViewById(R.id.btn5),
                findViewById(R.id.btn6),
                findViewById(R.id.btn7),
                findViewById(R.id.btn8)
        };

        for (int i = 0; i < buttons.length; i++) {
            final int position = i;
            buttons[i].setOnClickListener(v -> makeMove(position));
        }

        findViewById(R.id.btnRestart).setOnClickListener(v -> restartGame());

        findViewById(R.id.btnHome).setOnClickListener(v -> finish());

        updateScore();
        updateTurn();
    }

    private void makeMove(int position) {

        if (gameManager.isGameOver()) {
            return;
        }

        char player = gameManager.getCurrentPlayer();

        if (singlePlayer && player == 'O') {
            return;
        }

        if (!gameManager.makeMove(position)) {
            return;
        }

        updateBoard();

        if (checkGameResult(player)) {
            return;
        }

        if (singlePlayer) {
            tvTurn.setText("Computer's Turn");
            computerMove();
        } else {
            updateTurn();
        }
    }

    private void computerMove() {

        if (gameManager.isGameOver()) {
            return;
        }

        tvTurn.setText("Computer is thinking...");

        handler.postDelayed(() -> {

            if (gameManager.isGameOver()) {
                return;
            }

            int position = gameManager.getBestComputerMove();

            if (position == -1) {
                return;
            }

            gameManager.makeMove(position);

            updateBoard();

            if (checkGameResult('O')) {
                return;
            }

            updateTurn();

        }, 700);
    }

    private boolean checkGameResult(char player) {

        if (gameManager.checkWinner(player)) {

            if (player == 'X') {
                scoreX++;

                if (singlePlayer) {
                    tvTurn.setText("You Win!");
                } else {
                    tvTurn.setText("Player X Wins!");
                }

            } else {
                scoreO++;

                if (singlePlayer) {
                    tvTurn.setText("Computer Wins!");
                } else {
                    tvTurn.setText("Player O Wins!");
                }
            }

            updateScore();
            return true;
        }

        if (gameManager.isDraw()) {
            tvTurn.setText("Match Draw!");
            return true;
        }

        return false;
    }


    private void updateBoard() {

        char[] board = gameManager.getBoard();

        for (int i = 0; i < buttons.length; i++) {

            if (board[i] == '\0') {
                buttons[i].setText("");
                buttons[i].setEnabled(true);
                buttons[i].setShadowLayer(0, 0, 0, 0);
            } else {
                buttons[i].setText(String.valueOf(board[i]));
                buttons[i].setEnabled(false);

                if (board[i] == 'X') {
                    buttons[i].setTextColor(0xFF42D9FF);
                    buttons[i].setShadowLayer(
                            18f, 0, 0, 0xFF00BFFF
                    );
                } else {
                    buttons[i].setTextColor(0xFFFFB547);
                    buttons[i].setShadowLayer(
                            18f, 0, 0, 0xFFFF8C00
                    );
                }

                Animation animation = AnimationUtils.loadAnimation(
                        this, R.anim.symbol_appear
                );

                buttons[i].startAnimation(animation);
            }
        }
    }


    private void updateTurn() {

        if (singlePlayer) {
            tvTurn.setText("Your Turn (X)");
        } else {
            tvTurn.setText(
                    "Player " + gameManager.getCurrentPlayer() + "'s Turn"
            );
        }
    }

    private void updateScore() {

        if (singlePlayer) {
            tvScoreX.setText("You: " + scoreX);
            tvScoreO.setText("Computer: " + scoreO);
        } else {
            tvScoreX.setText("Player X: " + scoreX);
            tvScoreO.setText("Player O: " + scoreO);
        }
    }

    private void restartGame() {

        handler.removeCallbacksAndMessages(null);

        gameManager.resetGame();

        for (Button button : buttons) {
            button.setText("");
            button.setEnabled(true);
        }

        updateTurn();
    }
}
