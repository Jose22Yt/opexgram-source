package com.opexgram;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.HapticFeedbackConstants;
import android.view.View;

import org.telegram.messenger.ApplicationLoader;

/**
 * Amplitude-controlled haptic feedback engine for OpexGram.
 */
public final class OpexgramHaptics {

    public static final int STYLE_LIGHT = 0;
    public static final int STYLE_MEDIUM = 1;
    public static final int STYLE_HEAVY = 2;

    private OpexgramHaptics() {}

    public static void perform(View view, int style) {
        OpexgramConfig.ensureLoaded();
        if (!OpexgramConfig.customHaptics || !OpexgramConfig.getBool(OpexgramConfig.KEY_HAPTICS_CONTROLS, true)) {
            if (view != null) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            }
            return;
        }

        Context ctx = view != null ? view.getContext() : ApplicationLoader.applicationContext;
        if (ctx == null) {
            return;
        }

        Vibrator vibrator = getVibrator(ctx);
        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && vibrator.hasAmplitudeControl()) {
            long durationMs;
            int amplitude;
            switch (style) {
                case STYLE_HEAVY:
                    durationMs = 24;
                    amplitude = 210;
                    break;
                case STYLE_MEDIUM:
                    durationMs = 15;
                    amplitude = 140;
                    break;
                case STYLE_LIGHT:
                default:
                    durationMs = 8;
                    amplitude = 75;
                    break;
            }
            try {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude));
            } catch (Exception ignored) {
            }
        } else if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    private static Vibrator getVibrator(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = (VibratorManager) ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return vm != null ? vm.getDefaultVibrator() : null;
        }
        return (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
    }
}
