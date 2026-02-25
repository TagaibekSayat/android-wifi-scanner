package com.example.project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Entry_page extends AppCompatActivity {
    private StringBuilder enteredPin = new StringBuilder();
    private View dot1, dot2, dot3, dot4;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entry_page);

        prefs = getSharedPreferences("PinPrefs", Context.MODE_PRIVATE);
        String savedPin = prefs.getString("pin_code", null);

        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        dot4 = findViewById(R.id.dot4);

   ;

        GridLayout keypad = findViewById(R.id.keypad);
        for (int i = 0; i < keypad.getChildCount(); i++) {
            View v = keypad.getChildAt(i);
            if (v instanceof Button) {
                v.setOnClickListener(view -> {
                    Button btn = (Button) view;
                    addDigit(btn.getText().toString(), savedPin);
                });
            }
        }

        findViewById(R.id.btnDelete).setOnClickListener(v -> removeDigit());
    }

    private void addDigit(String digit, String savedPin) {
        if (enteredPin.length() < 4) {
            enteredPin.append(digit);
            updateDots();

            if (enteredPin.length() == 4) {
                if (enteredPin.toString().equals(savedPin)) {
                    Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Incorrect PIN!", Toast.LENGTH_SHORT).show();
                    enteredPin.setLength(0); // PIN тазалау
                    updateDots();
                }
            }
        }
    }

    private void removeDigit() {
        if (enteredPin.length() > 0) {
            enteredPin.deleteCharAt(enteredPin.length() - 1);
            updateDots();
        }
    }

    private void updateDots() {
        dot1.setBackgroundResource(enteredPin.length() > 0 ? R.drawable.dot_filled : R.drawable.dot_empty);
        dot2.setBackgroundResource(enteredPin.length() > 1 ? R.drawable.dot_filled : R.drawable.dot_empty);
        dot3.setBackgroundResource(enteredPin.length() > 2 ? R.drawable.dot_filled : R.drawable.dot_empty);
        dot4.setBackgroundResource(enteredPin.length() > 3 ? R.drawable.dot_filled : R.drawable.dot_empty);
    }
}
