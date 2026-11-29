package com.opexgram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.ClipboardManager;
import android.content.ClipData;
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
 * Full native OpexGram settings screen wired to Monet themes, AI config, haptics, and JSON backup/restore.
 */
public class OpexgramSettingsActivity extends UniversalFragment {

    private static final int ID_MONET_THEME = 1;
    private static final int ID_MONET_DARK = 2;
    private static final int ID_MONET_LIGHT = 3;
    private static final int ID_MONET_BLACK = 4;
    private static final int ID_AVATAR_SHAPE = 5;
    private static final int ID_UI_ROUNDING = 6;
    private static final int ID_SHADERS_FX = 7;

    private static final int ID_SHOW_ACCOUNT_AGE = 10;
    private static final int ID_SWIPE_SAVE = 11;
    private static final int ID_HIDE_STORIES = 12;
    private static final int ID_DISABLE_AUTOPLAY = 13;

    private static final int ID_AI_ENABLED = 20;
    private static final int ID_AI_ENDPOINT = 21;
    private static final int ID_AI_API_KEY = 22;
    private static final int ID_AI_MODEL = 23;
    private static final int ID_AI_TEST = 24;
    private static final int ID_ASR_LOCAL = 25;

    private static final int ID_HAPTICS = 30;
    private static final int ID_BACKUP_COPY = 31;
    private static final int ID_BACKUP_RESTORE = 32;
    private static final int ID_RESET = 33;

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
        return getString(R.string.OpexgramSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        OpexgramConfig.ensureLoaded();

        items.add(UItem.asHeader(getString(R.string.OpexgramAppearanceHeader)));
        items.add(UItem.asCheck(ID_MONET_THEME, getString(R.string.OpexgramMonetTheme)).setChecked(OpexgramConfig.monetTheme));
        items.add(UItem.asButton(ID_MONET_DARK, getString(R.string.OpexgramMonetApplyDark)));
        items.add(UItem.asButton(ID_MONET_LIGHT, getString(R.string.OpexgramMonetApplyLight)));
        items.add(UItem.asButton(ID_MONET_BLACK, getString(R.string.OpexgramMonetApplyBlack)));
        items.add(UItem.asCheck(ID_AVATAR_SHAPE, getString(R.string.OpexgramAvatarShape)).setChecked(OpexgramConfig.avatarShape));
        items.add(UItem.asCheck(ID_UI_ROUNDING, getString(R.string.OpexgramUiRounding)).setChecked(OpexgramConfig.uiRounding));
        items.add(UItem.asCheck(ID_SHADERS_FX, getString(R.string.OpexgramShadersFx)).setChecked(OpexgramConfig.shadersFx));
        items.add(UItem.asShadow(getString(R.string.OpexgramMonetThemeInfo)));

        items.add(UItem.asHeader(getString(R.string.OpexgramChatsHeader)));
        items.add(UItem.asCheck(ID_SHOW_ACCOUNT_AGE, getString(R.string.OpexgramShowAccountAge)).setChecked(OpexgramConfig.showAccountAge));
        items.add(UItem.asCheck(ID_SWIPE_SAVE, getString(R.string.OpexgramSwipeSave)).setChecked(OpexgramConfig.swipeSave));
        items.add(UItem.asCheck(ID_HIDE_STORIES, getString(R.string.OpexgramHideStories)).setChecked(OpexgramConfig.hideStories));
        items.add(UItem.asCheck(ID_DISABLE_AUTOPLAY, getString(R.string.OpexgramDisableAutoplay)).setChecked(OpexgramConfig.disableAutoplay));
        items.add(UItem.asShadow(getString(R.string.OpexgramShowAccountAgeInfo)));

        items.add(UItem.asHeader(getString(R.string.OpexgramAiHeader)));
        items.add(UItem.asCheck(ID_AI_ENABLED, getString(R.string.OpexgramAiEnabled)).setChecked(OpexgramConfig.aiEnabled));
        items.add(UItem.asButton(ID_AI_ENDPOINT, getString(R.string.OpexgramAiEndpoint), OpexgramConfig.aiEndpoint));
        items.add(UItem.asButton(ID_AI_API_KEY, getString(R.string.OpexgramAiApiKey), OpexgramConfig.aiApiKey.isEmpty() ? "—" : "••••••••"));
        items.add(UItem.asButton(ID_AI_MODEL, getString(R.string.OpexgramAiModel), OpexgramConfig.aiModel));
        items.add(UItem.asButton(ID_AI_TEST, getString(R.string.OpexgramAiTest)));
        items.add(UItem.asCheck(ID_ASR_LOCAL, getString(R.string.OpexgramAsrLocal)).setChecked(OpexgramConfig.asrLocal));
        items.add(UItem.asShadow(getString(R.string.OpexgramAiEnabledInfo)));

        items.add(UItem.asHeader(getString(R.string.OpexgramToolsHeader)));
        items.add(UItem.asCheck(ID_HAPTICS, getString(R.string.OpexgramHaptics)).setChecked(OpexgramConfig.customHaptics));
        items.add(UItem.asButton(ID_BACKUP_COPY, getString(R.string.OpexgramBackupCopy)));
        items.add(UItem.asButton(ID_BACKUP_RESTORE, getString(R.string.OpexgramBackupRestore)));
        items.add(UItem.asButton(ID_RESET, getString(R.string.OpexgramResetSettings)).red());
        items.add(UItem.asShadow(getString(R.string.OpexgramCreditsInfo)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        OpexgramHaptics.perform(view, OpexgramHaptics.STYLE_LIGHT);
        switch (item.id) {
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
            case ID_AVATAR_SHAPE:
                OpexgramConfig.setBool(OpexgramConfig.KEY_AVATAR_SHAPE, !OpexgramConfig.avatarShape);
                break;
            case ID_UI_ROUNDING:
                OpexgramConfig.setBool(OpexgramConfig.KEY_UI_ROUNDING, !OpexgramConfig.uiRounding);
                break;
            case ID_SHADERS_FX:
                OpexgramConfig.setBool(OpexgramConfig.KEY_SHADERS_FX, !OpexgramConfig.shadersFx);
                break;
            case ID_SHOW_ACCOUNT_AGE:
                OpexgramConfig.setBool(OpexgramConfig.KEY_SHOW_ACCOUNT_AGE, !OpexgramConfig.showAccountAge);
                break;
            case ID_SWIPE_SAVE:
                OpexgramConfig.setBool(OpexgramConfig.KEY_SWIPE_SAVE, !OpexgramConfig.swipeSave);
                break;
            case ID_HIDE_STORIES:
                OpexgramConfig.setBool(OpexgramConfig.KEY_HIDE_STORIES, !OpexgramConfig.hideStories);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesEnabledUpdate);
                break;
            case ID_DISABLE_AUTOPLAY:
                OpexgramConfig.setBool(OpexgramConfig.KEY_DISABLE_AUTOPLAY, !OpexgramConfig.disableAutoplay);
                break;
            case ID_AI_ENABLED:
                OpexgramConfig.setBool(OpexgramConfig.KEY_AI_ENABLED, !OpexgramConfig.aiEnabled);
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
            case ID_ASR_LOCAL:
                OpexgramConfig.setBool(OpexgramConfig.KEY_ASR_LOCAL, !OpexgramConfig.asrLocal);
                break;
            case ID_HAPTICS:
                OpexgramConfig.setBool(OpexgramConfig.KEY_HAPTICS, !OpexgramConfig.customHaptics);
                break;
            case ID_BACKUP_COPY:
                AndroidUtilities.addToClipboard(OpexgramConfig.exportToJson());
                BulletinFactory.of(this).createCopyBulletin(getString(R.string.OpexgramBackupCopied)).show();
                return;
            case ID_BACKUP_RESTORE:
                restoreFromClipboard();
                break;
            case ID_RESET:
                OpexgramConfig.resetDefaults();
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramResetDone)).show();
                break;
            default:
                return;
        }
        listView.adapter.update(true);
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
