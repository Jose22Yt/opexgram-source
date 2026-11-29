package com.opexgram.fx;

import android.content.Context;
import android.graphics.RuntimeShader;
import android.os.Build;

import com.opexgram.OpexgramConfig;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads and caches OpexGram's AGSL (Android 13+ RuntimeShader) and GLSL visual shaders.
 */
public final class OpexgramShaderManager {

    private static final ConcurrentHashMap<Integer, String> SOURCE_CACHE = new ConcurrentHashMap<>();

    private OpexgramShaderManager() {}

    public static String loadRawSource(int rawResId) {
        String cached = SOURCE_CACHE.get(rawResId);
        if (cached != null) {
            return cached;
        }
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        try (InputStream is = ctx.getResources().openRawResource(rawResId)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            String src = new String(baos.toByteArray(), StandardCharsets.UTF_8);
            SOURCE_CACHE.put(rawResId, src);
            return src;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Creates an Android 13+ (API 33+) RuntimeShader for an AGSL effect, or null on older devices.
     */
    public static RuntimeShader createAgslShader(int rawResId) {
        OpexgramConfig.ensureLoaded();
        if (!OpexgramConfig.shadersFx || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return null;
        }
        String src = loadRawSource(rawResId);
        if (src == null || src.isEmpty()) {
            return null;
        }
        try {
            return new RuntimeShader(src);
        } catch (Exception e) {
            return null;
        }
    }

    public static RuntimeShader createAuroraShader() {
        return createAgslShader(R.raw.opexgram_fx_aurora);
    }

    public static RuntimeShader createGlowShader() {
        return createAgslShader(R.raw.opexgram_fx_glow);
    }

    public static RuntimeShader createWaveShader() {
        return createAgslShader(R.raw.opexgram_fx_wave);
    }

    public static RuntimeShader createScrollDrumShader() {
        return createAgslShader(R.raw.opexgram_scroll_drum);
    }

    public static String getPortalVertexGlsl() {
        return loadRawSource(R.raw.opexgram_portal_vertex);
    }

    public static String getPortalFragmentGlsl() {
        return loadRawSource(R.raw.opexgram_portal_fragment);
    }

    public static String getShardsVertexGlsl() {
        return loadRawSource(R.raw.opexgram_shards_vertex);
    }

    public static String getShardsFragmentGlsl() {
        return loadRawSource(R.raw.opexgram_shards_fragment);
    }

    public static String getTntVertexGlsl() {
        return loadRawSource(R.raw.opexgram_tnt_vertex);
    }

    public static String getTntFragmentGlsl() {
        return loadRawSource(R.raw.opexgram_tnt_fragment);
    }
}
