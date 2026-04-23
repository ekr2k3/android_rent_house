package com.example.btl_android_nang_cao.ui.admin;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.WelcomeActivity;
import com.example.btl_android_nang_cao.model.User;
import com.example.btl_android_nang_cao.util.RoleUiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        RoleUiUtils.applyRoleBackground(findViewById(android.R.id.content), User.ROLE_ADMIN);

        MaterialButton btnUsers = findViewById(R.id.btnUsers);
        MaterialButton btnPosts = findViewById(R.id.btnPosts);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        btnUsers.setOnClickListener(v -> startActivity(new Intent(this, AdminUserManagementActivity.class)));
        btnPosts.setOnClickListener(v -> startActivity(new Intent(this, AdminPostManagementActivity.class)));
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, WelcomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
