package com.example.btl_android_nang_cao.util;

import android.content.Context;
import android.text.TextUtils;

import com.cloudinary.android.MediaManager;
import com.example.btl_android_nang_cao.BuildConfig;

import java.util.HashMap;
import java.util.Map;

public final class CloudinaryConfig {

    public static final String CLOUD_NAME = BuildConfig.CLOUDINARY_CLOUD_NAME;
    public static final String API_KEY = BuildConfig.CLOUDINARY_API_KEY;
    public static final String UPLOAD_PRESET = BuildConfig.CLOUDINARY_UPLOAD_PRESET;

    private static boolean initialized;

    private CloudinaryConfig() {
    }

    public static synchronized void ensureInitialized(Context context) {
        if (initialized) {
            return;
        }

        // Không đưa api-secret vào Android client: APK có thể bị decompile.
        // App chỉ dùng unsigned upload preset; nếu cần signed upload thì ký request trên backend.
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", CLOUD_NAME);
        config.put("secure", "true");

        if (isRealValue(API_KEY, "your_api_key")) {
            config.put("api_key", API_KEY);
        }

        try {
            MediaManager.init(context.getApplicationContext(), config);
        } catch (IllegalStateException ignored) {
            // MediaManager can only be initialized once per process.
        }

        initialized = true;
    }

    public static boolean isConfigured() {
        return isRealValue(CLOUD_NAME, "your_cloud_name")
                && isRealValue(UPLOAD_PRESET, "your_unsigned_preset");
    }

    public static String getMissingConfigMessage() {
        return "Cloudinary chưa được cấu hình. Chỉ giữ cloud name, api key nếu cần và unsigned upload preset trên client. Tuyệt đối không đưa api-secret vào app Android.";
    }

    private static boolean isRealValue(String value, String placeholder) {
        return !TextUtils.isEmpty(value) && !placeholder.equals(value);
    }
}
