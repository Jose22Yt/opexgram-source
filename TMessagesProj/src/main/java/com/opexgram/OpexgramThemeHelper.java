package com.opexgram;

import android.content.Context;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Helper for applying OpexGram's bundled Monet themes, 4 avatar shapes, and live chat bubble rounding.
 */
public final class OpexgramThemeHelper {

    public static final String MONET_LIGHT = "monet_light.attheme";
    public static final String MONET_DARK = "monet_dark.attheme";
    public static final String MONET_BLACK = "monet_black.attheme";

    // Avatar shapes: 0=Circle, 1=Squircle, 2=Rounded Square, 3=Sharp Square
    public static final int AVATAR_CIRCLE = 0;
    public static final int AVATAR_SQUIRCLE = 1;
    public static final int AVATAR_ROUNDED = 2;
    public static final int AVATAR_SHARP = 3;

    private OpexgramThemeHelper() {}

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

    public static boolean applyAutoMonetTheme() {
        if (Theme.isCurrentThemeDark()) {
            return applyBundledMonetTheme(MONET_DARK, "OpexGram Monet Dark");
        } else {
            return applyBundledMonetTheme(MONET_LIGHT, "OpexGram Monet Light");
        }
    }

    /**
     * Computes live avatar corner radius in pixels based on selected OpexGram avatar shape.
     */
    public static int getAvatarCornerRadiusPx(int sizePx) {
        OpexgramConfig.ensureLoaded();
        int kind = OpexgramConfig.getInt(OpexgramConfig.KEY_AVATAR_SHAPE_KIND, OpexgramConfig.avatarShape ? AVATAR_SQUIRCLE : AVATAR_CIRCLE);
        switch (kind) {
            case AVATAR_SQUIRCLE:
                return Math.max(1, (int) (sizePx * 0.32f));
            case AVATAR_ROUNDED:
                return Math.max(1, (int) (sizePx * 0.20f));
            case AVATAR_SHARP:
                return Math.max(1, (int) (sizePx * 0.08f));
            case AVATAR_CIRCLE:
            default:
                return sizePx / 2;
        }
    }

    /**
     * Updates Telegram's live chat bubble corner radius (dp) immediately.
     */
    public static void applyBubbleRadius(int dpRadius) {
        SharedConfig.bubbleRadius = dpRadius;
        MessagesController.getGlobalMainSettings().edit().putInt("bubbleRadius", dpRadius).apply();
        Theme.applyCommonTheme();
    }

    private static android.graphics.Paint glassBorderPaint;
    private static final android.graphics.RectF glassRect = new android.graphics.RectF();

    public static float getGlassBubbleAlpha() {
        int pct = OpexgramConfig.getInt(OpexgramConfig.KEY_GLASS_ALPHA, 72);
        return Math.max(0.35f, Math.min(0.95f, pct / 100f));
    }

    public static void drawGlassBubbleBorder(android.graphics.Canvas canvas, int left, int top, int right, int bottom, int radiusDp, float viewAlpha) {
        if (!OpexgramConfig.getBool(OpexgramConfig.KEY_GLASS_BORDER, true)) {
            return;
        }
        if (glassBorderPaint == null) {
            glassBorderPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            glassBorderPaint.setStyle(android.graphics.Paint.Style.STROKE);
        }
        boolean dark = Theme.isCurrentThemeDark();
        int baseColor = dark ? 0xFFFFFFFF : 0xFF000000;
        int alpha = (int) ((dark ? 48 : 28) * viewAlpha);
        glassBorderPaint.setColor((alpha << 24) | (baseColor & 0x00FFFFFF));
        glassBorderPaint.setStrokeWidth(org.telegram.messenger.AndroidUtilities.dpf2(1.0f));
        float r = org.telegram.messenger.AndroidUtilities.dp(radiusDp);
        float inset = org.telegram.messenger.AndroidUtilities.dpf2(1.5f);
        glassRect.set(left + inset, top + inset, right - inset, bottom - inset);
        canvas.drawRoundRect(glassRect, r, r, glassBorderPaint);
    }
}
