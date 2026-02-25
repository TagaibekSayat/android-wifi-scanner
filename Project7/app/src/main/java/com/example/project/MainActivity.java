package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    BottomNavigationView bottomNavigation;
    ConstraintLayout aiHelpCard;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bottomNavigation = findViewById(R.id.bottomNavigation);
        aiHelpCard = findViewById(R.id.aiHelpCard);



        aiHelpCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), Ai_Page.class));
            }
        });


        bottomNavigation.setSelectedItemId(R.id.home_Page);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if(itemId == R.id.home_Page){
                return true;
            }
            else if (itemId == R.id.wifi_Page) {
                startActivity(new Intent(getApplicationContext(), Wifi_Page.class));
                overridePendingTransition(0,0);
                finish();
                return true;
            }else if (itemId == R.id.settings_Page) {
                startActivity(new Intent(getApplicationContext(), Setting_Page.class));
                overridePendingTransition(0,0);
                finish();
                return true;
            }
            return false;
        });
    }

}