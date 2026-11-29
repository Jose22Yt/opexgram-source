package com.opexgram.ai;

import android.content.Context;

import com.opexgram.OpexgramConfig;

import org.telegram.messenger.ApplicationLoader;

import java.io.File;

/**
 * Manages offline Sherpa-ONNX voice recognition (ASR) model storage and availability.
 */
public final class OpexgramAsrManager {

    private static final String MODELS_DIR = "opexgram_asr_models";

    private OpexgramAsrManager() {}

    public static File getModelsDirectory() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        File dir = new File(ctx.getFilesDir(), MODELS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static boolean isModelInstalled() {
        File dir = getModelsDirectory();
        if (dir == null || !dir.exists()) {
            return false;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return false;
        }
        for (File f : files) {
            if (f.getName().endsWith(".onnx")) {
                return true;
            }
        }
        return false;
    }

    public static boolean isReady() {
        OpexgramConfig.ensureLoaded();
        return OpexgramConfig.asrLocal && isModelInstalled();
    }
}
