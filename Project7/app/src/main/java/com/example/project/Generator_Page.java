package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Random;

public class Generator_Page extends AppCompatActivity {

    BottomNavigationView bottomNavigation;
    TextView tvGeneratedPassword, tvPasswordLength;
    ImageView btnGenerate, btnCopy;
    SeekBar seekBarLength;
    Switch switchUpperCase, switchletterCase, switchNumbers, switchSpecialChars;

    private static final String SPECIAL_CHARS = "!@#$%^&*()[];:,.<>?/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_generator_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        bottomNavigation = findViewById(R.id.bottomNavigation);

        tvGeneratedPassword = findViewById(R.id.tvGeneratedPassword);
        tvPasswordLength = findViewById(R.id.tvPasswordLength);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnCopy = findViewById(R.id.btnCopy);
        seekBarLength = findViewById(R.id.seekBarLength);
        switchUpperCase = findViewById(R.id.switchUpperCase);
        switchletterCase = findViewById(R.id.switchleeterCase);
        switchNumbers = findViewById(R.id.switchNumbers);
        switchSpecialChars = findViewById(R.id.switchSpecialChars);

        seekBarLength.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvPasswordLength.setText("Длина пароля:" + (progress + 4));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        btnGenerate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generatedPassword();
            }
        });
        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                        getSystemService(CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Generated Password",
                        tvGeneratedPassword.getText().toString());
                clipboard.setPrimaryClip(clip);
                Toast.makeText(Generator_Page.this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

    }
    private void generatedPassword() {
        int length = seekBarLength.getProgress() + 4;
        StringBuilder password = new StringBuilder();
        Random random = new Random();
        String chars = "";

        if (switchUpperCase.isChecked()) chars += "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        if (switchletterCase.isChecked()) chars += "abcdefghijklmnopqrstuvwxyz";
        if (switchNumbers.isChecked()) chars += "0123456789";
        if (switchSpecialChars.isChecked()) chars += SPECIAL_CHARS;

        if (chars.isEmpty()) {
            tvGeneratedPassword.setText("Error: No character set selected!");
            return;
        }

        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }

        tvGeneratedPassword.setText(password.toString());
    }
}