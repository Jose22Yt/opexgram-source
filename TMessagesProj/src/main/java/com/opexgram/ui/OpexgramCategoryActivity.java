package com.opexgram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;

import com.opexgram.OpexgramConfig;
import com.opexgram.OpexgramHaptics;
import com.opexgram.OpexgramThemeHelper;
import com.opexgram.ai.OpexgramAiClient;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * Full 6-category OpexGram customization screens matching the original j1.java hierarchy.
 */
public class OpexgramCategoryActivity extends UniversalFragment {

    public static final int CATEGORY_APPEARANCE = 1;
    public static final int CATEGORY_CHATS = 3;
    public static final int CATEGORY_MEDIA = 4;
    public static final int CATEGORY_GENERAL = 5;
    public static final int CATEGORY_AI = 6;
    public static final int CATEGORY_OTHER = 7;

    private final int category;

    // General IDs
    private static final int ID_SHOW_ACCOUNT_AGE = 101;
    private static final int ID_HIDE_STORIES = 102;
    private static final int ID_BOT_TOKEN_LOGIN = 103;
    private static final int ID_HAPTICS = 104;
    private static final int ID_HAPTICS_CONTROLS = 105;
    private static final int ID_HAPTICS_INPUT = 106;
    private static final int ID_HAPTICS_MESSAGES = 107;
    private static final int ID_HAPTICS_NAV = 108;

    // Appearance IDs
    private static final int ID_MONET_THEME = 201;
    private static final int ID_MONET_DARK = 202;
    private static final int ID_MONET_LIGHT = 203;
    private static final int ID_MONET_BLACK = 204;
    private static final int ID_MD3_APPBAR = 205;
    private static final int ID_MD3_CONTAINERS = 206;
    private static final int ID_MD3_CONTROLS = 207;
    private static final int ID_MD3_CHATLIST = 208;
    private static final int ID_MD3_PROFILE_TABS = 209;
    private static final int ID_MD3_SEARCH = 210;
    private static final int ID_PREDICTIVE_BACK = 211;
    private static final int ID_AVATAR_SHAPE = 212;
    private static final int ID_AVATAR_EVERYWHERE = 213;
    private static final int ID_UI_ROUNDING = 214;
    private static final int ID_BUBBLE_TAILS = 215;
    private static final int ID_POPUP_GLASS = 216;
    private static final int ID_GLASS_MESSAGES = 217;
    private static final int ID_CHAT_EDGE_BLUR = 218;
    private static final int ID_SHADERS_FX = 219;
    private static final int ID_TEXT_ANIMATION = 220;
    private static final int ID_SLIDER_STYLE = 221;
    private static final int ID_ICON_COLOR_MODE = 222;
    private static final int ID_CENTERED_TITLE = 223;
    private static final int ID_HEADER_HOLIDAYS = 224;
    private static final int ID_FOLDER_COUNTERS = 225;
    private static final int ID_HIDE_ALL_CHATS = 226;
    private static final int ID_REMEMBER_FOLDER = 227;
    private static final int ID_FOLDER_SWIPE = 228;

    // Chats IDs
    private static final int ID_FOCUS_BLUR = 301;
    private static final int ID_FOCUS_STYLE = 302;
    private static final int ID_QUOTE_ANON = 303;
    private static final int ID_QUOTE_HIDE_AVATARS = 304;
    private static final int ID_QUOTE_HIDE_NAMES = 305;
    private static final int ID_QUICK_REACTIONS = 306;
    private static final int ID_BIG_REACTIONS = 307;
    private static final int ID_SWIPE_SAVE = 308;
    private static final int ID_SWIPE_COMPACT = 309;

    // Media & Camera IDs
    private static final int ID_DISABLE_AUTOPLAY = 401;
    private static final int ID_CAMERA_ENHANCEMENTS = 402;
    private static final int ID_CAMERA_DUAL = 403;
    private static final int ID_CAMERA_EIS = 404;
    private static final int ID_LYRICS_ENABLED = 405;
    private static final int ID_LYRICS_MINI = 406;
    private static final int ID_MATERIAL_MEDIA_LOADER = 407;

