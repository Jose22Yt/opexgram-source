package com.opexgram;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;

/**
 * Centralized configuration manager for OpexGram settings with JSON backup/restore support.
 */
public final class OpexgramConfig {

    private static final String PREFS_NAME = "opexgram_config";

    public static final String KEY_MONET_THEME = "monet_theme";
    public static final String KEY_AVATAR_SHAPE = "avatar_shape";
    public static final String KEY_UI_ROUNDING = "ui_rounding";
    public static final String KEY_SHADERS_FX = "shaders_fx";

    public static final String KEY_SHOW_ACCOUNT_AGE = "show_account_age";
    public static final String KEY_SWIPE_SAVE = "swipe_save";
    public static final String KEY_HIDE_STORIES = "hide_stories";
    public static final String KEY_DISABLE_AUTOPLAY = "disable_autoplay";

    public static final String KEY_AI_ENABLED = "ai_enabled";
    public static final String KEY_AI_ENDPOINT = "ai_endpoint";
    public static final String KEY_AI_API_KEY = "ai_api_key";
    public static final String KEY_AI_MODEL = "ai_model";
    public static final String KEY_ASR_LOCAL = "asr_local";
    public static final String KEY_HAPTICS = "custom_haptics";

    public static final String DEFAULT_AI_ENDPOINT = "https://api.openai.com/v1/chat/completions";
    public static final String DEFAULT_AI_MODEL = "gpt-4o-mini";

    private static SharedPreferences prefs;

    public static boolean monetTheme = false;
    public static boolean avatarShape = true;
    public static boolean uiRounding = true;
    public static boolean shadersFx = true;

    public static boolean showAccountAge = true;
    public static boolean swipeSave = true;
    public static boolean hideStories = false;
    public static boolean disableAutoplay = false;

    public static boolean aiEnabled = true;
    public static String aiEndpoint = DEFAULT_AI_ENDPOINT;
    public static String aiApiKey = "";
    public static String aiModel = DEFAULT_AI_MODEL;
    public static boolean asrLocal = true;
    public static boolean customHaptics = true;

    private static volatile boolean loaded = false;

    private OpexgramConfig() {}

    private static SharedPreferences getPrefs() {
        if (prefs == null && ApplicationLoader.applicationContext != null) {
            prefs = ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
        return prefs;
    }

    public static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        SharedPreferences p = getPrefs();
        if (p == null) {
            return;
        }
        monetTheme = p.getBoolean(KEY_MONET_THEME, false);
        avatarShape = p.getBoolean(KEY_AVATAR_SHAPE, true);
        uiRounding = p.getBoolean(KEY_UI_ROUNDING, true);
        shadersFx = p.getBoolean(KEY_SHADERS_FX, true);

        showAccountAge = p.getBoolean(KEY_SHOW_ACCOUNT_AGE, true);
        swipeSave = p.getBoolean(KEY_SWIPE_SAVE, true);
        hideStories = p.getBoolean(KEY_HIDE_STORIES, false);
        disableAutoplay = p.getBoolean(KEY_DISABLE_AUTOPLAY, false);

        aiEnabled = p.getBoolean(KEY_AI_ENABLED, true);
        aiEndpoint = p.getString(KEY_AI_ENDPOINT, DEFAULT_AI_ENDPOINT);
        aiApiKey = p.getString(KEY_AI_API_KEY, "");
        aiModel = p.getString(KEY_AI_MODEL, DEFAULT_AI_MODEL);
        asrLocal = p.getBoolean(KEY_ASR_LOCAL, true);
        customHaptics = p.getBoolean(KEY_HAPTICS, true);
        loaded = true;
    }

    public static void setBool(String key, boolean value) {
        ensureLoaded();
        switch (key) {
            case KEY_MONET_THEME: monetTheme = value; break;
            case KEY_AVATAR_SHAPE: avatarShape = value; break;
            case KEY_UI_ROUNDING: uiRounding = value; break;
            case KEY_SHADERS_FX: shadersFx = value; break;
            case KEY_SHOW_ACCOUNT_AGE: showAccountAge = value; break;
            case KEY_SWIPE_SAVE: swipeSave = value; break;
            case KEY_HIDE_STORIES: hideStories = value; break;
            case KEY_DISABLE_AUTOPLAY: disableAutoplay = value; break;
            case KEY_AI_ENABLED: aiEnabled = value; break;
            case KEY_ASR_LOCAL: asrLocal = value; break;
            case KEY_HAPTICS: customHaptics = value; break;
            default: break;
        }
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static void setString(String key, String value) {
        ensureLoaded();
        String safe = value != null ? value.trim() : "";
        switch (key) {
            case KEY_AI_ENDPOINT:
                aiEndpoint = safe.isEmpty() ? DEFAULT_AI_ENDPOINT : safe;
                safe = aiEndpoint;
                break;
            case KEY_AI_API_KEY:
                aiApiKey = safe;
                break;
            case KEY_AI_MODEL:
                aiModel = safe.isEmpty() ? DEFAULT_AI_MODEL : safe;
                safe = aiModel;
                break;
            default:
                break;
        }
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(key, safe).apply();
        }
    }

