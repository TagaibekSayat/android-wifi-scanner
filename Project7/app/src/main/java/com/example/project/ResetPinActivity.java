package com.example.project;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ResetPinActivity extends AppCompatActivity {

    private EditText etOldPin, etNewPin;
    private Button btnChangePin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_pin);

        etOldPin = findViewById(R.id.etOldPin);
        etNewPin = findViewById(R.id.etNewPin);
        btnChangePin = findViewById(R.id.btnChangePin);

        SharedPreferences prefs = getSharedPreferences("PinPrefs", Context.MODE_PRIVATE);
        String savedPin = prefs.getString("pin_code", null);

        btnChangePin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String oldPin = etOldPin.getText().toString().trim();
                String newPin = etNewPin.getText().toString().trim();

                if (!oldPin.equals(savedPin)) {
                    Toast.makeText(ResetPinActivity.this, "Old PIN is incorrect!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPin.length() != 4) {
                    Toast.makeText(ResetPinActivity.this, "New PIN must be 4 digits!", Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("pin_code", newPin);
                editor.apply();

                Toast.makeText(ResetPinActivity.this, "PIN successfully changed!", Toast.LENGTH_SHORT).show();
                finish(); // не болмаса, басқа бетке бағытта
            }
        });
    }
}
