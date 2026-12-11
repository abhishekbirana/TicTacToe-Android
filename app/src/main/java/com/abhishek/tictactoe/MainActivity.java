package com.abhishek.tictactoe;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.abhishek.tictactoe.activities.GameActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnSinglePlayer, btnTwoPlayer;
    private ImageButton btnSettings, btnCloseSettings;

    private FrameLayout settingsDrawer;
    private ScrollView drawerPanel;

    private View drawerOutside, drawerShade, homeContent;

    private EditText etSinglePlayer, etPlayer1, etPlayer2;
    private Switch switchMusic;

    private SharedPreferences preferences;

    private boolean drawerOpen = false;
    private boolean drawerAnimating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences("TicTacToeSettings", MODE_PRIVATE);

        homeContent = findViewById(R.id.homeContent);

        btnSinglePlayer = findViewById(R.id.btnSinglePlayer);
        btnTwoPlayer = findViewById(R.id.btnTwoPlayer);

        btnSettings = findViewById(R.id.btnSettings);

        settingsDrawer = findViewById(R.id.settingsDrawer);
        drawerPanel = findViewById(R.id.drawerPanel);
        drawerOutside = findViewById(R.id.drawerOutside);
        drawerShade = findViewById(R.id.drawerShade);

        btnCloseSettings = findViewById(R.id.btnCloseSettings);

        etSinglePlayer = findViewById(R.id.etSinglePlayer);
        etPlayer1 = findViewById(R.id.etPlayer1);
        etPlayer2 = findViewById(R.id.etPlayer2);

        switchMusic = findViewById(R.id.switchMusic);

        settingsDrawer.setVisibility(View.INVISIBLE);

        drawerPanel.setTranslationX(0f);
        drawerPanel.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        drawerShade.setAlpha(0f);

        btnCloseSettings.setAlpha(0f);
        btnCloseSettings.setVisibility(View.INVISIBLE);

        loadSettings();

        btnSinglePlayer.setOnClickListener(v -> startGame(true));

        btnTwoPlayer.setOnClickListener(v -> startGame(false));

        btnSettings.setOnClickListener(v -> openSettingsDrawer());

        btnCloseSettings.setOnClickListener(v -> closeSettingsDrawer());

        drawerOutside.setOnClickListener(v -> closeSettingsDrawer());

        switchMusic.setOnCheckedChangeListener((buttonView, isChecked) ->
                preferences.edit()
                        .putBoolean("musicEnabled", isChecked)
                        .apply()
        );

        findViewById(R.id.btnSaveSingle).setOnClickListener(v -> saveSinglePlayer());

        findViewById(R.id.btnSaveTwoPlayer).setOnClickListener(v -> saveTwoPlayers());
    }

    private void loadSettings() {
        etSinglePlayer.setText(
                preferences.getString("singlePlayerName", "Player")
        );

        etPlayer1.setText(
                preferences.getString("player1Name", "Player 1")
        );

        etPlayer2.setText(
                preferences.getString("player2Name", "Player 2")
        );

        switchMusic.setChecked(
                preferences.getBoolean("musicEnabled", true)
        );
    }

    private void saveSinglePlayer() {
        String name = etSinglePlayer.getText().toString().trim();

        if (name.isEmpty()) {
            etSinglePlayer.setError("Enter your name");
            return;
        }

        preferences.edit()
                .putString("singlePlayerName", name)
                .apply();

        Toast.makeText(this, "Player name saved", Toast.LENGTH_SHORT).show();
    }

    private void saveTwoPlayers() {
        String player1 = etPlayer1.getText().toString().trim();
        String player2 = etPlayer2.getText().toString().trim();

        if (player1.isEmpty()) {
            etPlayer1.setError("Enter Player 1 name");
            return;
        }

        if (player2.isEmpty()) {
            etPlayer2.setError("Enter Player 2 name");
            return;
        }

        preferences.edit()
                .putString("player1Name", player1)
                .putString("player2Name", player2)
                .apply();

        Toast.makeText(this, "Player names saved", Toast.LENGTH_SHORT).show();
    }

    private void openSettingsDrawer() {

        if (drawerOpen || drawerAnimating) {
            return;
        }

        drawerOpen = true;
        drawerAnimating = true;

        drawerPanel.post(() -> {

            float drawerWidth = drawerPanel.getWidth();

            if (drawerWidth <= 0) {
                drawerOpen = false;
                drawerAnimating = false;
                return;
            }

            drawerPanel.animate().cancel();
            drawerShade.animate().cancel();

            drawerPanel.setTranslationX(drawerWidth);
            drawerShade.setAlpha(0f);

            btnCloseSettings.setVisibility(View.VISIBLE);
            btnCloseSettings.setAlpha(0f);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                homeContent.setRenderEffect(
                        RenderEffect.createBlurEffect(
                                18f,
                                18f,
                                Shader.TileMode.CLAMP
                        )
                );

                homeContent.setLayerType(View.LAYER_TYPE_HARDWARE, null);
                homeContent.buildLayer();
            }

            drawerPanel.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            drawerPanel.buildLayer();

            settingsDrawer.setVisibility(View.VISIBLE);

            settingsDrawer.postOnAnimation(() -> {

                if (!drawerOpen) {
                    return;
                }

                drawerPanel.animate()
                        .translationX(0f)
                        .setDuration(400)
                        .setInterpolator(new DecelerateInterpolator())
                        .withEndAction(() -> drawerAnimating = false)
                        .start();

                drawerShade.animate()
                        .alpha(1f)
                        .setDuration(400)
                        .start();

                btnSettings.animate()
                        .alpha(0f)
                        .setDuration(200)
                        .start();

                btnCloseSettings.animate()
                        .alpha(1f)
                        .setStartDelay(180)
                        .setDuration(220)
                        .start();
            });
        });
    }

    private void closeSettingsDrawer() {

        if (!drawerOpen || drawerAnimating) {
            return;
        }

        drawerOpen = false;
        drawerAnimating = true;

        float width = drawerPanel.getWidth();

        drawerPanel.animate().cancel();
        drawerShade.animate().cancel();

        btnCloseSettings.animate()
                .alpha(0f)
                .setDuration(150)
                .start();

        btnSettings.setAlpha(0f);

        ValueAnimator panelAnimator = ValueAnimator.ofFloat(
                drawerPanel.getTranslationX(), width
        );

        panelAnimator.setDuration(350);
        panelAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        panelAnimator.addUpdateListener(animation ->
                drawerPanel.setTranslationX(
                        (float) animation.getAnimatedValue()
                )
        );

        ValueAnimator shadeAnimator = ValueAnimator.ofFloat(
                drawerShade.getAlpha(), 0f
        );

        shadeAnimator.setDuration(300);

        shadeAnimator.addUpdateListener(animation ->
                drawerShade.setAlpha(
                        (float) animation.getAnimatedValue()
                )
        );

        panelAnimator.addListener(new android.animation.AnimatorListenerAdapter() {

            @Override
            public void onAnimationEnd(android.animation.Animator animation) {

                settingsDrawer.setVisibility(View.INVISIBLE);

                drawerPanel.setTranslationX(0f);
                drawerShade.setAlpha(0f);

                btnCloseSettings.setAlpha(0f);
                btnCloseSettings.setVisibility(View.INVISIBLE);

                btnSettings.setAlpha(1f);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    homeContent.setRenderEffect(null);
                }

                drawerAnimating = false;
            }
        });

        panelAnimator.start();
        shadeAnimator.start();
    }

    @Override
    public void onBackPressed() {
        if (drawerOpen) {
            closeSettingsDrawer();
        } else {
            super.onBackPressed();
        }
    }

    private void startGame(boolean singlePlayer) {
        Intent intent = new Intent(MainActivity.this, GameActivity.class);
        intent.putExtra("singlePlayer", singlePlayer);
        startActivity(intent);
    }
}
