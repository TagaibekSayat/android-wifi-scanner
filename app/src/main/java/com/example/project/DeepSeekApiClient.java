package com.example.project;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class DeepSeekApiClient {
    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String API_KEY = "sk-08ad3bd3efc942c4832fc7cf5c329548";

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build();


    public interface DeepSeekCallback {
        void onResponse(String response);
        void onFailure(String error);
    }

    public static void sendMessage(String message, DeepSeekCallback callback) {
        JsonObject requestBodyJson = new JsonObject();
        requestBodyJson.addProperty("model", "deepseek-chat");
        requestBodyJson.addProperty("max_tokens", 150);


        JsonArray messagesArray = new JsonArray();
        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content", "Give the answer.");
        messagesArray.add(systemMessage);

        JsonObject userMessageObject = new JsonObject();
        userMessageObject.addProperty("role", "user");
        userMessageObject.addProperty("content", message);
        messagesArray.add(userMessageObject);

        requestBodyJson.add("messages", messagesArray);

        RequestBody body = RequestBody.create(
                requestBodyJson.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                new Handler(Looper.getMainLooper()).post(() -> callback.onFailure("Error: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.e("DeepSeekAPI", "Server response: " + responseBody);

                if (!response.isSuccessful()) {
                    new Handler(Looper.getMainLooper()).post(() -> callback.onFailure("Error: " + response.message()));
                    return;
                }

                try {
                    JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                    JsonArray choices = jsonResponse.getAsJsonArray("choices");

                    if (choices != null && choices.size() > 0) {
                        String reply = choices.get(0).getAsJsonObject()
                                .getAsJsonObject("message")
                                .get("content").getAsString();

                        new Handler(Looper.getMainLooper()).post(() -> callback.onResponse(reply));
                    } else {
                        new Handler(Looper.getMainLooper()).post(() -> callback.onFailure("Error: empty response from the server"));
                    }
                } catch (Exception e) {
                    new Handler(Looper.getMainLooper()).post(() -> callback.onFailure("Error: Invalid response format"));
                }
            }
        });
    }
}