    // AI IDs
    private static final int ID_AI_ENABLED = 501;
    private static final int ID_AI_PROVIDER = 502;
    private static final int ID_AI_ENDPOINT = 503;
    private static final int ID_AI_API_KEY = 504;
    private static final int ID_AI_MODEL = 505;
    private static final int ID_AI_TEST = 506;
    private static final int ID_AI_ASK = 507;
    private static final int ID_AI_SUMMARY = 508;
    private static final int ID_AI_FACTCHECK = 509;
    private static final int ID_AI_WEBSEARCH = 510;
    private static final int ID_AI_IMAGE = 511;
    private static final int ID_ASR_LOCAL = 512;
    private static final int ID_AI_INCOMING_TRANSCRIPT = 513;
    private static final int ID_AI_GLOW_FX = 514;
    private static final int ID_AI_GLOW_STYLE = 515;

    // Other & Backup IDs
    private static final int ID_BACKUP_COPY = 601;
    private static final int ID_BACKUP_RESTORE = 602;
    private static final int ID_RESET_ALL = 603;

    public OpexgramCategoryActivity(int category) {
        this.category = category;
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        OpexgramConfig.ensureLoaded();
        setHasOwnBackground(true);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return fragmentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        switch (category) {
            case CATEGORY_GENERAL: return getString(R.string.OpexgramCategoryGeneral);
            case CATEGORY_APPEARANCE: return getString(R.string.OpexgramCategoryAppearance);
            case CATEGORY_CHATS: return getString(R.string.OpexgramCategoryChats);
            case CATEGORY_MEDIA: return getString(R.string.OpexgramCategoryMedia);
            case CATEGORY_AI: return getString(R.string.OpexgramCategoryAi);
            default: return getString(R.string.OpexgramOther);
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        OpexgramConfig.ensureLoaded();
        switch (category) {
            case CATEGORY_GENERAL:
                fillGeneral(items);
                break;
            case CATEGORY_APPEARANCE:
                fillAppearance(items);
                break;
            case CATEGORY_CHATS:
                fillChats(items);
                break;
            case CATEGORY_MEDIA:
                fillMedia(items);
                break;
            case CATEGORY_AI:
                fillAi(items);
                break;
            case CATEGORY_OTHER:
            default:
                fillOther(items);
                break;
        }
    }

    private void fillGeneral(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.OpexgramGeneralHeader)));
        items.add(UItem.asCheck(ID_SHOW_ACCOUNT_AGE, getString(R.string.OpexgramShowAccountAge)).setChecked(OpexgramConfig.showAccountAge));
        items.add(UItem.asCheck(ID_HIDE_STORIES, getString(R.string.OpexgramHideStories)).setChecked(OpexgramConfig.hideStories));
        items.add(UItem.asCheck(ID_BOT_TOKEN_LOGIN, getString(R.string.OpexgramBotTokenLogin)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_BOT_TOKEN_LOGIN, false)));
        items.add(UItem.asShadow(getString(R.string.OpexgramShowAccountAgeInfo)));

        items.add(UItem.asHeader(getString(R.string.OpexgramHapticsHeader)));
        items.add(UItem.asCheck(ID_HAPTICS, getString(R.string.OpexgramHaptics)).setChecked(OpexgramConfig.customHaptics));
        items.add(UItem.asCheck(ID_HAPTICS_CONTROLS, getString(R.string.OpexgramHapticsControls)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HAPTICS_CONTROLS, true)));
        items.add(UItem.asCheck(ID_HAPTICS_INPUT, getString(R.string.OpexgramHapticsInput)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HAPTICS_INPUT, true)));
        items.add(UItem.asCheck(ID_HAPTICS_MESSAGES, getString(R.string.OpexgramHapticsMessages)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HAPTICS_MESSAGES, true)));
        items.add(UItem.asCheck(ID_HAPTICS_NAV, getString(R.string.OpexgramHapticsNavigation)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HAPTICS_NAVIGATION, true)));
        items.add(UItem.asShadow(getString(R.string.OpexgramHapticsInfo)));
    }

    private void fillAppearance(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.OpexgramAppearanceHeader)));
        items.add(UItem.asCheck(ID_MONET_THEME, getString(R.string.OpexgramMonetTheme)).setChecked(OpexgramConfig.monetTheme));
        items.add(UItem.asButton(ID_MONET_DARK, getString(R.string.OpexgramMonetApplyDark)));
        items.add(UItem.asButton(ID_MONET_LIGHT, getString(R.string.OpexgramMonetApplyLight)));
        items.add(UItem.asButton(ID_MONET_BLACK, getString(R.string.OpexgramMonetApplyBlack)));
        items.add(UItem.asCheck(ID_MD3_APPBAR, getString(R.string.OpexgramMd3AppBar)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_MD3_APPBAR, true)));
        items.add(UItem.asCheck(ID_MD3_CONTAINERS, getString(R.string.OpexgramMd3Containers)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_MD3_CONTAINERS, true)));
        items.add(UItem.asCheck(ID_MD3_CONTROLS, getString(R.string.OpexgramMd3Controls)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_MD3_CONTROLS, true)));
        items.add(UItem.asCheck(ID_MD3_CHATLIST, getString(R.string.OpexgramMd3ChatList)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_MD3_CHATLIST, true)));
        items.add(UItem.asCheck(ID_MD3_PROFILE_TABS, getString(R.string.OpexgramMd3ProfileTabs)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_MD3_PROFILE_TABS, true)));
        items.add(UItem.asCheck(ID_MD3_SEARCH, getString(R.string.OpexgramMd3Search)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_MD3_SEARCH, true)));
        items.add(UItem.asCheck(ID_PREDICTIVE_BACK, getString(R.string.OpexgramPredictiveBack)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_PREDICTIVE_BACK, true)));
        items.add(UItem.asShadow(getString(R.string.OpexgramMonetThemeInfo)));

        String[] sliderStyles = {"Telegram", "Material 3", "Compact"};
        int sIdx = Math.max(0, Math.min(2, OpexgramConfig.getInt(OpexgramConfig.KEY_SLIDER_STYLE, 1)));
        String[] iconModes = {"Default", "Monet", "Accent"};
        int iIdx = Math.max(0, Math.min(2, OpexgramConfig.getInt(OpexgramConfig.KEY_ICON_COLOR_MODE, 0)));

        items.add(UItem.asHeader(getString(R.string.OpexgramShapeHeader)));
        items.add(UItem.asCheck(ID_AVATAR_SHAPE, getString(R.string.OpexgramAvatarShape)).setChecked(OpexgramConfig.avatarShape));
        items.add(UItem.asCheck(ID_AVATAR_EVERYWHERE, getString(R.string.OpexgramAvatarShapeEverywhere)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AVATAR_SHAPE_EVERYWHERE, true)));
        items.add(UItem.asCheck(ID_UI_ROUNDING, getString(R.string.OpexgramUiRounding)).setChecked(OpexgramConfig.uiRounding));
        items.add(UItem.asCheck(ID_BUBBLE_TAILS, getString(R.string.OpexgramBubbleTails)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_BUBBLE_TAILS, true)));
        items.add(UItem.asCheck(ID_POPUP_GLASS, getString(R.string.OpexgramPopupGlass)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_POPUP_GLASS, true)));
        items.add(UItem.asCheck(ID_GLASS_MESSAGES, getString(R.string.OpexgramGlassMessages)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_GLASS_MESSAGES, false)));
        items.add(UItem.asCheck(ID_CHAT_EDGE_BLUR, getString(R.string.OpexgramChatEdgeBlur)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_CHAT_EDGE_BLUR, false)));
        items.add(UItem.asCheck(ID_SHADERS_FX, getString(R.string.OpexgramShadersFx)).setChecked(OpexgramConfig.shadersFx));
        items.add(UItem.asCheck(ID_TEXT_ANIMATION, getString(R.string.OpexgramTextAnimation)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_TEXT_ANIMATION, true)));
        items.add(UItem.asButton(ID_SLIDER_STYLE, getString(R.string.OpexgramSliderStyle), sliderStyles[sIdx]));
        items.add(UItem.asButton(ID_ICON_COLOR_MODE, getString(R.string.OpexgramIconColorMode), iconModes[iIdx]));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(getString(R.string.OpexgramScreensHeader)));
        items.add(UItem.asCheck(ID_CENTERED_TITLE, getString(R.string.OpexgramCenteredTitle)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_CENTERED_TITLE, false)));
        items.add(UItem.asCheck(ID_HEADER_HOLIDAYS, getString(R.string.OpexgramHeaderHolidays)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HEADER_HOLIDAYS, true)));
        items.add(UItem.asCheck(ID_FOLDER_COUNTERS, getString(R.string.OpexgramFolderCounters)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_FOLDER_COUNTERS, true)));
        items.add(UItem.asCheck(ID_HIDE_ALL_CHATS, getString(R.string.OpexgramHideAllChatsFolder)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HIDE_ALL_CHATS_FOLDER, false)));
        items.add(UItem.asCheck(ID_REMEMBER_FOLDER, getString(R.string.OpexgramRememberLastFolder)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_REMEMBER_LAST_FOLDER, true)));
        items.add(UItem.asCheck(ID_FOLDER_SWIPE, getString(R.string.OpexgramFolderSwipe)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_FOLDER_SWIPE, true)));
        items.add(UItem.asShadow(null));
    }

    private void fillChats(ArrayList<UItem> items) {
        String[] focusStyles = {"Capsule", "List", "Tiles"};
        int fIdx = Math.max(0, Math.min(2, OpexgramConfig.getInt(OpexgramConfig.KEY_MESSAGE_FOCUS_STYLE, 0)));

        items.add(UItem.asHeader(getString(R.string.OpexgramChatsHeader)));
        items.add(UItem.asCheck(ID_FOCUS_BLUR, getString(R.string.OpexgramMessageFocusBlur)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_MESSAGE_FOCUS_BLUR, true)));
        items.add(UItem.asButton(ID_FOCUS_STYLE, getString(R.string.OpexgramMessageFocusStyle), focusStyles[fIdx]));
        items.add(UItem.asCheck(ID_QUOTE_ANON, getString(R.string.OpexgramQuoteAnonymity)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_QUOTE_ANONYMITY, false)));
        items.add(UItem.asCheck(ID_QUOTE_HIDE_AVATARS, getString(R.string.OpexgramQuoteHideAvatars)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_QUOTE_HIDE_AVATARS, false)));
        items.add(UItem.asCheck(ID_QUOTE_HIDE_NAMES, getString(R.string.OpexgramQuoteHideNames)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_QUOTE_HIDE_NAMES, false)));
        items.add(UItem.asCheck(ID_QUICK_REACTIONS, getString(R.string.OpexgramQuickReactions)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_QUICK_REACTIONS, true)));
        items.add(UItem.asCheck(ID_BIG_REACTIONS, getString(R.string.OpexgramBigReactions)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_BIG_REACTIONS, false)));
        items.add(UItem.asCheck(ID_SWIPE_SAVE, getString(R.string.OpexgramSwipeSave)).setChecked(OpexgramConfig.swipeSave));
        items.add(UItem.asCheck(ID_SWIPE_COMPACT, getString(R.string.OpexgramSwipeCompact)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_SWIPE_COMPACT, false)));
        items.add(UItem.asShadow(null));
    }

    private void fillMedia(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.OpexgramMediaHeader)));
        items.add(UItem.asCheck(ID_DISABLE_AUTOPLAY, getString(R.string.OpexgramDisableAutoplay)).setChecked(OpexgramConfig.disableAutoplay));
        items.add(UItem.asCheck(ID_CAMERA_ENHANCEMENTS, getString(R.string.OpexgramCameraEnhancements)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_CAMERA_ENHANCEMENTS, true)));
        items.add(UItem.asCheck(ID_CAMERA_DUAL, getString(R.string.OpexgramCameraDual)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_CAMERA_DUAL, false)));
        items.add(UItem.asCheck(ID_CAMERA_EIS, getString(R.string.OpexgramCameraEis)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_CAMERA_EIS, true)));
        items.add(UItem.asCheck(ID_LYRICS_ENABLED, getString(R.string.OpexgramLyricsEnabled)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_LYRICS_ENABLED, true)));
        items.add(UItem.asCheck(ID_LYRICS_MINI, getString(R.string.OpexgramLyricsMiniPlayer)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_LYRICS_MINI_PLAYER, true)));
        items.add(UItem.asCheck(ID_MATERIAL_MEDIA_LOADER, getString(R.string.OpexgramMaterialMediaLoader)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_MATERIAL_MEDIA_LOADER, true)));
        items.add(UItem.asShadow(null));
    }

    private void fillAi(ArrayList<UItem> items) {
        String[] providers = {"OpenAI", "Gemini", "OpenRouter", "Custom"};
        int pIdx = Math.max(0, Math.min(3, OpexgramConfig.getInt(OpexgramConfig.KEY_AI_PROVIDER, 0)));
        String[] glowStyles = {"Ring", "Aurora", "Comet"};
        int gIdx = Math.max(0, Math.min(2, OpexgramConfig.getInt(OpexgramConfig.KEY_AI_GLOW_STYLE, 1)));

        items.add(UItem.asHeader(getString(R.string.OpexgramAiHeader)));
        items.add(UItem.asCheck(ID_AI_ENABLED, getString(R.string.OpexgramAiEnabled)).setChecked(OpexgramConfig.aiEnabled));
        items.add(UItem.asButton(ID_AI_PROVIDER, getString(R.string.OpexgramAiProvider), providers[pIdx]));
        items.add(UItem.asButton(ID_AI_ENDPOINT, getString(R.string.OpexgramAiEndpoint), OpexgramConfig.aiEndpoint));
        items.add(UItem.asButton(ID_AI_API_KEY, getString(R.string.OpexgramAiApiKey), OpexgramConfig.aiApiKey.isEmpty() ? "—" : "••••••••"));
        items.add(UItem.asButton(ID_AI_MODEL, getString(R.string.OpexgramAiModel), OpexgramConfig.aiModel));
        items.add(UItem.asButton(ID_AI_TEST, getString(R.string.OpexgramAiTest)));
        items.add(UItem.asShadow(getString(R.string.OpexgramAiEnabledInfo)));

        items.add(UItem.asHeader(getString(R.string.OpexgramAiFeaturesHeader)));
        items.add(UItem.asCheck(ID_AI_ASK, getString(R.string.OpexgramAiAsk)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_ASK, true)));
        items.add(UItem.asCheck(ID_AI_SUMMARY, getString(R.string.OpexgramAiSummary)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_SUMMARY, true)));
        items.add(UItem.asCheck(ID_AI_FACTCHECK, getString(R.string.OpexgramAiFactCheck)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_FACTCHECK, true)));
        items.add(UItem.asCheck(ID_AI_WEBSEARCH, getString(R.string.OpexgramAiWebSearch)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_WEBSEARCH, false)));
        items.add(UItem.asCheck(ID_AI_IMAGE, getString(R.string.OpexgramAiImage)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_IMAGE, true)));
        items.add(UItem.asCheck(ID_ASR_LOCAL, getString(R.string.OpexgramAsrLocal)).setChecked(OpexgramConfig.asrLocal));
        items.add(UItem.asCheck(ID_AI_INCOMING_TRANSCRIPT, getString(R.string.OpexgramAiIncomingTranscript)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_INCOMING_TRANSCRIPT, false)));
        items.add(UItem.asCheck(ID_AI_GLOW_FX, getString(R.string.OpexgramAiGlowFx)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_GLOW_FX, true)));
        items.add(UItem.asButton(ID_AI_GLOW_STYLE, getString(R.string.OpexgramAiGlowStyle), glowStyles[gIdx]));
        items.add(UItem.asShadow(null));
    }

    private void fillOther(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.OpexgramToolsHeader)));
        items.add(UItem.asButton(ID_BACKUP_COPY, getString(R.string.OpexgramBackupCopy)));
        items.add(UItem.asButton(ID_BACKUP_RESTORE, getString(R.string.OpexgramBackupRestore)));
        items.add(UItem.asButton(ID_RESET_ALL, getString(R.string.OpexgramResetSettings)).red());
        items.add(UItem.asShadow(getString(R.string.OpexgramCreditsInfo)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        OpexgramHaptics.perform(view, OpexgramHaptics.STYLE_LIGHT);
        switch (item.id) {
            // General
            case ID_SHOW_ACCOUNT_AGE:
                OpexgramConfig.setBool(OpexgramConfig.KEY_SHOW_ACCOUNT_AGE, !OpexgramConfig.showAccountAge);
                break;
            case ID_HIDE_STORIES:
                OpexgramConfig.setBool(OpexgramConfig.KEY_HIDE_STORIES, !OpexgramConfig.hideStories);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesEnabledUpdate);
                break;
            case ID_BOT_TOKEN_LOGIN:
                toggle(OpexgramConfig.KEY_BOT_TOKEN_LOGIN, false);
                break;
            case ID_HAPTICS:
                OpexgramConfig.setBool(OpexgramConfig.KEY_HAPTICS, !OpexgramConfig.customHaptics);
                break;
            case ID_HAPTICS_CONTROLS: toggle(OpexgramConfig.KEY_HAPTICS_CONTROLS, true); break;
            case ID_HAPTICS_INPUT: toggle(OpexgramConfig.KEY_HAPTICS_INPUT, true); break;
            case ID_HAPTICS_MESSAGES: toggle(OpexgramConfig.KEY_HAPTICS_MESSAGES, true); break;
            case ID_HAPTICS_NAV: toggle(OpexgramConfig.KEY_HAPTICS_NAVIGATION, true); break;

            // Appearance
            case ID_MONET_THEME:
                OpexgramConfig.setBool(OpexgramConfig.KEY_MONET_THEME, !OpexgramConfig.monetTheme);
                if (OpexgramConfig.monetTheme && OpexgramThemeHelper.applyAutoMonetTheme()) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramMonetApplied)).show();
                }
                break;
            case ID_MONET_DARK:
                if (OpexgramThemeHelper.applyBundledMonetTheme(OpexgramThemeHelper.MONET_DARK, "OpexGram Monet Dark")) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramMonetApplied)).show();
                }
                return;
            case ID_MONET_LIGHT:
                if (OpexgramThemeHelper.applyBundledMonetTheme(OpexgramThemeHelper.MONET_LIGHT, "OpexGram Monet Light")) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramMonetApplied)).show();
                }
                return;
            case ID_MONET_BLACK:
                if (OpexgramThemeHelper.applyBundledMonetTheme(OpexgramThemeHelper.MONET_BLACK, "OpexGram Monet Black")) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramMonetApplied)).show();
                }
                return;
            case ID_MD3_APPBAR: toggle(OpexgramConfig.KEY_MD3_APPBAR, true); break;
            case ID_MD3_CONTAINERS: toggle(OpexgramConfig.KEY_MD3_CONTAINERS, true); break;
            case ID_MD3_CONTROLS: toggle(OpexgramConfig.KEY_MD3_CONTROLS, true); break;
            case ID_MD3_CHATLIST: toggle(OpexgramConfig.KEY_MD3_CHATLIST, true); break;
            case ID_MD3_PROFILE_TABS: toggle(OpexgramConfig.KEY_MD3_PROFILE_TABS, true); break;
            case ID_MD3_SEARCH: toggle(OpexgramConfig.KEY_MD3_SEARCH, true); break;
            case ID_PREDICTIVE_BACK: toggle(OpexgramConfig.KEY_PREDICTIVE_BACK, true); break;
            case ID_AVATAR_SHAPE: OpexgramConfig.setBool(OpexgramConfig.KEY_AVATAR_SHAPE, !OpexgramConfig.avatarShape); break;
            case ID_AVATAR_EVERYWHERE: toggle(OpexgramConfig.KEY_AVATAR_SHAPE_EVERYWHERE, true); break;
            case ID_UI_ROUNDING: OpexgramConfig.setBool(OpexgramConfig.KEY_UI_ROUNDING, !OpexgramConfig.uiRounding); break;
            case ID_BUBBLE_TAILS: toggle(OpexgramConfig.KEY_BUBBLE_TAILS, true); break;
            case ID_POPUP_GLASS: toggle(OpexgramConfig.KEY_POPUP_GLASS, true); break;
            case ID_GLASS_MESSAGES: toggle(OpexgramConfig.KEY_GLASS_MESSAGES, false); break;
            case ID_CHAT_EDGE_BLUR: toggle(OpexgramConfig.KEY_CHAT_EDGE_BLUR, false); break;
            case ID_SHADERS_FX: OpexgramConfig.setBool(OpexgramConfig.KEY_SHADERS_FX, !OpexgramConfig.shadersFx); break;
            case ID_TEXT_ANIMATION: toggle(OpexgramConfig.KEY_TEXT_ANIMATION, true); break;
            case ID_SLIDER_STYLE:
                OpexgramConfig.setInt(OpexgramConfig.KEY_SLIDER_STYLE, (OpexgramConfig.getInt(OpexgramConfig.KEY_SLIDER_STYLE, 1) + 1) % 3);
                break;
            case ID_ICON_COLOR_MODE:
                OpexgramConfig.setInt(OpexgramConfig.KEY_ICON_COLOR_MODE, (OpexgramConfig.getInt(OpexgramConfig.KEY_ICON_COLOR_MODE, 0) + 1) % 3);
                break;
            case ID_CENTERED_TITLE: toggle(OpexgramConfig.KEY_CENTERED_TITLE, false); break;
            case ID_HEADER_HOLIDAYS: toggle(OpexgramConfig.KEY_HEADER_HOLIDAYS, true); break;
            case ID_FOLDER_COUNTERS: toggle(OpexgramConfig.KEY_FOLDER_COUNTERS, true); break;
            case ID_HIDE_ALL_CHATS: toggle(OpexgramConfig.KEY_HIDE_ALL_CHATS_FOLDER, false); break;
            case ID_REMEMBER_FOLDER: toggle(OpexgramConfig.KEY_REMEMBER_LAST_FOLDER, true); break;
            case ID_FOLDER_SWIPE: toggle(OpexgramConfig.KEY_FOLDER_SWIPE, true); break;

            // Chats
            case ID_FOCUS_BLUR: toggle(OpexgramConfig.KEY_MESSAGE_FOCUS_BLUR, true); break;
            case ID_FOCUS_STYLE:
                OpexgramConfig.setInt(OpexgramConfig.KEY_MESSAGE_FOCUS_STYLE, (OpexgramConfig.getInt(OpexgramConfig.KEY_MESSAGE_FOCUS_STYLE, 0) + 1) % 3);
                break;
            case ID_QUOTE_ANON: toggle(OpexgramConfig.KEY_QUOTE_ANONYMITY, false); break;
            case ID_QUOTE_HIDE_AVATARS: toggle(OpexgramConfig.KEY_QUOTE_HIDE_AVATARS, false); break;
            case ID_QUOTE_HIDE_NAMES: toggle(OpexgramConfig.KEY_QUOTE_HIDE_NAMES, false); break;
            case ID_QUICK_REACTIONS: toggle(OpexgramConfig.KEY_QUICK_REACTIONS, true); break;
            case ID_BIG_REACTIONS: toggle(OpexgramConfig.KEY_BIG_REACTIONS, false); break;
            case ID_SWIPE_SAVE: OpexgramConfig.setBool(OpexgramConfig.KEY_SWIPE_SAVE, !OpexgramConfig.swipeSave); break;
            case ID_SWIPE_COMPACT: toggle(OpexgramConfig.KEY_SWIPE_COMPACT, false); break;

            // Media & Camera
            case ID_DISABLE_AUTOPLAY: OpexgramConfig.setBool(OpexgramConfig.KEY_DISABLE_AUTOPLAY, !OpexgramConfig.disableAutoplay); break;
            case ID_CAMERA_ENHANCEMENTS: toggle(OpexgramConfig.KEY_CAMERA_ENHANCEMENTS, true); break;
            case ID_CAMERA_DUAL: toggle(OpexgramConfig.KEY_CAMERA_DUAL, false); break;
            case ID_CAMERA_EIS: toggle(OpexgramConfig.KEY_CAMERA_EIS, true); break;
            case ID_LYRICS_ENABLED: toggle(OpexgramConfig.KEY_LYRICS_ENABLED, true); break;
            case ID_LYRICS_MINI: toggle(OpexgramConfig.KEY_LYRICS_MINI_PLAYER, true); break;
            case ID_MATERIAL_MEDIA_LOADER: toggle(OpexgramConfig.KEY_MATERIAL_MEDIA_LOADER, true); break;

            // AI
            case ID_AI_ENABLED: OpexgramConfig.setBool(OpexgramConfig.KEY_AI_ENABLED, !OpexgramConfig.aiEnabled); break;
            case ID_AI_PROVIDER:
                int nextProvider = (OpexgramConfig.getInt(OpexgramConfig.KEY_AI_PROVIDER, 0) + 1) % 4;
                OpexgramConfig.applyAiProviderPreset(nextProvider);
                break;
            case ID_AI_ENDPOINT:
                showInputDialog(getString(R.string.OpexgramAiEndpoint), OpexgramConfig.aiEndpoint, false, val -> {
                    OpexgramConfig.setString(OpexgramConfig.KEY_AI_ENDPOINT, val);
                    listView.adapter.update(true);
                });
                return;
            case ID_AI_API_KEY:
                showInputDialog(getString(R.string.OpexgramAiApiKey), OpexgramConfig.aiApiKey, true, val -> {
                    OpexgramConfig.setString(OpexgramConfig.KEY_AI_API_KEY, val);
                    listView.adapter.update(true);
                });
                return;
            case ID_AI_MODEL:
                showInputDialog(getString(R.string.OpexgramAiModel), OpexgramConfig.aiModel, false, val -> {
                    OpexgramConfig.setString(OpexgramConfig.KEY_AI_MODEL, val);
                    listView.adapter.update(true);
                });
                return;
            case ID_AI_TEST:
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramAiTesting)).show();
                OpexgramAiClient.testConnection((resp, err) -> {
                    if (err == null) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramAiTestOk) + ": " + resp).show();
                    } else {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.error, err).show();
                    }
                });
                return;
            case ID_AI_ASK: toggle(OpexgramConfig.KEY_AI_ASK, true); break;
            case ID_AI_SUMMARY: toggle(OpexgramConfig.KEY_AI_SUMMARY, true); break;
            case ID_AI_FACTCHECK: toggle(OpexgramConfig.KEY_AI_FACTCHECK, true); break;
            case ID_AI_WEBSEARCH: toggle(OpexgramConfig.KEY_AI_WEBSEARCH, false); break;
            case ID_AI_IMAGE: toggle(OpexgramConfig.KEY_AI_IMAGE, true); break;
            case ID_ASR_LOCAL: OpexgramConfig.setBool(OpexgramConfig.KEY_ASR_LOCAL, !OpexgramConfig.asrLocal); break;
            case ID_AI_INCOMING_TRANSCRIPT: toggle(OpexgramConfig.KEY_AI_INCOMING_TRANSCRIPT, false); break;
            case ID_AI_GLOW_FX: toggle(OpexgramConfig.KEY_AI_GLOW_FX, true); break;
            case ID_AI_GLOW_STYLE:
                OpexgramConfig.setInt(OpexgramConfig.KEY_AI_GLOW_STYLE, (OpexgramConfig.getInt(OpexgramConfig.KEY_AI_GLOW_STYLE, 1) + 1) % 3);
                break;

            // Other
            case ID_BACKUP_COPY:
                AndroidUtilities.addToClipboard(OpexgramConfig.exportToJson());
                BulletinFactory.of(this).createCopyBulletin(getString(R.string.OpexgramBackupCopied)).show();
                return;
            case ID_BACKUP_RESTORE:
                restoreFromClipboard();
                break;
            case ID_RESET_ALL:
                OpexgramConfig.resetDefaults();
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramResetDone)).show();
                break;
            default:
                return;
        }
        listView.adapter.update(true);
    }

    private void toggle(String key, boolean defVal) {
        OpexgramConfig.setBool(key, !OpexgramConfig.getBool(key, defVal));
    }

    private void restoreFromClipboard() {
        Context ctx = getContext();
        if (ctx == null) return;
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null || !cm.hasPrimaryClip()) {
            BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.OpexgramBackupInvalid)).show();
            return;
        }
        ClipData clip = cm.getPrimaryClip();
        CharSequence text = (clip != null && clip.getItemCount() > 0) ? clip.getItemAt(0).coerceToText(ctx) : null;
        if (text != null && OpexgramConfig.importFromJson(text.toString())) {
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramBackupRestored)).show();
        } else {
            BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.OpexgramBackupInvalid)).show();
        }
    }

    private interface TextInputCallback {
        void onSave(String value);
    }

    private void showInputDialog(String title, String initialValue, boolean secret, TextInputCallback callback) {
        Context ctx = getContext();
        if (ctx == null) return;
        EditText editText = new EditText(ctx);
        editText.setText(initialValue != null ? initialValue : "");
        editText.setSingleLine(true);
        editText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        editText.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        if (secret) {
            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }
        FrameLayout container = new FrameLayout(ctx);
        int pad = AndroidUtilities.dp(20);
        container.setPadding(pad, AndroidUtilities.dp(8), pad, 0);
        container.addView(editText);

        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        builder.setTitle(title);
        builder.setView(container);
        builder.setPositiveButton(getString(R.string.Save), (dialog, which) -> callback.onSave(editText.getText().toString()));
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
