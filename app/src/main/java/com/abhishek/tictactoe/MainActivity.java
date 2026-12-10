package com.abhishek.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.abhishek.tictactoe.activities.GameActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnSinglePlayer;
    private Button btnTwoPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnSinglePlayer = findViewById(R.id.btnSinglePlayer);
        btnTwoPlayer = findViewById(R.id.btnTwoPlayer);

        btnSinglePlayer.setOnClickListener(v -> startGame(true));

        btnTwoPlayer.setOnClickListener(v -> startGame(false));
    }

    private void startGame(boolean singlePlayer) {

        Intent intent = new Intent(MainActivity.this, GameActivity.class);

        intent.putExtra("singlePlayer", singlePlayer);

        startActivity(intent);
    }
}

