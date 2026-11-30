package com.opexgram;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;

import java.util.Iterator;
import java.util.Map;

/**
 * Full centralized configuration manager for all 6 OpexGram categories
 * (General, Appearance, Chats, Media, AI, Other) with complete JSON backup & restore.
 */
public final class OpexgramConfig {

    private static final String PREFS_NAME = "opexgram_config";

    // General
    public static final String KEY_SHOW_ACCOUNT_AGE = "show_account_age";
    public static final String KEY_SHOW_USER_ID = "show_user_id";
    public static final String KEY_HIDE_STORIES = "hide_stories";
    public static final String KEY_HIDE_GIFT_BUTTON = "hide_gift_button";
    public static final String KEY_HEADER_TITLE_STYLE = "header_title_style"; // 0=Opexgram, 1=FirstName, 2=@Username, 3=Chats, 4=TelegramLogo
    public static final String KEY_AVATAR_SHAPE_KIND = "avatar_shape_kind";   // 0=Circle, 1=Squircle, 2=Rounded, 3=Sharp
    public static final String KEY_HAPTICS = "custom_haptics";
    public static final String KEY_HAPTICS_CONTROLS = "haptics_controls";
    public static final String KEY_HAPTICS_INPUT = "haptics_input";
    public static final String KEY_HAPTICS_MESSAGES = "haptics_messages";
    public static final String KEY_HAPTICS_NAVIGATION = "haptics_navigation";
    public static final String KEY_BOT_TOKEN_LOGIN = "bot_token_login";

    // Appearance (MD3, Monet, Shapes, Glass, Navigation, Folders)
    public static final String KEY_MONET_THEME = "monet_theme";
    public static final String KEY_MD3_APPBAR = "md3_appbar";
    public static final String KEY_MD3_CONTAINERS = "md3_containers";
    public static final String KEY_MD3_CONTROLS = "md3_controls";
    public static final String KEY_MD3_CHATLIST = "md3_chatlist";
    public static final String KEY_MD3_PROFILE_TABS = "md3_profile_tabs";
    public static final String KEY_MD3_SEARCH = "md3_search";
    public static final String KEY_PREDICTIVE_BACK = "predictive_back";
    public static final String KEY_AVATAR_SHAPE = "avatar_shape";
    public static final String KEY_AVATAR_SHAPE_EVERYWHERE = "avatar_shape_everywhere";
    public static final String KEY_UI_ROUNDING = "ui_rounding";
    public static final String KEY_BUBBLE_TAILS = "bubble_tails";
    public static final String KEY_POPUP_GLASS = "popup_glass";
    public static final String KEY_GLASS_MESSAGES = "glass_messages";
    public static final String KEY_GLASS_ALPHA = "glass_alpha";
    public static final String KEY_GLASS_BORDER = "glass_border";
    public static final String KEY_CHAT_EDGE_BLUR = "chat_edge_blur";
    public static final String KEY_SHADERS_FX = "shaders_fx";
    public static final String KEY_CENTERED_TITLE = "centered_title";
    public static final String KEY_HEADER_HOLIDAYS = "header_holidays";
    public static final String KEY_HIDE_ALL_CHATS_FOLDER = "hide_all_chats_folder";
    public static final String KEY_REMEMBER_LAST_FOLDER = "remember_last_folder";
    public static final String KEY_FOLDER_COUNTERS = "folder_counters";
    public static final String KEY_FOLDER_SWIPE = "folder_swipe";
    public static final String KEY_TEXT_ANIMATION = "text_animation";
    public static final String KEY_SLIDER_STYLE = "slider_style"; // 0=Telegram, 1=MD3, 2=Compact
    public static final String KEY_ICON_COLOR_MODE = "icon_color_mode"; // 0=Default, 1=Monet, 2=Accent

