package com.example.project;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project.ChatAdapter;
import com.example.project.ChatMessage;
import com.example.project.DeepSeekApiClient;
import com.example.project.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Ai_Page extends AppCompatActivity {

    private RecyclerView chatHistory;
    private EditText userInput;
    private ImageButton sendButton,btnBack;
    private ChatAdapter adapter;
    public static List<ChatMessage> chatMessages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale();
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ai_page);

        chatHistory = findViewById(R.id.chatHistory);
        userInput = findViewById(R.id.userInput);
        sendButton = findViewById(R.id.sendButton);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


        adapter = new ChatAdapter(chatMessages);  // chat message list
        chatHistory.setLayoutManager(new LinearLayoutManager(this));
        chatHistory.setAdapter(adapter);

        sendButton.setOnClickListener(v -> {
            String userMessage = userInput.getText().toString().trim();
            if (!userMessage.isEmpty()) {
                addMessageToChat(new ChatMessage(userMessage, true)); // user

                userInput.setText("");

                DeepSeekApiClient.sendMessage(userMessage, new DeepSeekApiClient.DeepSeekCallback() {
                    @Override
                    public void onResponse(String response) {
                        runOnUiThread(() -> addMessageToChat(new ChatMessage(response, false))); // bot
                    }

                    @Override
                    public void onFailure(String error) {
                        runOnUiThread(() -> addMessageToChat(new ChatMessage("Error: " + error, false)));
                    }
                });
            }
        });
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

    private void addMessageToChat(ChatMessage message) {
        chatMessages.add(message);
        adapter.notifyItemInserted(chatMessages.size() - 1);
        chatHistory.scrollToPosition(chatMessages.size() - 1);
    }



}
