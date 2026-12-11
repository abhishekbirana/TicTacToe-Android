
package com.abhishek.tictactoe;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.abhishek.tictactoe.activities.GameActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnSinglePlayer, btnTwoPlayer;
    private Button btnSaveSingle, btnSaveTwoPlayer;

    private ImageButton btnSettings, btnCloseSettings;

    private FrameLayout settingsDrawer;
    private ScrollView drawerPanel;

    private View drawerOutside, drawerShade, homeContent;

    private EditText etSinglePlayer, etPlayer1, etPlayer2;

    private View musicToggle, soundToggle;
    private View musicThumb, soundThumb;

    private TextView tvMusicStatus, tvSoundStatus;

    private TextView tvDefaultTap, tvPiano, tvFlute;
    private TextView tvGuitar, tvMarimba, tvBell;

    private View layoutInstrumentSelection;

    private SharedPreferences preferences;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private Runnable singleSaveReset;
    private Runnable twoPlayerSaveReset;

    private boolean musicEnabled;
    private boolean soundEffectsEnabled;

    private String selectedInstrument = "default_tap";

    private boolean drawerOpen = false;
    private boolean drawerAnimating = false;

    private static final int COLOR_CYAN = 0xFF42D9FF;
    private static final int COLOR_ORANGE = 0xFFFFB547;
    private static final int COLOR_SAVED = 0xFF238B57;
    private static final int COLOR_DARK = 0xFF101827;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_MUTED = 0xFF718096;
    private static final int COLOR_GREEN = 0xFF176B4A;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(
                "TicTacToeSettings",
                MODE_PRIVATE
        );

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

        btnSaveSingle = findViewById(R.id.btnSaveSingle);
        btnSaveTwoPlayer = findViewById(R.id.btnSaveTwoPlayer);

        musicToggle = findViewById(R.id.musicToggle);
        soundToggle = findViewById(R.id.soundToggle);

        musicThumb = findViewById(R.id.musicThumb);
        soundThumb = findViewById(R.id.soundThumb);

        tvMusicStatus = findViewById(R.id.tvMusicStatus);
        tvSoundStatus = findViewById(R.id.tvSoundStatus);

        layoutInstrumentSelection = findViewById(R.id.layoutInstrumentSelection);

        tvDefaultTap = findViewById(R.id.tvDefaultTap);
        tvPiano = findViewById(R.id.tvPiano);
        tvFlute = findViewById(R.id.tvFlute);
        tvGuitar = findViewById(R.id.tvGuitar);
        tvMarimba = findViewById(R.id.tvMarimba);
        tvBell = findViewById(R.id.tvBell);

        settingsDrawer.setVisibility(View.INVISIBLE);

        drawerPanel.setTranslationX(0f);
        drawerPanel.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        drawerShade.setAlpha(0f);

        btnCloseSettings.setAlpha(0f);
        btnCloseSettings.setVisibility(View.INVISIBLE);

        loadSettings();
        setupSoundSettings();

        btnSinglePlayer.setOnClickListener(v -> startGame(true));
        btnTwoPlayer.setOnClickListener(v -> startGame(false));

        btnSettings.setOnClickListener(v -> openSettingsDrawer());
        btnCloseSettings.setOnClickListener(v -> closeSettingsDrawer());
        drawerOutside.setOnClickListener(v -> closeSettingsDrawer());

        btnSaveSingle.setOnClickListener(v -> saveSinglePlayer());
        btnSaveTwoPlayer.setOnClickListener(v -> saveTwoPlayers());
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

        musicEnabled = preferences.getBoolean("musicEnabled", true);

        soundEffectsEnabled = preferences.getBoolean(
                "soundEffectsEnabled",
                true
        );

        selectedInstrument = preferences.getString(
                "selectedInstrument",
                "default_tap"
        );
    }

    private void setupSoundSettings() {

        updateToggleUI(
                musicToggle,
                musicThumb,
                tvMusicStatus,
                musicEnabled
        );

        updateToggleUI(
                soundToggle,
                soundThumb,
                tvSoundStatus,
                soundEffectsEnabled
        );

        musicToggle.setOnClickListener(v -> {

            musicEnabled = !musicEnabled;

            preferences.edit()
                    .putBoolean("musicEnabled", musicEnabled)
                    .apply();

            updateToggleUI(
                    musicToggle,
                    musicThumb,
                    tvMusicStatus,
                    musicEnabled
            );
        });

        soundToggle.setOnClickListener(v -> {

            soundEffectsEnabled = !soundEffectsEnabled;

            preferences.edit()
                    .putBoolean("soundEffectsEnabled", soundEffectsEnabled)
                    .apply();

            updateToggleUI(
                    soundToggle,
                    soundThumb,
                    tvSoundStatus,
                    soundEffectsEnabled
            );

            updateInstrumentVisibility(true);
        });

        tvDefaultTap.setOnClickListener(v ->
                selectInstrument("default_tap")
        );

        tvPiano.setOnClickListener(v ->
                selectInstrument("piano")
        );

        tvFlute.setOnClickListener(v ->
                selectInstrument("flute")
        );

        tvGuitar.setOnClickListener(v ->
                selectInstrument("guitar")
        );

        tvMarimba.setOnClickListener(v ->
                selectInstrument("marimba")
        );

        tvBell.setOnClickListener(v ->
                selectInstrument("bell")
        );

        updateInstrumentSelection();
        updateInstrumentVisibility(false);
    }



    private void updateInstrumentVisibility(boolean animate) {

        layoutInstrumentSelection.animate().cancel();

        if (soundEffectsEnabled) {

            if (layoutInstrumentSelection.getVisibility() != View.VISIBLE) {

                layoutInstrumentSelection.setVisibility(View.VISIBLE);

                if (animate) {

                    layoutInstrumentSelection.setAlpha(0f);
                    layoutInstrumentSelection.setTranslationY(-dp(16));

                    layoutInstrumentSelection.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setDuration(450)
                            .setInterpolator(new AccelerateDecelerateInterpolator())
                            .start();

                } else {

                    layoutInstrumentSelection.setAlpha(1f);
                    layoutInstrumentSelection.setTranslationY(0f);
                }

            } else {

                layoutInstrumentSelection.setAlpha(1f);
                layoutInstrumentSelection.setTranslationY(0f);
            }

        } else {

            if (layoutInstrumentSelection.getVisibility() == View.VISIBLE) {

                if (animate) {

                    layoutInstrumentSelection.animate()
                            .alpha(0f)
                            .translationY(-dp(16))
                            .setDuration(350)
                            .setInterpolator(new AccelerateDecelerateInterpolator())
                            .withEndAction(() -> {

                                if (!soundEffectsEnabled) {
                                    layoutInstrumentSelection.setVisibility(View.GONE);
                                }

                                layoutInstrumentSelection.setAlpha(1f);
                                layoutInstrumentSelection.setTranslationY(0f);
                            })
                            .start();

                } else {

                    layoutInstrumentSelection.setVisibility(View.GONE);
                    layoutInstrumentSelection.setAlpha(1f);
                    layoutInstrumentSelection.setTranslationY(0f);
                }
            }
        }
    }



    private void updateToggleUI(
            View track,
            View thumb,
            TextView status,
            boolean enabled
    ) {

        int trackColor = enabled ? COLOR_GREEN : 0xFF35445A;
        int thumbColor = enabled ? COLOR_WHITE : 0xFFAAB4C5;

        GradientDrawable trackBackground = new GradientDrawable();
        trackBackground.setShape(GradientDrawable.RECTANGLE);
        trackBackground.setCornerRadius(dp(30));
        trackBackground.setColor(trackColor);

        track.setBackground(trackBackground);

        GradientDrawable thumbBackground = new GradientDrawable();
        thumbBackground.setShape(GradientDrawable.OVAL);
        thumbBackground.setColor(thumbColor);

        thumb.setBackground(thumbBackground);

        float translation = enabled ? dp(38) : 0f;

        thumb.animate()
                .translationX(translation)
                .setDuration(200)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        status.setText(enabled ? "ON" : "OFF");
        status.setTextColor(enabled ? 0xFF55D99A : COLOR_MUTED);
    }

    private void selectInstrument(String instrument) {

        selectedInstrument = instrument;

        preferences.edit()
                .putString("selectedInstrument", instrument)
                .apply();

        updateInstrumentSelection();
    }

    private void updateInstrumentSelection() {

        TextView[] instruments = {
                tvDefaultTap,
                tvPiano,
                tvFlute,
                tvGuitar,
                tvMarimba,
                tvBell
        };

        String[] names = {
                "default_tap",
                "piano",
                "flute",
                "guitar",
                "marimba",
                "bell"
        };

        for (int i = 0; i < instruments.length; i++) {

            boolean selected = selectedInstrument.equals(names[i]);

            GradientDrawable background = new GradientDrawable();
            background.setShape(GradientDrawable.RECTANGLE);
            background.setCornerRadius(dp(12));

            if (selected) {
                background.setColor(0xFF174D4B);
                background.setStroke(dp(1), COLOR_CYAN);
            } else {
                background.setColor(COLOR_DARK);
                background.setStroke(dp(1), 0xFF35445A);
            }

            instruments[i].setBackground(background);

            instruments[i].setTextColor(
                    selected ? COLOR_CYAN : COLOR_WHITE
            );

            instruments[i].setAlpha(selected ? 1f : 0.8f);
        }
    }

    private int dp(float value) {
        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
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

        showSavedState(btnSaveSingle, true);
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

        showSavedState(btnSaveTwoPlayer, false);
    }

    private void showSavedState(Button button, boolean singlePlayer) {

        Runnable previousReset = singlePlayer
                ? singleSaveReset
                : twoPlayerSaveReset;

        if (previousReset != null) {
            handler.removeCallbacks(previousReset);
        }

        button.animate().cancel();

        button.animate()
                .alpha(0f)
                .setDuration(120)
                .withEndAction(() -> {

                    button.setText("✓  Saved Successfully");

                    button.setBackgroundTintList(
                            android.content.res.ColorStateList.valueOf(COLOR_SAVED)
                    );

                    button.setTextColor(COLOR_WHITE);

                    button.animate()
                            .alpha(1f)
                            .setDuration(180)
                            .start();
                })
                .start();

        Runnable resetAction = () -> {

            button.animate().cancel();

            button.animate()
                    .alpha(0f)
                    .setDuration(120)
                    .withEndAction(() -> {

                        if (singlePlayer) {

                            button.setText("Save Name");

                            button.setBackgroundTintList(
                                    android.content.res.ColorStateList.valueOf(COLOR_CYAN)
                            );

                        } else {

                            button.setText("Save Names");

                            button.setBackgroundTintList(
                                    android.content.res.ColorStateList.valueOf(COLOR_ORANGE)
                            );
                        }

                        button.setTextColor(COLOR_DARK);

                        button.animate()
                                .alpha(1f)
                                .setDuration(180)
                                .start();
                    })
                    .start();
        };

        if (singlePlayer) {
            singleSaveReset = resetAction;
        } else {
            twoPlayerSaveReset = resetAction;
        }

        handler.postDelayed(resetAction, 1500);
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
                drawerPanel.getTranslationX(),
                width
        );

        panelAnimator.setDuration(350);
        panelAnimator.setInterpolator(
                new AccelerateDecelerateInterpolator()
        );

        panelAnimator.addUpdateListener(animation ->
                drawerPanel.setTranslationX(
                        (float) animation.getAnimatedValue()
                )
        );

        ValueAnimator shadeAnimator = ValueAnimator.ofFloat(
                drawerShade.getAlpha(),
                0f
        );

        shadeAnimator.setDuration(300);

        shadeAnimator.addUpdateListener(animation ->
                drawerShade.setAlpha(
                        (float) animation.getAnimatedValue()
                )
        );

        panelAnimator.addListener(
                new android.animation.AnimatorListenerAdapter() {

                    @Override
                    public void onAnimationEnd(
                            android.animation.Animator animation
                    ) {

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
                }
        );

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

        Intent intent = new Intent(
                MainActivity.this,
                GameActivity.class
        );

        intent.putExtra("singlePlayer", singlePlayer);

        startActivity(intent);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