    // Chats (Focus, Quotes, Reactions, Swipe, Export)
    public static final String KEY_MESSAGE_FOCUS_BLUR = "message_focus_blur";
    public static final String KEY_MESSAGE_FOCUS_STYLE = "message_focus_style"; // 0=Capsule, 1=List, 2=Tiles
    public static final String KEY_QUOTE_ANONYMITY = "quote_anonymity";
    public static final String KEY_QUOTE_HIDE_AVATARS = "quote_hide_avatars";
    public static final String KEY_QUOTE_HIDE_NAMES = "quote_hide_names";
    public static final String KEY_QUICK_REACTIONS = "quick_reactions";
    public static final String KEY_BIG_REACTIONS = "big_reactions";
    public static final String KEY_SWIPE_SAVE = "swipe_save";
    public static final String KEY_SWIPE_COMPACT = "swipe_compact";

    // Media & Camera
    public static final String KEY_DISABLE_AUTOPLAY = "disable_autoplay";
    public static final String KEY_CAMERA_ENHANCEMENTS = "camera_enhancements";
    public static final String KEY_CAMERA_DUAL = "camera_dual";
    public static final String KEY_CAMERA_EIS = "camera_eis";
    public static final String KEY_LYRICS_ENABLED = "lyrics_enabled";
    public static final String KEY_LYRICS_MINI_PLAYER = "lyrics_mini_player";
    public static final String KEY_MATERIAL_MEDIA_LOADER = "material_media_loader";

    // OpexGram AI & Voice
    public static final String KEY_AI_ENABLED = "ai_enabled";
    public static final String KEY_AI_PROVIDER = "ai_provider"; // 0=OpenAI, 1=Gemini, 2=OpenRouter, 3=Custom
    public static final String KEY_AI_ENDPOINT = "ai_endpoint";
    public static final String KEY_AI_API_KEY = "ai_api_key";
    public static final String KEY_AI_MODEL = "ai_model";
    public static final String KEY_AI_ASK = "ai_ask";
    public static final String KEY_AI_SUMMARY = "ai_summary";
    public static final String KEY_AI_FACTCHECK = "ai_factcheck";
    public static final String KEY_AI_WEBSEARCH = "ai_websearch";
    public static final String KEY_AI_IMAGE = "ai_image";
    public static final String KEY_AI_GLOW_FX = "ai_glow_fx";
    public static final String KEY_AI_GLOW_STYLE = "ai_glow_style"; // 0=Ring, 1=Aurora, 2=Comet
    public static final String KEY_ASR_LOCAL = "asr_local";
    public static final String KEY_AI_INCOMING_TRANSCRIPT = "ai_incoming_transcript";

    public static final String DEFAULT_AI_ENDPOINT = "https://api.openai.com/v1/chat/completions";
    public static final String DEFAULT_AI_MODEL = "gpt-4o-mini";

    private static SharedPreferences prefs;
    private static volatile boolean loaded = false;

