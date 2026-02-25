package com.example.project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigation;
    ConstraintLayout aiHelpCard, generate_password, saved_password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        aiHelpCard = findViewById(R.id.aiHelpCard);
        generate_password = findViewById(R.id.generate_password);
        saved_password = findViewById(R.id.saved_password);

        saved_password.setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), MyPassword_Page.class)));

        generate_password.setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), Generator_Page.class)));

        aiHelpCard.setOnClickListener(v ->
                startActivity(new Intent(getApplicationContext(), Ai_Page.class)));

        bottomNavigation.setSelectedItemId(R.id.home_Page);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.home_Page) {
                return true;
            } else if (itemId == R.id.wifi_Page) {
                startActivity(new Intent(getApplicationContext(), Wifi_Page.class));
                overridePendingTransition(0, 0);
                finish();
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
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String language = prefs.getString("App_Lang", "en");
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
