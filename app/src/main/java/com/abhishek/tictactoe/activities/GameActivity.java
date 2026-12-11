
package com.abhishek.tictactoe.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.abhishek.tictactoe.R;
import com.abhishek.tictactoe.game.GameManager;

public class GameActivity extends AppCompatActivity {

    private Button[] buttons;
    private TextView tvTurn;
    private TextView tvScoreX;
    private TextView tvScoreO;
    private TextView tvDrawCount;

    private WinningLineView winningLineView;
    private ConfettiView confettiView;
    private DrawCountdownView drawCountdownView;

    private View victoryOverlay;
    private View drawOverlay;

    private final GameManager gameManager = new GameManager();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private int scoreX = 0;
    private int scoreO = 0;
    private int drawCount = 0;

    private boolean singlePlayer;

    private String playerXName;
    private String playerOName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        victoryOverlay = findViewById(R.id.victoryOverlay);
        drawOverlay = findViewById(R.id.drawOverlay);

        drawCountdownView = findViewById(R.id.drawCountdownView);

        singlePlayer = getIntent().getBooleanExtra("singlePlayer", false);

        loadPlayerNames();

        tvTurn = findViewById(R.id.tvTurn);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvDrawCount = findViewById(R.id.tvDrawCount);

        winningLineView = findViewById(R.id.winningLineView);
        confettiView = findViewById(R.id.confettiView);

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

    private void loadPlayerNames() {

        SharedPreferences preferences = getSharedPreferences(
                "TicTacToeSettings",
                MODE_PRIVATE
        );

        if (singlePlayer) {

            playerXName = preferences.getString(
                    "singlePlayerName",
                    "Player"
            );

            playerOName = "Computer";

        } else {

            playerXName = preferences.getString(
                    "player1Name",
                    "Player 1"
            );

            playerOName = preferences.getString(
                    "player2Name",
                    "Player 2"
            );
        }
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
            tvTurn.setText(playerOName + "'s Turn (O)");
            tvTurn.setTextColor(0xFFFFB547);
            computerMove();
        } else {
            updateTurn();
        }
    }

    private void computerMove() {

        if (gameManager.isGameOver()) {
            return;
        }

        tvTurn.setText(playerOName + " is thinking...");
        tvTurn.setTextColor(0xFFFFB547);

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

            String winnerMessage;

            if (player == 'X') {

                scoreX++;

                winnerMessage = playerXName + " Wins!";

                tvTurn.setTextColor(0xFF42D9FF);

            } else {

                scoreO++;

                winnerMessage = playerOName + " Wins!";

                tvTurn.setTextColor(0xFFFFB547);
            }

            tvTurn.setText(winnerMessage);

            updateScore();

            showWinnerCelebration(player, winnerMessage);

            return true;
        }

        if (gameManager.isDraw()) {

            showDrawPopup();

            return true;
        }

        return false;
    }

    private void showDrawPopup() {

        drawCount++;

        tvTurn.setText("Match Draw!");
        tvTurn.setTextColor(0xFFFFFFFF);

        updateScore();

        drawOverlay.setAlpha(0f);
        drawOverlay.setVisibility(View.VISIBLE);

        drawOverlay.animate()
                .alpha(1f)
                .setDuration(250)
                .start();

        drawCountdownView.startCountdown();

        handler.postDelayed(this::restartGame, 3000);
    }

    private int[] getWinningCombination(char player) {

        char[] board = gameManager.getBoard();

        int[][] combinations = {
                {0, 1, 2},
                {3, 4, 5},
                {6, 7, 8},
                {0, 3, 6},
                {1, 4, 7},
                {2, 5, 8},
                {0, 4, 8},
                {2, 4, 6}
        };

        for (int[] combination : combinations) {

            if (board[combination[0]] == player
                    && board[combination[1]] == player
                    && board[combination[2]] == player) {

                return combination;
            }
        }

        return null;
    }

    private void showWinnerCelebration(char player, String winnerMessage) {

        int lineColor = player == 'X'
                ? 0xFF42D9FF
                : 0xFFFFB547;

        winningLineView.post(() -> {

            int[] combination = getWinningCombination(player);

            if (combination != null) {
                winningLineView.setVisibility(View.VISIBLE);
                winningLineView.showWinningLine(combination, lineColor);
            }

            confettiView.startConfetti();

            handler.postDelayed(
                    () -> showWinnerDialog(winnerMessage),
                    650
            );
        });
    }

    private void showWinnerDialog(String winnerMessage) {

        TextView tvWinnerMessage = findViewById(R.id.tvWinnerMessage);
        TextView starLeft = findViewById(R.id.starLeft);
        TextView starCenter = findViewById(R.id.starCenter);
        TextView starRight = findViewById(R.id.starRight);

        Button btnPlayAgain = findViewById(R.id.btnPlayAgain);
        Button btnVictoryHome = findViewById(R.id.btnVictoryHome);

        tvWinnerMessage.setText(winnerMessage.toUpperCase());

        animateStar(starCenter, 0);
        animateStar(starLeft, 250);
        animateStar(starRight, 500);

        victoryOverlay.setVisibility(View.VISIBLE);

        btnPlayAgain.setOnClickListener(v -> restartGame());

        btnVictoryHome.setOnClickListener(v -> finish());
    }

    private void animateStar(TextView star, long delay) {

        star.setScaleX(0.2f);
        star.setScaleY(0.2f);
        star.setAlpha(0f);

        star.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(delay)
                .setDuration(400)
                .start();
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
                        this,
                        R.anim.symbol_appear
                );

                buttons[i].startAnimation(animation);
            }
        }
    }

    private void updateTurn() {

        char currentPlayer = gameManager.getCurrentPlayer();

        if (currentPlayer == 'X') {

            tvTurn.setText(playerXName + "'s Turn (X)");
            tvTurn.setTextColor(0xFF42D9FF);

        } else {

            tvTurn.setText(playerOName + "'s Turn (O)");
            tvTurn.setTextColor(0xFFFFB547);
        }
    }

    private void updateScore() {

        tvScoreX.setText(playerXName + ": " + scoreX);
        tvScoreO.setText(playerOName + ": " + scoreO);
        tvDrawCount.setText("Draws: " + drawCount);
    }

    private void restartGame() {

        handler.removeCallbacksAndMessages(null);

        drawCountdownView.stopCountdown();

        drawOverlay.animate().cancel();
        drawOverlay.setAlpha(1f);
        drawOverlay.setVisibility(View.GONE);

        victoryOverlay.setVisibility(View.GONE);

        confettiView.stopConfetti();

        winningLineView.clearLine();
        winningLineView.setVisibility(View.INVISIBLE);

        gameManager.resetGame();

        for (Button button : buttons) {

            button.clearAnimation();
            button.setText("");
            button.setEnabled(true);
            button.setShadowLayer(0, 0, 0, 0);
        }

        updateTurn();
        updateScore();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        if (drawCountdownView != null) {
            drawCountdownView.stopCountdown();
        }

        if (confettiView != null) {
            confettiView.stopConfetti();
        }

        if (winningLineView != null) {
            winningLineView.clearLine();
        }

        super.onDestroy();
    }
}
