package com.example.project;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.*;

public class ChatApiHelper {

    private static final String TAG = "ChatApiHelper";
    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String API_KEY = "sk-08ad3bd3efc942c4832fc7cf5c329548"; // ← API deepseak

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build();

    public interface ResponseCallback {
        void onResponse(String response);
        void onError(String error);
    }

    public static void askAI(String userInput, ResponseCallback callback) {
        JsonObject requestJson = new JsonObject();
        requestJson.addProperty("model", "deepseek-chat");
        requestJson.addProperty("max_tokens", 120);

        JsonArray messages = new JsonArray();

        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", userInput);

        messages.add(userMessage);
        requestJson.add("messages", messages);

        RequestBody body = RequestBody.create(
                requestJson.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Connection error: " + e.getMessage());
                new Handler(Looper.getMainLooper()).post(() -> callback.onError("Network error: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "Response received: " + responseBody);

                if (!response.isSuccessful()) {
                    new Handler(Looper.getMainLooper()).post(() ->
                            callback.onError("Server error: " + response.code()));
                    return;
                }

                try {
                    JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
                    JsonArray choices = json.getAsJsonArray("choices");

                    if (choices != null && choices.size() > 0) {
                        String reply = choices.get(0).getAsJsonObject()
                                .getAsJsonObject("message")
                                .get("content").getAsString();

                        new Handler(Looper.getMainLooper()).post(() -> callback.onResponse(reply.trim()));
                    } else {
                        new Handler(Looper.getMainLooper()).post(() ->
                                callback.onError("AI did not respond"));
                    }

                } catch (Exception e) {
                    Log.e(TAG, "JSON қатесі: " + e.getMessage());
                    new Handler(Looper.getMainLooper()).post(() ->
                            callback.onError("Invalid response format"));
                }
            }
        });
    }
}

