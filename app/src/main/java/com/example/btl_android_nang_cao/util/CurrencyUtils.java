package com.example.btl_android_nang_cao.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyUtils {

    private static final Locale VIETNAM = new Locale("vi", "VN");

    private CurrencyUtils() {
    }

    public static String formatVnd(double amount) {
        return NumberFormat.getCurrencyInstance(VIETNAM).format(amount);
    }
}
