package com.example.project;

import static android.provider.SettingsSlicesContract.KEY_WIFI;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MyPassword_Page extends AppCompatActivity {
    FloatingActionButton newPass;

    private ListView lvSavedKeys;
    private SharedPreferences sharedPreferences;
    private ArrayAdapter<String> adapter;
    private List<String> savedKeysList;
    private static final String PREFS_NAME="WifiSecurityPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_password_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        lvSavedKeys = findViewById(R.id.lvSavedKeys);
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        savedKeysList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,savedKeysList);
        lvSavedKeys.setAdapter(adapter);

        loadSavedKeys();

///////////////////////////////////////////////////////        ////////////////////////////////////////////////////////////////
        newPass = findViewById(R.id.newPass);

        newPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), New_Password.class));
                finish();
            }
        });


    }
//////////////////////////////////////////////////////////// ///////////////////////////////////////////////////////////////////////////////////
    private void loadSavedKeys() {
        Set<String> savedWifiKeys = sharedPreferences.getStringSet(PREFS_NAME,new HashSet<>());
        savedKeysList.clear();
        savedKeysList.addAll(savedWifiKeys);
        adapter.notifyDataSetChanged();
    }
}