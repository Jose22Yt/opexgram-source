package com.opexgram;

import android.content.Context;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Helper for applying OpexGram's bundled Monet themes and custom avatar rounding.
 */
public final class OpexgramThemeHelper {

    public static final String MONET_LIGHT = "monet_light.attheme";
    public static final String MONET_DARK = "monet_dark.attheme";
    public static final String MONET_BLACK = "monet_black.attheme";

    private OpexgramThemeHelper() {}

    /**
     * Copies a bundled .attheme asset to cache and applies it using Telegram's Theme engine.
     */
    public static boolean applyBundledMonetTheme(String assetFileName, String displayName) {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return false;
        }
        File outDir = new File(ctx.getCacheDir(), "opexgram_themes");
        if (!outDir.exists() && !outDir.mkdirs()) {
            return false;
        }
        File outFile = new File(outDir, assetFileName);
        try (InputStream is = ctx.getAssets().open(assetFileName);
             FileOutputStream fos = new FileOutputStream(outFile)) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = is.read(buf)) != -1) {
                fos.write(buf, 0, len);
            }
            Theme.ThemeInfo info = Theme.applyThemeFile(outFile, displayName, null, false);
            return info != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Applies the appropriate Monet theme matching the current dark/light mode.
     */
    public static boolean applyAutoMonetTheme() {
        if (Theme.isCurrentThemeDark()) {
            return applyBundledMonetTheme(MONET_DARK, "OpexGram Monet Dark");
        } else {
            return applyBundledMonetTheme(MONET_LIGHT, "OpexGram Monet Light");
        }
    }

    /**
     * Computes custom squircle/rounded avatar corner radius in pixels when enabled.
     */
    public static int getAvatarCornerRadiusPx(int sizePx) {
        OpexgramConfig.ensureLoaded();
        if (!OpexgramConfig.avatarShape) {
            return sizePx / 2;
        }
        return Math.max(1, (int) (sizePx * 0.32f));
    }
}
