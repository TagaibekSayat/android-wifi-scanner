package com.example.project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MyPassword_Page extends AppCompatActivity {

    private FloatingActionButton newPass;
    private ListView lvSavedKeys;
    private SharedPreferences sharedPreferences;
    private PasswordAdapter adapter;
    private List<String> savedKeysList;
    private static final String PREFS_NAME = "WifiSecurityPrefs";
    private ImageButton imgbutton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale(); // Тілді алдын ала жүктеу
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_password_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imgbutton = findViewById(R.id.imgbutton);
        lvSavedKeys = findViewById(R.id.lvSavedKeys);
        newPass = findViewById(R.id.newPass);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        savedKeysList = new ArrayList<>();
        adapter = new PasswordAdapter(this, savedKeysList);
        lvSavedKeys.setAdapter(adapter);

        // Артқа батырмасы
        imgbutton.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), MainActivity.class));
            finish();
        });

        // Жаңа пароль қосу
        newPass.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), New_Password.class));
            finish();
        });

        // Ұзақ басқанда жою
        lvSavedKeys.setOnItemLongClickListener((parent, view, position, id) -> {
            String selectedItem = savedKeysList.get(position);

            new AlertDialog.Builder(MyPassword_Page.this)
                    .setTitle(getString(R.string.delete_wifi_title))
                    .setMessage(getString(R.string.delete_wifi_message))
                    .setPositiveButton(getString(R.string.yes), (dialog, which) -> {
                        Set<String> currentSet = new HashSet<>(sharedPreferences.getStringSet(PREFS_NAME, new HashSet<>()));
                        currentSet.remove(selectedItem);

                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putStringSet(PREFS_NAME, currentSet);
                        editor.apply();

                        savedKeysList.remove(position);
                        adapter.notifyDataSetChanged();

                        Toast.makeText(MyPassword_Page.this, R.string.deleted_toast, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(getString(R.string.no), null)
                    .show();

            return true;
        });

        loadSavedKeys();
    }

    private void loadSavedKeys() {
        Set<String> savedWifiKeys = sharedPreferences.getStringSet(PREFS_NAME, new HashSet<>());
        savedKeysList.clear();
        savedKeysList.addAll(savedWifiKeys);
        adapter.notifyDataSetChanged();
    }

    // Password тізім адаптері
    private class PasswordAdapter extends ArrayAdapter<String> {
        public PasswordAdapter(Context context, List<String> data) {
            super(context, 0, data);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_password, parent, false);
            }

            TextView title = convertView.findViewById(R.id.textTitle);
            TextView subtitle = convertView.findViewById(R.id.textSubtitle);
            TextView emojiToggle = convertView.findViewById(R.id.emojiToggle);

            String entry = getItem(position);
            if (entry != null && entry.contains("|")) {
                String[] parts = entry.split("\\|");
                String wifiName = parts[0].trim();
                String password = parts[1].trim();

                title.setText(wifiName);
                subtitle.setText(getString(R.string.password_hidden));
                emojiToggle.setText("🙈");
                emojiToggle.setVisibility(View.VISIBLE);

                final boolean[] isVisible = {false};

                emojiToggle.setOnClickListener(v -> {
                    isVisible[0] = !isVisible[0];
                    if (isVisible[0]) {
                        subtitle.setText(getString(R.string.password_revealed, password));
                        emojiToggle.setText("👀");
                    } else {
                        subtitle.setText(getString(R.string.password_hidden));
                        emojiToggle.setText("🙈");
                    }
                });

            } else {
                title.setText(entry != null ? entry : getString(R.string.invalid_entry));
                subtitle.setText("");
                emojiToggle.setVisibility(View.GONE);
            }

            return convertView;
        }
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
