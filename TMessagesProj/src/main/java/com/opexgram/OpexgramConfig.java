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
    public static final String KEY_ASR_LOCAL = "asr_local";
    public static final String KEY_HAPTICS = "custom_haptics";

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
            obj.put(KEY_ASR_LOCAL, asrLocal);
            obj.put(KEY_HAPTICS, customHaptics);
            return obj.toString(2);
        } catch (Exception e) {
            return "{}";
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
