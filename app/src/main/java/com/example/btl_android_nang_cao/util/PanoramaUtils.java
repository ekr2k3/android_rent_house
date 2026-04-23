package com.example.btl_android_nang_cao.util;

public final class PanoramaUtils {

    private static final float TARGET_ASPECT_RATIO = 2f;
    private static final float ASPECT_RATIO_TOLERANCE = 0.25f;

    private PanoramaUtils() {
    }

    public static boolean isNearEquirectangularRatio(int width, int height) {
        if (width <= 0 || height <= 0) {
            return false;
        }

        float ratio = (float) width / (float) height;
        return Math.abs(ratio - TARGET_ASPECT_RATIO) <= ASPECT_RATIO_TOLERANCE;
    }

    public static String buildRatioWarning(int width, int height) {
        return "Ảnh không gần tỉ lệ panorama 2:1 (" + width + "x" + height + "). Vẫn hiển thị được, nhưng góc nhìn có thể không tự nhiên.";
    }
}
