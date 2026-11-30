package com.opexgram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.View;

import com.opexgram.OpexgramConfig;
import com.opexgram.OpexgramHaptics;

import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.SettingsActivity;

import java.util.ArrayList;

/**
 * Main OpexGram Settings Hub matching the original 6-category structure (m2.java).
 */
public class OpexgramSettingsActivity extends UniversalFragment {

    private static final int ID_CAT_GENERAL = 1;
    private static final int ID_CAT_APPEARANCE = 2;
    private static final int ID_CAT_CHATS = 3;
    private static final int ID_CAT_MEDIA = 4;
    private static final int ID_CAT_AI = 5;
    private static final int ID_CAT_OTHER = 6;

    private static final int ID_LINK_CHANNEL = 10;
    private static final int ID_LINK_FORUM = 11;
    private static final int ID_LINK_GITHUB = 12;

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
        items.add(UItem.asHeader(getString(R.string.OpexgramCategories)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CAT_GENERAL, IconBackgroundColors.BLUE.top, IconBackgroundColors.BLUE.bottom, R.drawable.filled_profile_settings, getString(R.string.OpexgramCategoryGeneral)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CAT_APPEARANCE, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.opexgram_settings_appearance, getString(R.string.OpexgramCategoryAppearance)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CAT_CHATS, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_chat, getString(R.string.OpexgramCategoryChats)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CAT_MEDIA, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.filled_widget_music, getString(R.string.OpexgramCategoryMedia)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CAT_AI, IconBackgroundColors.BLUE_DEEP.top, IconBackgroundColors.BLUE_DEEP.bottom, R.drawable.opexgram_settings_ai, getString(R.string.OpexgramCategoryAi)));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CAT_OTHER, IconBackgroundColors.GRAY.top, IconBackgroundColors.GRAY.bottom, R.drawable.settings_features, getString(R.string.OpexgramOther)));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(getString(R.string.OpexgramLinks)));
        items.add(UItem.asButton(ID_LINK_CHANNEL, R.drawable.msg_channel, getString(R.string.OpexgramChannel), getString(R.string.OpexgramChannelValue)));
        items.add(UItem.asButton(ID_LINK_FORUM, R.drawable.msg_discussion, getString(R.string.OpexgramForum), getString(R.string.OpexgramForumValue)));
        items.add(UItem.asButton(ID_LINK_GITHUB, R.drawable.msg_openprofile, getString(R.string.OpexgramSourceRepo), getString(R.string.OpexgramSourceRepoValue)));
        items.add(UItem.asShadow("OpexGram " + BuildVars.BUILD_VERSION_STRING + " · " + getString(R.string.OpexgramCreditsInfo)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        OpexgramHaptics.perform(view, OpexgramHaptics.STYLE_LIGHT);
        switch (item.id) {
            case ID_CAT_GENERAL:
                presentFragment(new OpexgramCategoryActivity(OpexgramCategoryActivity.CATEGORY_GENERAL));
                break;
            case ID_CAT_APPEARANCE:
                presentFragment(new OpexgramCategoryActivity(OpexgramCategoryActivity.CATEGORY_APPEARANCE));
                break;
            case ID_CAT_CHATS:
                presentFragment(new OpexgramCategoryActivity(OpexgramCategoryActivity.CATEGORY_CHATS));
                break;
            case ID_CAT_MEDIA:
                presentFragment(new OpexgramCategoryActivity(OpexgramCategoryActivity.CATEGORY_MEDIA));
                break;
            case ID_CAT_AI:
                presentFragment(new OpexgramCategoryActivity(OpexgramCategoryActivity.CATEGORY_AI));
                break;
            case ID_CAT_OTHER:
                presentFragment(new OpexgramCategoryActivity(OpexgramCategoryActivity.CATEGORY_OTHER));
                break;
            case ID_LINK_CHANNEL:
                Browser.openUrl(getContext(), "https://t.me/opexgram");
                break;
            case ID_LINK_FORUM:
                Browser.openUrl(getContext(), "https://t.me/opexgramforum");
                break;
            case ID_LINK_GITHUB:
                Browser.openUrl(getContext(), "https://github.com/Jose22Yt/opexgram-source");
                break;
            default:
                break;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
