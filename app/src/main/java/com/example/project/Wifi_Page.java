package com.example.project;

// Android SDK және UI кітапханаларын импорттау
import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import io.noties.markwon.Markwon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Wifi_Page extends AppCompatActivity {

    private WifiManager wifiManager;
    private ListView wifiList;
    private Button btnScan;
    private Spinner filterSpinner;
    private List<ScanResult> results = new ArrayList<>();
    private BottomNavigationView bottomNavigation;
    private static final int LOCATION_PERMISSION_REQUEST = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wifi_page);

        btnScan = findViewById(R.id.btnScan);
        wifiList = findViewById(R.id.wifiList);
        filterSpinner = findViewById(R.id.filterSpinner);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        wifiManager = (WifiManager) getSystemService(WIFI_SERVICE);

        // Фильтр опцияларын орнату
        String[] filterOptions = {
                getString(R.string.filter_all),
                getString(R.string.filter_secure),
                getString(R.string.filter_open)
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, filterOptions);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSpinner.setAdapter(spinnerAdapter);

        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                scanWifi();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnScan.setOnClickListener(v -> startScan());

        wifiList.setOnItemClickListener((parent, view, position, id) -> {
            ScanResult result = results.get(position);
            String info = "SSID: " + result.SSID + "\n"
                    + "Security: " + result.capabilities + "\n"
                    + "Signal: " + result.level + " dBm\n"
                    + "Frequency: " + result.frequency + " MHz";

            Toast.makeText(this, getString(R.string.thinking_ai), Toast.LENGTH_SHORT).show();

            ChatApiHelper.askAI(getString(R.string.ai_prompt) + "\n" + info,
                    new ChatApiHelper.ResponseCallback() {
                        @Override
                        public void onResponse(String response) {
                            runOnUiThread(() -> showAiDialog(response));
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> Toast.makeText(Wifi_Page.this,
                                    "Error: " + error, Toast.LENGTH_LONG).show());
                        }
                    });
        });

          bottomNavigation.setSelectedItemId(R.id.wifi_Page);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.home_Page) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.wifi_Page) {
                return true;
            } else if (itemId == R.id.settings_Page) {
                startActivity(new Intent(getApplicationContext(), Setting_Page.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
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

    // Начать сканирование
    private void startScan() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        } else {
            scanWifi();
        }
    }

    // Сканирование и фильтрация Wi-Fi
    @SuppressLint("MissingPermission")
    private void scanWifi() {
        wifiManager.startScan();
        results = wifiManager.getScanResults();

        List<ScanResult> filteredList = new ArrayList<>();
        String selectedFilter = filterSpinner.getSelectedItem().toString();

        for (ScanResult result : results) {
            String cap = result.capabilities;
            if (selectedFilter.equals(getString(R.string.filter_all)) ||
                    (selectedFilter.equals(getString(R.string.filter_secure)) && (cap.contains("WPA2") || cap.contains("WPA3"))) ||
                    (selectedFilter.equals(getString(R.string.filter_open)) && (!cap.contains("WPA") && !cap.contains("WEP")))) {
                filteredList.add(result);
            }
        }

        WifiAdapter adapter = new WifiAdapter(this, filteredList);
        wifiList.setAdapter(adapter);
        results = filteredList;
    }

    // Обработка результата разрешения
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            scanWifi();
        }
    }

    // Диалоговое окно для отображения ответа ИИ
    private void showAiDialog(String response) {
        if (isFinishing() || isDestroyed()) return;

        View dialogView = LayoutInflater.from(Wifi_Page.this).inflate(R.layout.ai_response_dialog, null);
        TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
        TextView dialogMessage = dialogView.findViewById(R.id.dialogMessage);

        dialogTitle.setText(getString(R.string.ai_dialog_title));

        AlertDialog dialog = new AlertDialog.Builder(Wifi_Page.this)
                .setView(dialogView)
                .setPositiveButton(getString(R.string.close), null)
                .create();
        dialog.show();

        String cleanedResponse = response
                .replaceAll("\\*\\*", "")
                .replaceAll("###", "")
                .replaceAll("(?m)^- ", "\u2022 ")
                .trim();

        dialogMessage.setTextColor(Color.BLACK);
        dialogMessage.setText(cleanedResponse); // ← Только ответ от ИИ
    }

    // Диалоговое окно выхода при нажатии пользователем кнопки "назад"
    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.exit))
                .setMessage(getString(R.string.confirm_exit))
                .setPositiveButton(getString(R.string.yes), (dialog, which) -> finishAffinity())
                .setNegativeButton(getString(R.string.no), null)
                .show();
    }
}
