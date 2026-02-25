package com.example.project;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PasswordAdapter extends ArrayAdapter<String> {

    private final SharedPreferences sharedPreferences;
    private final Context context;
    private static final String PREFS_NAME = "WifiSecurityPrefs";

    public PasswordAdapter(Context context, List<String> items) {
        super(context, 0, items);
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        String data = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_password, parent, false);
        }

        TextView textTitle = convertView.findViewById(R.id.textTitle);
        TextView textSubtitle = convertView.findViewById(R.id.textSubtitle);
        TextView emojiToggle = convertView.findViewById(R.id.emojiToggle);


        if (data != null && data.contains("|")) {
            String[] parts = data.split("\\|");
            String wifiName = parts[0].trim();
            String password = parts[1].trim();

            textTitle.setText(wifiName);
            textSubtitle.setText("Password: ********");
            emojiToggle.setVisibility(View.VISIBLE);

            emojiToggle.setText("🙈");

            final boolean[] isVisible = {false};

            emojiToggle.setOnClickListener(v -> {
                isVisible[0] = !isVisible[0];
                if (isVisible[0]) {
                    textSubtitle.setText("Password: " + password);
                    emojiToggle.setText("👀");
                } else {
                    textSubtitle.setText("Password: ********");
                    emojiToggle.setText("🙈");
                }
            });



        } else {
            // Егер дерек қате форматта болса
            textTitle.setText(data != null ? data : "Unknown");
            textSubtitle.setText("");
            emojiToggle.setVisibility(View.GONE);
        }

        return convertView;
    }
}
