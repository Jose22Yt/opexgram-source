package com.opexgram.core;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Environment;
import android.os.IBinder;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.Utilities;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Background service and HTML exporter using assets/chatexport/ templates.
 */
public class ChatExportService extends Service {

    public static class ExportMessage {
        public final String sender;
        public final String timestamp;
        public final String text;

        public ExportMessage(String sender, String timestamp, String text) {
            this.sender = sender;
            this.timestamp = timestamp;
            this.text = text;
        }
    }

    public interface ExportCallback {
        void onComplete(File outputHtml, Exception error);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    /**
     * Exports a list of messages to a self-contained HTML folder using assets/chatexport/.
     */
    public static void exportChatAsync(String chatTitle, List<ExportMessage> messages, ExportCallback callback) {
        Utilities.globalQueue.postRunnable(() -> {
            try {
                File outHtml = exportChatSync(chatTitle, messages);
                if (callback != null) {
                    callback.onComplete(outHtml, null);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onComplete(null, e);
                }
            }
        });
    }

    private static File exportChatSync(String chatTitle, List<ExportMessage> messages) throws Exception {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            throw new IllegalStateException("Application context unavailable");
        }
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String safeTitle = (chatTitle == null ? "chat" : chatTitle).replaceAll("[^a-zA-Z0-9._-]", "_");
        File baseDir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (baseDir == null) {
            baseDir = ctx.getFilesDir();
        }
        File exportDir = new File(baseDir, "OpexGram/exports/" + safeTitle + "_" + stamp);
        File cssDir = new File(exportDir, "css");
        File jsDir = new File(exportDir, "js");
        cssDir.mkdirs();
        jsDir.mkdirs();

        copyAsset(ctx, "chatexport/css/style.css", new File(cssDir, "style.css"));
        copyAsset(ctx, "chatexport/js/script.js", new File(jsDir, "script.js"));

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\">");
        html.append("<title>").append(escapeHtml(chatTitle)).append(" - OpexGram Export</title>");
        html.append("<link rel=\"stylesheet\" href=\"css/style.css\">");
        html.append("</head><body><div class=\"page_wrap\">");
        html.append("<div class=\"page_header\"><div class=\"content\"><div class=\"text bold\">")
            .append(escapeHtml(chatTitle))
            .append("</div></div></div>");
        html.append("<div class=\"page_body chat_page\"><div class=\"history\">");

        if (messages != null) {
            for (ExportMessage m : messages) {
                html.append("<div class=\"message default clearfix\"><div class=\"body\">");
                html.append("<div class=\"pull_right date details\">").append(escapeHtml(m.timestamp)).append("</div>");
                html.append("<div class=\"from_name\">").append(escapeHtml(m.sender)).append("</div>");
                html.append("<div class=\"text\">").append(escapeHtml(m.text)).append("</div>");
                html.append("</div></div>");
            }
        }

        html.append("</div></div></div><script src=\"js/script.js\"></script></body></html>");

        File outHtml = new File(exportDir, "messages.html");
        try (FileOutputStream fos = new FileOutputStream(outHtml)) {
            fos.write(html.toString().getBytes(StandardCharsets.UTF_8));
        }
        return outHtml;
    }

    private static void copyAsset(Context ctx, String assetPath, File dest) {
        try (InputStream is = ctx.getAssets().open(assetPath);
             FileOutputStream fos = new FileOutputStream(dest)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) {
                fos.write(buf, 0, n);
            }
        } catch (Exception ignored) {
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("\n", "<br>");
    }
}
