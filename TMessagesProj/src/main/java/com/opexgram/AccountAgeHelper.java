package com.opexgram;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.DateFormatSymbols;
import java.util.Locale;

/**
 * Estimates Telegram account registration date using assets/opexgram/account_age_table.json.
 */
public final class AccountAgeHelper {

    private static int startYear = 2013;
    private static int startMonth = 8;
    private static long[] bounds;
    private static volatile boolean initialized = false;

    private AccountAgeHelper() {}

    private static synchronized void ensureLoaded() {
        if (initialized) {
            return;
        }
        initialized = true;
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return;
        }
        try (InputStream is = ctx.getAssets().open("opexgram/account_age_table.json")) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            JSONObject json = new JSONObject(new String(baos.toByteArray(), StandardCharsets.UTF_8));
            startYear = json.optInt("start_year", 2013);
            startMonth = json.optInt("start_month", 8);
            JSONArray arr = json.optJSONArray("bounds");
            if (arr != null && arr.length() > 0) {
                bounds = new long[arr.length()];
                for (int i = 0; i < arr.length(); i++) {
                    bounds[i] = arr.optLong(i, 0L);
                }
            }
        } catch (Exception ignored) {
            bounds = null;
        }
    }

    /**
     * Returns an estimated registration string like "~Oct 2019", or null if unavailable.
     */
    public static String estimateRegistrationDate(long userId) {
        if (userId <= 0) {
            return null;
        }
        ensureLoaded();
        if (bounds == null || bounds.length == 0) {
            return null;
        }

        int monthOffset = bounds.length - 1;
        for (int i = 0; i < bounds.length; i++) {
            if (bounds[i] > 0 && userId <= bounds[i]) {
                monthOffset = i;
                break;
            }
        }

        int totalMonths = (startYear * 12 + (startMonth - 1)) + monthOffset;
        int year = totalMonths / 12;
        int monthIndex = totalMonths % 12; // 0-11

        String[] months = new DateFormatSymbols(Locale.getDefault()).getShortMonths();
        String monthName = (monthIndex >= 0 && monthIndex < months.length) ? months[monthIndex] : String.valueOf(monthIndex + 1);
        return "~" + monthName + " " + year;
    }
}
