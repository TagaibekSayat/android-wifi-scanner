package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Setting_Page extends AppCompatActivity {

    BottomNavigationView bottomNavigation;
    RelativeLayout exitThisApp,helpPage,enterPinCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_setting_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        bottomNavigation = findViewById(R.id.bottomNavigation);
        exitThisApp = findViewById(R.id.exitThisApp);
        helpPage = findViewById(R.id.helpPage);
        enterPinCode = findViewById(R.id.enterPinCode);


        helpPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), HeplPage.class));
            }
        });

        enterPinCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), ResetPinActivity.class));
            }
        });

        exitThisApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishAffinity();
            }
        });

        bottomNavigation.setSelectedItemId(R.id.settings_Page);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if(itemId == R.id.home_Page){
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0,0);
                finish();
                return true;
            } else if (itemId == R.id.wifi_Page) {
                startActivity(new Intent(getApplicationContext(), Wifi_Page.class));
                overridePendingTransition(0,0);
                finish();
                return true;
            }else if (itemId == R.id.settings_Page) {

                return true;
            }
            return false;
        });
    }
}