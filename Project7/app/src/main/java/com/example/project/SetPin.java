package com.example.project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SetPin extends AppCompatActivity {

    private EditText etNewPin;
    private Button sendButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // SharedPreferences-ті тексеру
        SharedPreferences prefs = getSharedPreferences("PinPrefs", Context.MODE_PRIVATE);
        String savedPin = prefs.getString("pin_code", null);

        if (savedPin != null) {
            startActivity(new Intent(SetPin.this, Entry_page.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_set_pin);

        etNewPin = findViewById(R.id.etNewPin);
        sendButton = findViewById(R.id.sendButton);

        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newPin = etNewPin.getText().toString().trim();

                if (newPin.length() != 4) {
                    Toast.makeText(SetPin.this, "The PIN must be 4 digits!", Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("pin_code", newPin);
                editor.apply();

                Toast.makeText(SetPin.this, "PIN has been set!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SetPin.this, Entry_page.class));
                finish();
            }
        });
    }
}
