package com.example.memorymatchgame;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.GridLayout;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

public class MemoryCard extends AppCompatTextView {
    private final int value;
    private boolean isFlipped = false;
    private boolean isMatched = false;


    public MemoryCard(Context context) {
        this(context, null);
    }


    public MemoryCard(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }


    public MemoryCard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.value = 0;

        initializeAppearance();
    }


    public MemoryCard(Context context, int value) {
        super(context);
        this.value = value;
        initializeAppearance();
        setText(String.valueOf(value));
    }

    private void initializeAppearance() {
        setBackgroundColor(ContextCompat.getColor(getContext(), R.color.card_back));
        setTextColor(Color.TRANSPARENT);
        setGravity(Gravity.CENTER);
        setTextSize(24);

        int size = (int) (getResources().getDisplayMetrics().density * 80);
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = size;
        params.height = size;
        params.setMargins(8, 8, 8, 8);
        setLayoutParams(params);
    }

    public void flip() {
        if (isMatched) {
            return;
        }

        if (isFlipped) {
            setBackgroundColor(ContextCompat.getColor(getContext(), R.color.card_back));
            setTextColor(Color.TRANSPARENT);
        } else {
            setBackgroundColor(ContextCompat.getColor(getContext(), R.color.card_front));
            setTextColor(ContextCompat.getColor(getContext(), R.color.text_color));
        }

        isFlipped = !isFlipped;
    }

    public boolean isFlipped() {
        return isFlipped;
    }

    public int getValue() {
        return value;
    }

    public void setMatched(boolean matched) {
        isMatched = matched;
        if (matched) {
            setBackgroundColor(ContextCompat.getColor(getContext(), R.color.card_matched));
        }
    }

    public boolean isMatched() {
        return isMatched;
    }
}