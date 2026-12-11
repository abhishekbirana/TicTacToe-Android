
package com.abhishek.tictactoe.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.abhishek.tictactoe.R;

public class SettingsActivity extends AppCompatActivity {

    private EditText etSinglePlayer, etPlayer1, etPlayer2;
    private Switch switchMusic;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferences = getSharedPreferences("TicTacToeSettings", MODE_PRIVATE);

        etSinglePlayer = findViewById(R.id.etSinglePlayer);
        etPlayer1 = findViewById(R.id.etPlayer1);
        etPlayer2 = findViewById(R.id.etPlayer2);
        switchMusic = findViewById(R.id.switchMusic);

        Button btnSaveSingle = findViewById(R.id.btnSaveSingle);
        Button btnSaveTwoPlayer = findViewById(R.id.btnSaveTwoPlayer);
        Button btnBack = findViewById(R.id.btnSettingsBack);

        etSinglePlayer.setText(preferences.getString("singlePlayerName", "Player"));
        etPlayer1.setText(preferences.getString("player1Name", "Player 1"));
        etPlayer2.setText(preferences.getString("player2Name", "Player 2"));

        switchMusic.setChecked(preferences.getBoolean("musicEnabled", true));

        btnSaveSingle.setOnClickListener(v -> {
            String name = etSinglePlayer.getText().toString().trim();

            if (name.isEmpty()) {
                etSinglePlayer.setError("Enter player name");
                return;
            }

            preferences.edit()
                    .putString("singlePlayerName", name)
                    .apply();

            Toast.makeText(this, "Player name saved", Toast.LENGTH_SHORT).show();
        });

        btnSaveTwoPlayer.setOnClickListener(v -> {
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
        });

        switchMusic.setOnCheckedChangeListener((buttonView, isChecked) ->
                preferences.edit()
                        .putBoolean("musicEnabled", isChecked)
                        .apply()
        );

        btnBack.setOnClickListener(v -> finish());
    }
}
