package com.opexgram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.View;

import com.opexgram.OpexgramConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * Native OpexGram settings screen built on Telegram's UniversalFragment architecture.
 */
public class OpexgramSettingsActivity extends UniversalFragment {

    private static final int ID_MONET_THEME = 1;
    private static final int ID_AVATAR_SHAPE = 2;
    private static final int ID_UI_ROUNDING = 3;
    private static final int ID_SHADERS_FX = 4;

    private static final int ID_SHOW_ACCOUNT_AGE = 10;
    private static final int ID_SWIPE_SAVE = 11;
    private static final int ID_HIDE_STORIES = 12;
    private static final int ID_DISABLE_AUTOPLAY = 13;

    private static final int ID_AI_ENABLED = 20;
    private static final int ID_ASR_LOCAL = 21;

    private static final int ID_HAPTICS = 30;
    private static final int ID_BACKUP_COPY = 31;
    private static final int ID_RESET = 32;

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
        items.add(UItem.asCheck(ID_ASR_LOCAL, getString(R.string.OpexgramAsrLocal)).setChecked(OpexgramConfig.asrLocal));
        items.add(UItem.asShadow(getString(R.string.OpexgramAiEnabledInfo)));

        items.add(UItem.asHeader(getString(R.string.OpexgramToolsHeader)));
        items.add(UItem.asCheck(ID_HAPTICS, getString(R.string.OpexgramHaptics)).setChecked(OpexgramConfig.customHaptics));
        items.add(UItem.asButton(ID_BACKUP_COPY, getString(R.string.OpexgramBackupCopy)));
        items.add(UItem.asButton(ID_RESET, getString(R.string.OpexgramResetSettings)).red());
        items.add(UItem.asShadow(getString(R.string.OpexgramCreditsInfo)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_MONET_THEME:
                OpexgramConfig.setBool(OpexgramConfig.KEY_MONET_THEME, !OpexgramConfig.monetTheme);
                break;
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
                break;
            case ID_DISABLE_AUTOPLAY:
                OpexgramConfig.setBool(OpexgramConfig.KEY_DISABLE_AUTOPLAY, !OpexgramConfig.disableAutoplay);
                break;
            case ID_AI_ENABLED:
                OpexgramConfig.setBool(OpexgramConfig.KEY_AI_ENABLED, !OpexgramConfig.aiEnabled);
                break;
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
            case ID_RESET:
                OpexgramConfig.resetDefaults();
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.OpexgramResetDone)).show();
                break;
            default:
                return;
        }
        listView.adapter.update(true);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
