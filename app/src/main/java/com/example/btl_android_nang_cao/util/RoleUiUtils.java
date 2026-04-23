package com.example.btl_android_nang_cao.util;

import android.view.View;

import androidx.core.content.ContextCompat;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.model.User;

public final class RoleUiUtils {

    private RoleUiUtils() {
    }

    public static void applyRoleBackground(View view, String role) {
        int colorRes;
        if (User.ROLE_ADMIN.equals(role)) {
            colorRes = R.color.role_admin_background;
        } else if (User.ROLE_LANDLORD.equals(role)) {
            colorRes = R.color.role_landlord_background;
        } else if (User.ROLE_TENANT.equals(role)) {
            colorRes = R.color.role_tenant_background;
        } else {
            colorRes = R.color.app_background;
        }
        view.setBackgroundColor(ContextCompat.getColor(view.getContext(), colorRes));
    }
}
