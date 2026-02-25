package com.example.project;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class Setting_Page extends AppCompatActivity {

    BottomNavigationView bottomNavigation;
    MaterialCardView exitThisApp, helpPage;
    Spinner languageSpinner;
    boolean isFirstTime = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale(); // Тілді қолданар алдында жүктеу
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_page);

        // View-лерді байланыстыру
        bottomNavigation = findViewById(R.id.bottomNavigation);
        exitThisApp = findViewById(R.id.exitThisApp);
        helpPage = findViewById(R.id.helpPage);
        languageSpinner = findViewById(R.id.languageSpinner);

        // Тіл таңдауы
        setupLanguageSpinner();

        // Көмек бетіне өту
        helpPage.setOnClickListener(v -> startActivity(new Intent(this, HeplPage.class)));

        // Шығу
        exitThisApp.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.exit)
                    .setMessage(R.string.confirm_exit)
                    .setPositiveButton(R.string.yes, (dialog, which) -> finishAffinity())
                    .setNegativeButton(R.string.no, null)
                    .show();
        });

        // Төменгі навигация
        bottomNavigation.setSelectedItemId(R.id.settings_Page);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.home_Page) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.wifi_Page) {
                startActivity(new Intent(getApplicationContext(), Wifi_Page.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.settings_Page) {
                return true;
            }
            return false;
        });
    }

    private void setupLanguageSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.languages_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(adapter);

        String currentLang = getSharedPreferences("Settings", MODE_PRIVATE)
                .getString("App_Lang", "en");

        switch (currentLang) {
            case "kk":
                languageSpinner.setSelection(0);
                break;
            case "ru":
                languageSpinner.setSelection(1);
                break;
            default:
                languageSpinner.setSelection(2);
                break;
        }

        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isFirstTime) {
                    isFirstTime = false;
                    return;
                }

                String selectedLang = position == 0 ? "kk" : position == 1 ? "ru" : "en";
                if (!selectedLang.equals(currentLang)) {
                    setLocale(selectedLang);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setLocale(String langCode) {
        SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
        editor.putString("App_Lang", langCode);
        editor.apply();

        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());

        recreate();
    }

    private void loadLocale() {
        String language = getSharedPreferences("Settings", MODE_PRIVATE)
                .getString("App_Lang", "en");
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.exit)
                .setMessage(R.string.confirm_exit)
                .setPositiveButton(R.string.yes, (dialog, which) -> finishAffinity())
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
