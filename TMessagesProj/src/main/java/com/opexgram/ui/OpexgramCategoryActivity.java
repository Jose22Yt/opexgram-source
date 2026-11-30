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
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * 6-category OpexGram settings screen where EVERY visible option is 100% wired to live app behavior.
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
    private static final int ID_SHOW_USER_ID = 103;
    private static final int ID_HIDE_STORIES = 102;
    private static final int ID_HAPTICS = 104;
    private static final int ID_HAPTICS_CONTROLS = 105;

    // Appearance IDs
    private static final int ID_MONET_THEME = 201;
    private static final int ID_MONET_DARK = 202;
    private static final int ID_MONET_LIGHT = 203;
    private static final int ID_MONET_BLACK = 204;
    private static final int ID_AVATAR_SHAPE_KIND = 212;
    private static final int ID_BUBBLE_RADIUS = 214;
    private static final int ID_BUBBLE_TAILS = 215;
    private static final int ID_GLASS_MESSAGES = 216;
    private static final int ID_GLASS_OPACITY = 217;
    private static final int ID_GLASS_BORDER = 218;
    private static final int ID_POPUP_GLASS = 220;
    private static final int ID_SHADERS_FX = 219;
    private static final int ID_HEADER_TITLE_STYLE = 223;
    private static final int ID_CENTERED_TITLE = 222;
    private static final int ID_HEADER_HOLIDAYS = 224;
    private static final int ID_FOLDER_COUNTERS = 225;
    private static final int ID_HIDE_ALL_CHATS = 226;
    private static final int ID_REMEMBER_FOLDER = 227;

    // Chats IDs
    private static final int ID_QUOTE_ANON = 303;
    private static final int ID_HIDE_GIFT_BUTTON = 304;

    // Media IDs
    private static final int ID_DISABLE_AUTOPLAY = 401;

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

    // Other & Backup IDs
    private static final int ID_BACKUP_COPY = 601;
    private static final int ID_BACKUP_RESTORE = 602;
    private static final int ID_RESET_ALL = 603;

    private static final int[] BUBBLE_RADII = {8, 12, 17, 24};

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
            case CATEGORY_GENERAL: return com.opexgram.OpexgramStrings.get(R.string.OpexgramCategoryGeneral);
            case CATEGORY_APPEARANCE: return com.opexgram.OpexgramStrings.get(R.string.OpexgramCategoryAppearance);
            case CATEGORY_CHATS: return com.opexgram.OpexgramStrings.get(R.string.OpexgramCategoryChats);
            case CATEGORY_MEDIA: return com.opexgram.OpexgramStrings.get(R.string.OpexgramCategoryMedia);
            case CATEGORY_AI: return com.opexgram.OpexgramStrings.get(R.string.OpexgramCategoryAi);
            default: return com.opexgram.OpexgramStrings.get(R.string.OpexgramOther);
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        OpexgramConfig.ensureLoaded();
        switch (category) {
            case CATEGORY_GENERAL:
                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramGeneralHeader)));
                items.add(UItem.asCheck(ID_SHOW_ACCOUNT_AGE, com.opexgram.OpexgramStrings.get(R.string.OpexgramShowAccountAge)).setChecked(OpexgramConfig.showAccountAge));
                items.add(UItem.asCheck(ID_SHOW_USER_ID, com.opexgram.OpexgramStrings.get(R.string.OpexgramShowUserId)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_SHOW_USER_ID, true)));
                items.add(UItem.asCheck(ID_HIDE_STORIES, com.opexgram.OpexgramStrings.get(R.string.OpexgramHideStories)).setChecked(OpexgramConfig.hideStories));
                items.add(UItem.asShadow(com.opexgram.OpexgramStrings.get(R.string.OpexgramShowAccountAgeInfo)));

                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramHapticsHeader)));
                items.add(UItem.asCheck(ID_HAPTICS, com.opexgram.OpexgramStrings.get(R.string.OpexgramHaptics)).setChecked(OpexgramConfig.customHaptics));
                items.add(UItem.asCheck(ID_HAPTICS_CONTROLS, com.opexgram.OpexgramStrings.get(R.string.OpexgramHapticsControls)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HAPTICS_CONTROLS, true)));
                items.add(UItem.asShadow(com.opexgram.OpexgramStrings.get(R.string.OpexgramHapticsInfo)));
                break;

            case CATEGORY_APPEARANCE:
                String[] avatarShapes = {"Circle", "Squircle", "Rounded", "Square"};
                int aIdx = Math.max(0, Math.min(3, OpexgramConfig.getInt(OpexgramConfig.KEY_AVATAR_SHAPE_KIND, 1)));
                String[] titleStyles = {"Opexgram", "Name", "@Username", "Chats", "Logo"};
                int tIdx = Math.max(0, Math.min(4, OpexgramConfig.getInt(OpexgramConfig.KEY_HEADER_TITLE_STYLE, 0)));

                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramAppearanceHeader)));
                items.add(UItem.asCheck(ID_MONET_THEME, com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetTheme)).setChecked(OpexgramConfig.monetTheme));
                items.add(UItem.asButton(ID_MONET_DARK, com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetApplyDark)));
                items.add(UItem.asButton(ID_MONET_LIGHT, com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetApplyLight)));
                items.add(UItem.asButton(ID_MONET_BLACK, com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetApplyBlack)));
                items.add(UItem.asShadow(com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetThemeInfo)));

                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramShapeHeader)));
                items.add(UItem.asButton(ID_AVATAR_SHAPE_KIND, com.opexgram.OpexgramStrings.get(R.string.OpexgramAvatarShape), avatarShapes[aIdx]));
                items.add(UItem.asButton(ID_BUBBLE_RADIUS, com.opexgram.OpexgramStrings.get(R.string.OpexgramBubbleRadius), SharedConfig.bubbleRadius + " dp"));
                items.add(UItem.asCheck(ID_BUBBLE_TAILS, com.opexgram.OpexgramStrings.get(R.string.OpexgramBubbleTails)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_BUBBLE_TAILS, true)));
                items.add(UItem.asCheck(ID_GLASS_MESSAGES, com.opexgram.OpexgramStrings.get(R.string.OpexgramGlassMessages)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_GLASS_MESSAGES, false)));
                items.add(UItem.asButton(ID_GLASS_OPACITY, com.opexgram.OpexgramStrings.get(R.string.OpexgramGlassOpacity), OpexgramConfig.getInt(OpexgramConfig.KEY_GLASS_ALPHA, 72) + "%"));
                items.add(UItem.asCheck(ID_GLASS_BORDER, com.opexgram.OpexgramStrings.get(R.string.OpexgramGlassBorder)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_GLASS_BORDER, true)));
                items.add(UItem.asCheck(ID_POPUP_GLASS, com.opexgram.OpexgramStrings.get(R.string.OpexgramPopupGlass)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_POPUP_GLASS, true)));
                items.add(UItem.asCheck(ID_SHADERS_FX, com.opexgram.OpexgramStrings.get(R.string.OpexgramShadersFx)).setChecked(OpexgramConfig.shadersFx));
                items.add(UItem.asShadow(null));

                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramScreensHeader)));
                items.add(UItem.asButton(ID_HEADER_TITLE_STYLE, com.opexgram.OpexgramStrings.get(R.string.OpexgramHeaderTitleStyle), titleStyles[tIdx]));
                items.add(UItem.asCheck(ID_CENTERED_TITLE, com.opexgram.OpexgramStrings.get(R.string.OpexgramCenteredTitle)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_CENTERED_TITLE, false)));
                items.add(UItem.asCheck(ID_HEADER_HOLIDAYS, com.opexgram.OpexgramStrings.get(R.string.OpexgramHeaderHolidays)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HEADER_HOLIDAYS, true)));
                items.add(UItem.asCheck(ID_FOLDER_COUNTERS, com.opexgram.OpexgramStrings.get(R.string.OpexgramFolderCounters)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_FOLDER_COUNTERS, true)));
                items.add(UItem.asCheck(ID_HIDE_ALL_CHATS, com.opexgram.OpexgramStrings.get(R.string.OpexgramHideAllChatsFolder)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HIDE_ALL_CHATS_FOLDER, false)));
                items.add(UItem.asCheck(ID_REMEMBER_FOLDER, com.opexgram.OpexgramStrings.get(R.string.OpexgramRememberLastFolder)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_REMEMBER_LAST_FOLDER, true)));
                items.add(UItem.asShadow(null));
                break;

            case CATEGORY_CHATS:
                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramChatsHeader)));
                items.add(UItem.asCheck(ID_QUOTE_ANON, com.opexgram.OpexgramStrings.get(R.string.OpexgramQuoteAnonymity)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_QUOTE_ANONYMITY, false)));
                items.add(UItem.asCheck(ID_HIDE_GIFT_BUTTON, com.opexgram.OpexgramStrings.get(R.string.OpexgramHideGiftButton)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_HIDE_GIFT_BUTTON, false)));
                items.add(UItem.asShadow(com.opexgram.OpexgramStrings.get(R.string.OpexgramExportChat)));
                break;

            case CATEGORY_MEDIA:
                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramMediaHeader)));
                items.add(UItem.asCheck(ID_DISABLE_AUTOPLAY, com.opexgram.OpexgramStrings.get(R.string.OpexgramDisableAutoplay)).setChecked(OpexgramConfig.disableAutoplay));
                items.add(UItem.asShadow(null));
                break;

            case CATEGORY_AI:
                String[] providers = {"OpenAI", "Gemini", "OpenRouter", "Custom"};
                int pIdx = Math.max(0, Math.min(3, OpexgramConfig.getInt(OpexgramConfig.KEY_AI_PROVIDER, 0)));

                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramAiHeader)));
                items.add(UItem.asCheck(ID_AI_ENABLED, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiEnabled)).setChecked(OpexgramConfig.aiEnabled));
                items.add(UItem.asButton(ID_AI_PROVIDER, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiProvider), providers[pIdx]));
                items.add(UItem.asButton(ID_AI_ENDPOINT, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiEndpoint), OpexgramConfig.aiEndpoint));
                items.add(UItem.asButton(ID_AI_API_KEY, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiApiKey), OpexgramConfig.aiApiKey.isEmpty() ? "—" : "••••••••"));
                items.add(UItem.asButton(ID_AI_MODEL, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiModel), OpexgramConfig.aiModel));
                items.add(UItem.asButton(ID_AI_TEST, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiTest)));
                items.add(UItem.asShadow(com.opexgram.OpexgramStrings.get(R.string.OpexgramAiEnabledInfo)));

                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramAiFeaturesHeader)));
                items.add(UItem.asCheck(ID_AI_ASK, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiAsk)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_ASK, true)));
                items.add(UItem.asCheck(ID_AI_SUMMARY, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiSummary)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_SUMMARY, true)));
                items.add(UItem.asCheck(ID_AI_FACTCHECK, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiFactCheck)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_FACTCHECK, true)));
                items.add(UItem.asCheck(ID_AI_WEBSEARCH, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiWebSearch)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_WEBSEARCH, false)));
                items.add(UItem.asCheck(ID_AI_IMAGE, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiImage)).setChecked(OpexgramConfig.getBool(OpexgramConfig.KEY_AI_IMAGE, true)));
                items.add(UItem.asCheck(ID_ASR_LOCAL, com.opexgram.OpexgramStrings.get(R.string.OpexgramAsrLocal)).setChecked(OpexgramConfig.asrLocal));
                items.add(UItem.asShadow(null));
                break;

            case CATEGORY_OTHER:
            default:
                items.add(UItem.asHeader(com.opexgram.OpexgramStrings.get(R.string.OpexgramToolsHeader)));
                items.add(UItem.asButton(ID_BACKUP_COPY, com.opexgram.OpexgramStrings.get(R.string.OpexgramBackupCopy)));
                items.add(UItem.asButton(ID_BACKUP_RESTORE, com.opexgram.OpexgramStrings.get(R.string.OpexgramBackupRestore)));
                items.add(UItem.asButton(ID_RESET_ALL, com.opexgram.OpexgramStrings.get(R.string.OpexgramResetSettings)).red());
                items.add(UItem.asShadow(com.opexgram.OpexgramStrings.get(R.string.OpexgramCreditsInfo)));
                break;
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        OpexgramHaptics.perform(view, OpexgramHaptics.STYLE_LIGHT);
        switch (item.id) {
            case ID_SHOW_ACCOUNT_AGE:
                OpexgramConfig.setBool(OpexgramConfig.KEY_SHOW_ACCOUNT_AGE, !OpexgramConfig.showAccountAge);
                break;
            case ID_SHOW_USER_ID:
                toggle(OpexgramConfig.KEY_SHOW_USER_ID, true);
                break;
            case ID_HIDE_STORIES:
                OpexgramConfig.setBool(OpexgramConfig.KEY_HIDE_STORIES, !OpexgramConfig.hideStories);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesEnabledUpdate);
                break;
            case ID_HAPTICS:
                OpexgramConfig.setBool(OpexgramConfig.KEY_HAPTICS, !OpexgramConfig.customHaptics);
                break;
            case ID_HAPTICS_CONTROLS:
                toggle(OpexgramConfig.KEY_HAPTICS_CONTROLS, true);
                break;
            case ID_MONET_THEME:
                OpexgramConfig.setBool(OpexgramConfig.KEY_MONET_THEME, !OpexgramConfig.monetTheme);
                if (OpexgramConfig.monetTheme && OpexgramThemeHelper.applyAutoMonetTheme()) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetApplied)).show();
                }
                break;
            case ID_MONET_DARK:
                if (OpexgramThemeHelper.applyBundledMonetTheme(OpexgramThemeHelper.MONET_DARK, "OpexGram Monet Dark")) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetApplied)).show();
                }
                return;
            case ID_MONET_LIGHT:
                if (OpexgramThemeHelper.applyBundledMonetTheme(OpexgramThemeHelper.MONET_LIGHT, "OpexGram Monet Light")) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetApplied)).show();
                }
                return;
            case ID_MONET_BLACK:
                if (OpexgramThemeHelper.applyBundledMonetTheme(OpexgramThemeHelper.MONET_BLACK, "OpexGram Monet Black")) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, com.opexgram.OpexgramStrings.get(R.string.OpexgramMonetApplied)).show();
                }
                return;
            case ID_AVATAR_SHAPE_KIND: {
                int nextKind = (OpexgramConfig.getInt(OpexgramConfig.KEY_AVATAR_SHAPE_KIND, 1) + 1) % 4;
                OpexgramConfig.setInt(OpexgramConfig.KEY_AVATAR_SHAPE_KIND, nextKind);
                OpexgramConfig.setBool(OpexgramConfig.KEY_AVATAR_SHAPE, nextKind != 0);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            }
            case ID_BUBBLE_RADIUS: {
                int cur = SharedConfig.bubbleRadius;
                int next = BUBBLE_RADII[0];
                for (int i = 0; i < BUBBLE_RADII.length; i++) {
                    if (BUBBLE_RADII[i] > cur) {
                        next = BUBBLE_RADII[i];
                        break;
                    }
                }
                OpexgramThemeHelper.applyBubbleRadius(next);
                break;
            }
            case ID_BUBBLE_TAILS:
                toggle(OpexgramConfig.KEY_BUBBLE_TAILS, true);
                break;
            case ID_GLASS_MESSAGES:
                toggle(OpexgramConfig.KEY_GLASS_MESSAGES, false);
                break;
            case ID_GLASS_OPACITY: {
                int curAlpha = OpexgramConfig.getInt(OpexgramConfig.KEY_GLASS_ALPHA, 72);
                int nextAlpha = curAlpha < 65 ? 72 : (curAlpha < 80 ? 85 : 55);
                OpexgramConfig.setInt(OpexgramConfig.KEY_GLASS_ALPHA, nextAlpha);
                break;
            }
            case ID_GLASS_BORDER:
                toggle(OpexgramConfig.KEY_GLASS_BORDER, true);
                break;
            case ID_POPUP_GLASS:
                toggle(OpexgramConfig.KEY_POPUP_GLASS, true);
                break;
            case ID_SHADERS_FX:
                OpexgramConfig.setBool(OpexgramConfig.KEY_SHADERS_FX, !OpexgramConfig.shadersFx);
                break;
            case ID_HEADER_TITLE_STYLE:
                OpexgramConfig.setInt(OpexgramConfig.KEY_HEADER_TITLE_STYLE, (OpexgramConfig.getInt(OpexgramConfig.KEY_HEADER_TITLE_STYLE, 0) + 1) % 5);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                break;
            case ID_CENTERED_TITLE:
                toggle(OpexgramConfig.KEY_CENTERED_TITLE, false);
                break;
            case ID_HEADER_HOLIDAYS:
                toggle(OpexgramConfig.KEY_HEADER_HOLIDAYS, true);
                break;
            case ID_FOLDER_COUNTERS:
                toggle(OpexgramConfig.KEY_FOLDER_COUNTERS, true);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                break;
            case ID_HIDE_ALL_CHATS:
                toggle(OpexgramConfig.KEY_HIDE_ALL_CHATS_FOLDER, false);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                break;
            case ID_REMEMBER_FOLDER:
                toggle(OpexgramConfig.KEY_REMEMBER_LAST_FOLDER, true);
                break;
            case ID_QUOTE_ANON:
                toggle(OpexgramConfig.KEY_QUOTE_ANONYMITY, false);
                break;
            case ID_HIDE_GIFT_BUTTON:
                toggle(OpexgramConfig.KEY_HIDE_GIFT_BUTTON, false);
                break;
            case ID_DISABLE_AUTOPLAY:
                OpexgramConfig.setBool(OpexgramConfig.KEY_DISABLE_AUTOPLAY, !OpexgramConfig.disableAutoplay);
                break;
            case ID_AI_ENABLED:
                OpexgramConfig.setBool(OpexgramConfig.KEY_AI_ENABLED, !OpexgramConfig.aiEnabled);
                break;
            case ID_AI_PROVIDER:
                OpexgramConfig.applyAiProviderPreset((OpexgramConfig.getInt(OpexgramConfig.KEY_AI_PROVIDER, 0) + 1) % 4);
                break;
            case ID_AI_ENDPOINT:
                showInputDialog(com.opexgram.OpexgramStrings.get(R.string.OpexgramAiEndpoint), OpexgramConfig.aiEndpoint, false, val -> {
                    OpexgramConfig.setString(OpexgramConfig.KEY_AI_ENDPOINT, val);
                    listView.adapter.update(true);
                });
                return;
            case ID_AI_API_KEY:
                showInputDialog(com.opexgram.OpexgramStrings.get(R.string.OpexgramAiApiKey), OpexgramConfig.aiApiKey, true, val -> {
                    OpexgramConfig.setString(OpexgramConfig.KEY_AI_API_KEY, val);
                    listView.adapter.update(true);
                });
                return;
            case ID_AI_MODEL:
                showInputDialog(com.opexgram.OpexgramStrings.get(R.string.OpexgramAiModel), OpexgramConfig.aiModel, false, val -> {
                    OpexgramConfig.setString(OpexgramConfig.KEY_AI_MODEL, val);
                    listView.adapter.update(true);
                });
                return;
            case ID_AI_TEST:
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiTesting)).show();
                OpexgramAiClient.testConnection((resp, err) -> {
                    if (err == null) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, com.opexgram.OpexgramStrings.get(R.string.OpexgramAiTestOk) + ": " + resp).show();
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
            case ID_BACKUP_COPY:
                AndroidUtilities.addToClipboard(OpexgramConfig.exportToJson());
                BulletinFactory.of(this).createCopyBulletin(com.opexgram.OpexgramStrings.get(R.string.OpexgramBackupCopied)).show();
                return;
            case ID_BACKUP_RESTORE:
                restoreFromClipboard();
                break;
            case ID_RESET_ALL:
                OpexgramConfig.resetDefaults();
                OpexgramThemeHelper.applyBubbleRadius(17);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, com.opexgram.OpexgramStrings.get(R.string.OpexgramResetDone)).show();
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
            BulletinFactory.of(this).createSimpleBulletin(R.raw.error, com.opexgram.OpexgramStrings.get(R.string.OpexgramBackupInvalid)).show();
            return;
        }
        ClipData clip = cm.getPrimaryClip();
        CharSequence text = (clip != null && clip.getItemCount() > 0) ? clip.getItemAt(0).coerceToText(ctx) : null;
        if (text != null && OpexgramConfig.importFromJson(text.toString())) {
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, com.opexgram.OpexgramStrings.get(R.string.OpexgramBackupRestored)).show();
        } else {
            BulletinFactory.of(this).createSimpleBulletin(R.raw.error, com.opexgram.OpexgramStrings.get(R.string.OpexgramBackupInvalid)).show();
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
