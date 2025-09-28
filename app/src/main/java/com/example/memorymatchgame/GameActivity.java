package com.example.memorymatchgame;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameActivity extends AppCompatActivity {
    private GridLayout gridLayout;
    private TextView tvMoves;
    private TextView tvPairs;
    private int moves = 0;
    private int pairsFound = 0;
    private int totalPairs = 8;
    private final List<MemoryCard> cards = new ArrayList<>();
    private MemoryCard flippedCard = null;
    private boolean isProcessing = false;
    private DatabaseHelper dbHelper;
    private String difficulty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);


        if (!isUserLoggedIn()) {
            finish();
            return;
        }

        difficulty = getIntent().getStringExtra("difficulty");
        if (difficulty == null) {
            difficulty = LevelSelectionActivity.DIFFICULTY_EASY;
        }

        dbHelper = new DatabaseHelper(this);

        gridLayout = findViewById(R.id.gridLayout);
        tvMoves = findViewById(R.id.tvMoves);
        tvPairs = findViewById(R.id.tvPairs);
        TextView tvDifficulty = findViewById(R.id.tvDifficulty);


        String difficultyText = getString(R.string.difficulty_label,
                difficulty.substring(0, 1).toUpperCase() + difficulty.substring(1));
        tvDifficulty.setText(difficultyText);

        initializeGame();
    }

    private boolean isUserLoggedIn() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return preferences.contains("username");
    }

    private void initializeGame() {
        gridLayout.removeAllViews();
        cards.clear();
        moves = 0;
        pairsFound = 0;

        switch (difficulty) {
            case LevelSelectionActivity.DIFFICULTY_EASY:
                gridLayout.setColumnCount(4);
                gridLayout.setRowCount(4);
                totalPairs = 8;
                break;
            case LevelSelectionActivity.DIFFICULTY_MEDIUM:
                gridLayout.setColumnCount(5);
                gridLayout.setRowCount(4);
                totalPairs = 10;
                break;
            case LevelSelectionActivity.DIFFICULTY_HARD:
                gridLayout.setColumnCount(6);
                gridLayout.setRowCount(6);
                totalPairs = 18;
                break;
        }

        updateUI();


        List<Integer> cardValues = new ArrayList<>();
        for (int i = 1; i <= totalPairs; i++) {
            cardValues.add(i);
            cardValues.add(i);
        }


        Collections.shuffle(cardValues);


        for (int value : cardValues) {
            MemoryCard card = new MemoryCard(this, value);
            card.setOnClickListener(v -> onCardClick((MemoryCard) v));
            cards.add(card);
            gridLayout.addView(card);
        }
    }

    private void onCardClick(MemoryCard card) {
        if (isProcessing || card.isFlipped() || card == flippedCard) {
            return;
        }

        card.flip();

        if (flippedCard == null) {
            flippedCard = card;
        } else {
            moves++;
            updateUI();
            isProcessing = true;


            if (flippedCard.getValue() == card.getValue()) {
                pairsFound++;
                flippedCard.setMatched(true);
                card.setMatched(true);
                flippedCard = null;
                isProcessing = false;


                if (pairsFound == totalPairs) {
                    gameWon();
                }
            } else {
                new Handler().postDelayed(() -> {
                    flippedCard.flip();
                    card.flip();
                    flippedCard = null;
                    isProcessing = false;
                }, 1000);
            }
        }
    }

    private void updateUI() {
        tvMoves.setText(getString(R.string.moves_label, moves));
        tvPairs.setText(getString(R.string.pairs_label, pairsFound, totalPairs));
    }

    private void gameWon() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int userId = preferences.getInt("user_id", -1);

        if (userId != -1) {
            int baseScore = 1000 - (moves * 10);
            if (baseScore < 100) baseScore = 100;


            int finalScore = baseScore;
            switch (difficulty) {
                case LevelSelectionActivity.DIFFICULTY_MEDIUM:
                    finalScore = (int) (baseScore * 1.5);
                    break;
                case LevelSelectionActivity.DIFFICULTY_HARD:
                    finalScore = baseScore * 2;
                    break;
            }

            boolean success = dbHelper.saveScore(userId, finalScore);
            if (success) {
                Toast.makeText(this, R.string.score_saved, Toast.LENGTH_SHORT).show();
            }
        }

        Toast.makeText(this, getString(R.string.game_won_message, moves), Toast.LENGTH_LONG).show();


        new Handler().postDelayed(this::finish, 3000);
    }
}