    public static String exportToJson() {
        ensureLoaded();
        try {
            JSONObject obj = new JSONObject();
            obj.put("format", "opexgram-config-v1");
            obj.put(KEY_MONET_THEME, monetTheme);
            obj.put(KEY_AVATAR_SHAPE, avatarShape);
            obj.put(KEY_UI_ROUNDING, uiRounding);
            obj.put(KEY_SHADERS_FX, shadersFx);
            obj.put(KEY_SHOW_ACCOUNT_AGE, showAccountAge);
            obj.put(KEY_SWIPE_SAVE, swipeSave);
            obj.put(KEY_HIDE_STORIES, hideStories);
            obj.put(KEY_DISABLE_AUTOPLAY, disableAutoplay);
            obj.put(KEY_AI_ENABLED, aiEnabled);
            obj.put(KEY_AI_ENDPOINT, aiEndpoint);
            obj.put(KEY_AI_MODEL, aiModel);
            obj.put(KEY_ASR_LOCAL, asrLocal);
            obj.put(KEY_HAPTICS, customHaptics);
            return obj.toString(2);
        } catch (Exception e) {
            return "{}";
        }
    }

    public static boolean importFromJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return false;
        }
        try {
            JSONObject obj = new JSONObject(rawJson);
            if (!"opexgram-config-v1".equals(obj.optString("format"))) {
                return false;
            }
            if (obj.has(KEY_MONET_THEME)) setBool(KEY_MONET_THEME, obj.getBoolean(KEY_MONET_THEME));
            if (obj.has(KEY_AVATAR_SHAPE)) setBool(KEY_AVATAR_SHAPE, obj.getBoolean(KEY_AVATAR_SHAPE));
            if (obj.has(KEY_UI_ROUNDING)) setBool(KEY_UI_ROUNDING, obj.getBoolean(KEY_UI_ROUNDING));
            if (obj.has(KEY_SHADERS_FX)) setBool(KEY_SHADERS_FX, obj.getBoolean(KEY_SHADERS_FX));
            if (obj.has(KEY_SHOW_ACCOUNT_AGE)) setBool(KEY_SHOW_ACCOUNT_AGE, obj.getBoolean(KEY_SHOW_ACCOUNT_AGE));
            if (obj.has(KEY_SWIPE_SAVE)) setBool(KEY_SWIPE_SAVE, obj.getBoolean(KEY_SWIPE_SAVE));
            if (obj.has(KEY_HIDE_STORIES)) setBool(KEY_HIDE_STORIES, obj.getBoolean(KEY_HIDE_STORIES));
            if (obj.has(KEY_DISABLE_AUTOPLAY)) setBool(KEY_DISABLE_AUTOPLAY, obj.getBoolean(KEY_DISABLE_AUTOPLAY));
            if (obj.has(KEY_AI_ENABLED)) setBool(KEY_AI_ENABLED, obj.getBoolean(KEY_AI_ENABLED));
            if (obj.has(KEY_AI_ENDPOINT)) setString(KEY_AI_ENDPOINT, obj.getString(KEY_AI_ENDPOINT));
            if (obj.has(KEY_AI_MODEL)) setString(KEY_AI_MODEL, obj.getString(KEY_AI_MODEL));
            if (obj.has(KEY_ASR_LOCAL)) setBool(KEY_ASR_LOCAL, obj.getBoolean(KEY_ASR_LOCAL));
            if (obj.has(KEY_HAPTICS)) setBool(KEY_HAPTICS, obj.getBoolean(KEY_HAPTICS));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void resetDefaults() {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().clear().apply();
        }
        loaded = false;
        ensureLoaded();
    }
}
