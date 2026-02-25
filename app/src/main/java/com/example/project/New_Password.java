package com.example.project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class New_Password extends AppCompatActivity {

    private EditText etWifiName, etWifiPassword;
    private Button btnSave;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "WifiSecurityPrefs";
    private static final String KEY_WIFI = "SavedWifiKeys";
    private ImageButton imgbutton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale(); // Тілді жүктеу
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // View-лерді байланыстыру
        imgbutton = findViewById(R.id.imgbutton);
        etWifiName = findViewById(R.id.etWifiName);
        etWifiPassword = findViewById(R.id.etWifiPassword);
        btnSave = findViewById(R.id.btnSave);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        imgbutton.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), MyPassword_Page.class));
            finish();
        });

        btnSave.setOnClickListener(v -> saveKeys());
    }

    private void saveKeys() {
        String wifiName = etWifiName.getText().toString().trim();
        String wifiPassword = etWifiPassword.getText().toString().trim();

        if (wifiName.isEmpty() || wifiPassword.isEmpty()) {
            Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        String wifi = getString(R.string.wifi_name_colon) + wifiName + " | " +
                getString(R.string.wifi_password_colon) + wifiPassword;

        SharedPreferences.Editor editor = sharedPreferences.edit();
        Set<String> wifiSave = new HashSet<>(sharedPreferences.getStringSet(PREFS_NAME, new HashSet<>()));
        wifiSave.add(wifi);

        editor.putStringSet(PREFS_NAME, wifiSave);
        editor.apply();

        Toast.makeText(this, getString(R.string.saved_successfully), Toast.LENGTH_SHORT).show();

        startActivity(new Intent(getApplicationContext(), MyPassword_Page.class));
        finish();
    }

    private void loadLocale() {
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String language = prefs.getString("App_Lang", "en");
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }
}
