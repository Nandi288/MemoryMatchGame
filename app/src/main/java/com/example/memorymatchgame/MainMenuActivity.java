package com.example.memorymatchgame;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainMenuActivity extends AppCompatActivity {
    private TextView tvWelcome, tvHighScore;
    private Button btnPlay, btnScores, btnLogout;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        // Check if user is logged in
        if (!isUserLoggedIn()) {
            redirectToLogin();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        // Initialize views
        tvWelcome = findViewById(R.id.tvWelcome);
        tvHighScore = findViewById(R.id.tvHighScore);
        btnPlay = findViewById(R.id.btnPlay);
        btnScores = findViewById(R.id.btnScores);
        btnLogout = findViewById(R.id.btnLogout);

        // Get username and display welcome message
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String username = preferences.getString("username", "User");
        int userId = preferences.getInt("user_id", -1);

        tvWelcome.setText("Welcome, " + username + "!");

        // Get and display high score
        if (userId != -1) {
            int highScore = dbHelper.getHighScore(userId);
            tvHighScore.setText("High Score: " + highScore);
        }

        // Play button click - now goes to level selection
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainMenuActivity.this, LevelSelectionActivity.class));
            }
        });

        // Scores button click
        btnScores.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainMenuActivity.this, ScoresActivity.class));
            }
        });

        // Logout button click
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });
    }

    private boolean isUserLoggedIn() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return preferences.contains("username");
    }

    private void redirectToLogin() {
        startActivity(new Intent(MainMenuActivity.this, LoginActivity.class));
        finish();
    }

    private void logoutUser() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        redirectToLogin();
    }
}