package com.example.memorymatchgame;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

public class LevelSelectionActivity extends AppCompatActivity {

    // Difficulty constants
    public static final String DIFFICULTY_EASY = "easy";
    public static final String DIFFICULTY_MEDIUM = "medium";
    public static final String DIFFICULTY_HARD = "hard";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_selection);

        // Check if user is logged in
        if (!isUserLoggedIn()) {
            redirectToLogin();
            return;
        }

        Button btnEasy = findViewById(R.id.btnEasy);
        Button btnMedium = findViewById(R.id.btnMedium);
        Button btnHard = findViewById(R.id.btnHard);
        Button btnBack = findViewById(R.id.btnBack); // Add this line

        // Using lambda expressions instead of anonymous inner classes
        btnEasy.setOnClickListener(v -> startGame(DIFFICULTY_EASY));
        btnMedium.setOnClickListener(v -> startGame(DIFFICULTY_MEDIUM));
        btnHard.setOnClickListener(v -> startGame(DIFFICULTY_HARD));
        btnBack.setOnClickListener(v -> finish()); // Add this line
    }

    private boolean isUserLoggedIn() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return preferences.contains("username");
    }

    private void redirectToLogin() {
        startActivity(new Intent(LevelSelectionActivity.this, LoginActivity.class));
        finish();
    }

    private void startGame(String difficulty) {
        Intent intent = new Intent(LevelSelectionActivity.this, GameActivity.class);
        intent.putExtra("difficulty", difficulty);
        startActivity(intent);
    }
}