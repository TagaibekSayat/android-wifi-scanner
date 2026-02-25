package com.example.project;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Ai_Page extends AppCompatActivity {

    private RecyclerView chatHistory;
    private EditText userInput;
    private Button sendButton;
    private ChatAdapter adapter;
    private List<String> chatMessages;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ai_page);

        chatHistory = findViewById(R.id.chatHistory);
        userInput = findViewById(R.id.userInput);
        sendButton = findViewById(R.id.sendButton);

        chatMessages = new ArrayList<>();
        adapter = new ChatAdapter(chatMessages);
        chatHistory.setLayoutManager(new LinearLayoutManager(this));
        chatHistory.setAdapter(adapter);

        sendButton.setOnClickListener(v -> {
            String userMessage = userInput.getText().toString().trim();
            if (!userMessage.isEmpty()) {
                addMessageToChat("You: " + userMessage);
                userInput.setText("");

                DeepSeekApiClient.sendMessage(userMessage, new DeepSeekApiClient.DeepSeekCallback() {
                    @Override
                    public void onResponse(String response) {
                        runOnUiThread(() -> addMessageToChat("Sayat : " + response));
                    }

                    @Override
                    public void onFailure(String error) {
                        runOnUiThread(() -> addMessageToChat("Error: " + error));
                    }
                });
            }
        });
    }

    private void addMessageToChat(String message) {
        chatMessages.add(message);
        adapter.notifyItemInserted(chatMessages.size() - 1);
        chatHistory.scrollToPosition(chatMessages.size() - 1);
    }


}
