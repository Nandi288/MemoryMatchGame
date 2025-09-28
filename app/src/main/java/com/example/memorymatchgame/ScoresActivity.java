package com.example.memorymatchgame;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScoresActivity extends AppCompatActivity {
    private static final String TAG = "ScoresActivity";

    private LinearLayout scoresLayout;
    private DatabaseHelper dbHelper;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

        dbHelper = new DatabaseHelper(this);
        scoresLayout = findViewById(R.id.scoresLayout);
        btnBack = findViewById(R.id.btnBack);

        // Check if user is logged in
        if (!isUserLoggedIn()) {
            // Redirect to login if not authenticated
            finish();
            return;
        }

        displayScores();

        // Back button click listener using lambda
        btnBack.setOnClickListener(v -> finish());

        // Handle the system back button safely
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private boolean isUserLoggedIn() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return preferences.contains("username");
    }

    private void displayScores() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int userId = preferences.getInt("user_id", -1);

        if (userId == -1) {
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT score, date FROM scores WHERE user_id = ? ORDER BY score DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        // Clear any existing views first
        scoresLayout.removeAllViews();

        // Add title for scores using string resource
        TextView titleView = new TextView(this);
        titleView.setText(R.string.your_high_scores);
        titleView.setTextSize(20);
        titleView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        titleView.setPadding(0, 16, 0, 32);
        scoresLayout.addView(titleView);

        if (cursor.getCount() == 0) {
            // No scores yet using string resource
            TextView noScoresView = new TextView(this);
            noScoresView.setText(R.string.no_scores_yet);
            noScoresView.setTextSize(16);
            noScoresView.setPadding(0, 16, 0, 16);
            scoresLayout.addView(noScoresView);
        } else {
            // Display all scores
            while (cursor.moveToNext()) {
                int score = cursor.getInt(cursor.getColumnIndexOrThrow("score"));
                String dateStr = cursor.getString(cursor.getColumnIndexOrThrow("date"));

                // Format date with null safety
                String displayDate = formatDate(dateStr);

                // Create score view using proper String.format with Locale
                TextView scoreView = new TextView(this);
                String scoreText = String.format(Locale.getDefault(),
                        getString(R.string.score_format), score, displayDate);
                scoreView.setText(scoreText);
                scoreView.setTextSize(18);
                scoreView.setPadding(0, 16, 0, 16);

                scoresLayout.addView(scoreView);
            }
        }

        cursor.close();
    }

    private String formatDate(String dateStr) {
        if (dateStr == null) {
            return getString(R.string.unknown_date);
        }

        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault());
            Date date = inputFormat.parse(dateStr);
            if (date != null) {
                return outputFormat.format(date);
            }
        } catch (Exception e) {
            // Use proper logging instead of printStackTrace
            Log.e(TAG, "Error formatting date: " + dateStr, e);
        }

        return dateStr; // Return original string if formatting fails
    }
}