    // Hot-path cached fields read by Telegram hooks
    public static boolean showAccountAge = true;
    public static boolean hideStories = false;
    public static boolean disableAutoplay = false;
    public static boolean customHaptics = true;
    public static boolean monetTheme = false;
    public static boolean avatarShape = true;
    public static boolean uiRounding = true;
    public static boolean shadersFx = true;
    public static boolean swipeSave = true;
    public static boolean aiEnabled = true;
    public static String aiEndpoint = DEFAULT_AI_ENDPOINT;
    public static String aiApiKey = "";
    public static String aiModel = DEFAULT_AI_MODEL;
    public static boolean asrLocal = true;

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
        showAccountAge = p.getBoolean(KEY_SHOW_ACCOUNT_AGE, true);
        hideStories = p.getBoolean(KEY_HIDE_STORIES, false);
        disableAutoplay = p.getBoolean(KEY_DISABLE_AUTOPLAY, false);
        customHaptics = p.getBoolean(KEY_HAPTICS, true);
        monetTheme = p.getBoolean(KEY_MONET_THEME, false);
        avatarShape = p.getBoolean(KEY_AVATAR_SHAPE, true);
        uiRounding = p.getBoolean(KEY_UI_ROUNDING, true);
        shadersFx = p.getBoolean(KEY_SHADERS_FX, true);
        swipeSave = p.getBoolean(KEY_SWIPE_SAVE, true);
        aiEnabled = p.getBoolean(KEY_AI_ENABLED, true);
        aiEndpoint = p.getString(KEY_AI_ENDPOINT, DEFAULT_AI_ENDPOINT);
        aiApiKey = p.getString(KEY_AI_API_KEY, "");
        aiModel = p.getString(KEY_AI_MODEL, DEFAULT_AI_MODEL);
        asrLocal = p.getBoolean(KEY_ASR_LOCAL, true);
        loaded = true;
    }

    public static boolean getBool(String key, boolean defVal) {
        ensureLoaded();
        SharedPreferences p = getPrefs();
        return p != null ? p.getBoolean(key, defVal) : defVal;
    }

    public static void setBool(String key, boolean value) {
        ensureLoaded();
        switch (key) {
            case KEY_SHOW_ACCOUNT_AGE: showAccountAge = value; break;
            case KEY_HIDE_STORIES: hideStories = value; break;
            case KEY_DISABLE_AUTOPLAY: disableAutoplay = value; break;
            case KEY_HAPTICS: customHaptics = value; break;
            case KEY_MONET_THEME: monetTheme = value; break;
            case KEY_AVATAR_SHAPE: avatarShape = value; break;
            case KEY_UI_ROUNDING: uiRounding = value; break;
            case KEY_SHADERS_FX: shadersFx = value; break;
            case KEY_SWIPE_SAVE: swipeSave = value; break;
            case KEY_AI_ENABLED: aiEnabled = value; break;
            case KEY_ASR_LOCAL: asrLocal = value; break;
            default: break;
        }
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static int getInt(String key, int defVal) {
        ensureLoaded();
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(key, defVal) : defVal;
    }

    public static void setInt(String key, int value) {
        ensureLoaded();
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(key, value).apply();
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

    public static void applyAiProviderPreset(int providerIndex) {
        setInt(KEY_AI_PROVIDER, providerIndex);
        switch (providerIndex) {
            case 0: // OpenAI
                setString(KEY_AI_ENDPOINT, "https://api.openai.com/v1/chat/completions");
                setString(KEY_AI_MODEL, "gpt-4o-mini");
                break;
            case 1: // Gemini OpenAI-compatible endpoint
                setString(KEY_AI_ENDPOINT, "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions");
                setString(KEY_AI_MODEL, "gemini-2.5-flash");
                break;
            case 2: // OpenRouter
                setString(KEY_AI_ENDPOINT, "https://openrouter.ai/api/v1/chat/completions");
                setString(KEY_AI_MODEL, "openai/gpt-4o-mini");
                break;
            default: // Custom
                break;
        }
    }

    public static String exportToJson() {
        ensureLoaded();
        try {
            JSONObject obj = new JSONObject();
            obj.put("format", "opexgram-config-v2");
            SharedPreferences p = getPrefs();
            if (p != null) {
                for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
                    if (KEY_AI_API_KEY.equals(e.getKey())) continue; // never export secret API key
                    obj.put(e.getKey(), e.getValue());
                }
            }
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
            String fmt = obj.optString("format");
            if (!"opexgram-config-v1".equals(fmt) && !"opexgram-config-v2".equals(fmt)) {
                return false;
            }
            SharedPreferences p = getPrefs();
            if (p == null) return false;
            SharedPreferences.Editor ed = p.edit();
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if ("format".equals(k) || KEY_AI_API_KEY.equals(k)) continue;
                Object v = obj.get(k);
                if (v instanceof Boolean) {
                    ed.putBoolean(k, (Boolean) v);
                } else if (v instanceof Integer) {
                    ed.putInt(k, (Integer) v);
                } else if (v instanceof String) {
                    ed.putString(k, (String) v);
                }
            }
            ed.apply();
            loaded = false;
            ensureLoaded();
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
