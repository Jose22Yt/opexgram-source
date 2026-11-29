package com.opexgram.ai;

import android.text.TextUtils;

import com.opexgram.OpexgramConfig;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Lightweight OpenAI-compatible HTTP client for OpexGram AI features
 * (Ask, Summarize, Fact-Check, Image Analysis, Connection Test).
 */
public final class OpexgramAiClient {

    public interface AiCallback {
        void onResult(String response, String error);
    }

    private OpexgramAiClient() {}

    public static void ask(String question, AiCallback callback) {
        sendChatRequest("You are OpexGram AI, a concise and helpful assistant.", question, callback);
    }

    public static void summarize(String conversationText, AiCallback callback) {
        sendChatRequest(
                "Summarize the following Telegram messages clearly and concisely in the same language as the messages.",
                conversationText,
                callback
        );
    }

    public static void factCheck(String claimText, AiCallback callback) {
        sendChatRequest(
                "Fact-check the following message neutrally and concisely. State confidence level and key points.",
                claimText,
                callback
        );
    }

    public static void testConnection(AiCallback callback) {
        sendChatRequest("Reply with a single short word: OK.", "ping", callback);
    }

    public static void sendChatRequest(String systemPrompt, String userMessage, AiCallback callback) {
        OpexgramConfig.ensureLoaded();
        if (!OpexgramConfig.aiEnabled) {
            postResult(callback, null, "OpexGram AI is disabled in settings.");
            return;
        }
        final String endpoint = OpexgramConfig.aiEndpoint;
        final String apiKey = OpexgramConfig.aiApiKey;
        final String model = OpexgramConfig.aiModel;

        if (TextUtils.isEmpty(apiKey)) {
            postResult(callback, null, "Missing API Key. Set it in OpexGram AI Settings.");
            return;
        }

        Utilities.globalQueue.postRunnable(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(45000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                conn.setRequestProperty("Authorization", "Bearer " + apiKey);

                JSONObject payload = new JSONObject();
                payload.put("model", model);
                JSONArray messages = new JSONArray();
                messages.put(new JSONObject().put("role", "system").put("content", systemPrompt));
                messages.put(new JSONObject().put("role", "user").put("content", userMessage));
                payload.put("messages", messages);

                byte[] body = payload.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body);
                }

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                String raw = readAll(is);

                if (code < 200 || code >= 300) {
                    postResult(callback, null, "HTTP " + code + ": " + raw);
                    return;
                }

                JSONObject resp = new JSONObject(raw);
                JSONArray choices = resp.optJSONArray("choices");
                if (choices != null && choices.length() > 0) {
                    JSONObject msg = choices.getJSONObject(0).optJSONObject("message");
                    String content = msg != null ? msg.optString("content", "") : "";
                    postResult(callback, content.trim(), null);
                } else {
                    postResult(callback, null, "Empty AI response");
                }
            } catch (Exception e) {
                postResult(callback, null, e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static void postResult(AiCallback callback, String response, String error) {
        if (callback != null) {
            AndroidUtilities.runOnUIThread(() -> callback.onResult(response, error));
        }
    }
}
