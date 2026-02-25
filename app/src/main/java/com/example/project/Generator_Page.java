package com.example.project;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;
import java.util.Random;

public class Generator_Page extends AppCompatActivity {

    BottomNavigationView bottomNavigation;
    TextView tvGeneratedPassword, tvPasswordLength;
    ImageView btnGenerate, btnCopy;
    SeekBar seekBarLength;
    Switch switchUpperCase, switchletterCase, switchNumbers, switchSpecialChars;
    ImageButton btnBack;

    private static final String SPECIAL_CHARS = "!@#$%^&*()[];:,.<>?/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale(); // тілді жүктеу
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_generator_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // View-лерді байланыстыру
        bottomNavigation = findViewById(R.id.bottomNavigation);
        btnBack = findViewById(R.id.btnBack);
        tvGeneratedPassword = findViewById(R.id.tvGeneratedPassword);
        tvPasswordLength = findViewById(R.id.tvPasswordLength);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnCopy = findViewById(R.id.btnCopy);
        seekBarLength = findViewById(R.id.seekBarLength);
        switchUpperCase = findViewById(R.id.switchUpperCase);
        switchletterCase = findViewById(R.id.switchleeterCase);
        switchNumbers = findViewById(R.id.switchNumbers);
        switchSpecialChars = findViewById(R.id.switchSpecialChars);

        // Артқа қайту батырмасы
        btnBack.setOnClickListener(v -> finish());

        // Пароль ұзындығын көрсету
        seekBarLength.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int length = progress + 4;
                String label = getString(R.string.password_length_prefix, length);
                tvPasswordLength.setText(label);
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Генерация
        btnGenerate.setOnClickListener(v -> generatePassword());

        // Көшіру
        btnCopy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText(getString(R.string.clipboard_label),
                    tvGeneratedPassword.getText().toString());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
        });
    }

    private void generatePassword() {
        int length = seekBarLength.getProgress() + 4;
        StringBuilder password = new StringBuilder();
        Random random = new Random();
        String chars = "";

        if (switchUpperCase.isChecked()) chars += "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        if (switchletterCase.isChecked()) chars += "abcdefghijklmnopqrstuvwxyz";
        if (switchNumbers.isChecked()) chars += "0123456789";
        if (switchSpecialChars.isChecked()) chars += SPECIAL_CHARS;

        if (chars.isEmpty()) {
            tvGeneratedPassword.setText(R.string.error_no_charset);
            return;
        }

        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }

        tvGeneratedPassword.setText(password.toString());
    }

    private void loadLocale() {
        SharedPreferences preferences = getSharedPreferences("Settings", MODE_PRIVATE);
        String language = preferences.getString("App_Lang", "en");
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }
}
