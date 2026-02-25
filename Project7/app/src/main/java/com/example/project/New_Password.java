package com.example.project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashSet;
import java.util.Set;

public class New_Password extends AppCompatActivity {

    private EditText etWifiName,etWifiPassword;
    private Button btnSave;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME="WifiSecurityPrefs";
    private static final String KEY_WIFI="SavedWifiKeys";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etWifiName = findViewById(R.id.etWifiName);
        etWifiPassword = findViewById(R.id.etWifiPassword);
        btnSave =  findViewById(R.id.btnSave);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        btnSave.setOnClickListener(v -> saveKeys());

    }

    private void saveKeys() {
        String wifiName = etWifiName.getText().toString();
        String wifiPassword = etWifiPassword.getText().toString();

        if (wifiPassword.isEmpty() || wifiName.isEmpty()) {
            Toast.makeText(this, "One field is not filled!", Toast.LENGTH_SHORT).show();
            return;
        }

        String wifi = "Wifi Name " + wifiName + " | Wifi Password " + wifiPassword;

        SharedPreferences.Editor editor = sharedPreferences.edit();

        Set<String> wifiSave = new HashSet<>(sharedPreferences.getStringSet(PREFS_NAME, new HashSet<>()));

        wifiSave.add(wifi);
        editor.putStringSet(PREFS_NAME, wifiSave); // Өзгертілген көшірмені сақтау
        editor.apply();

        Toast.makeText(this, "WiFi name and password saved!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(getApplicationContext(), MyPassword_Page.class));
        finish();
    }
}