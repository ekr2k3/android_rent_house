package com.example.btl_android_nang_cao;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.btl_android_nang_cao.ui.NearbyFragment;
import com.example.btl_android_nang_cao.ui.ProfileFragment;
import com.example.btl_android_nang_cao.ui.post.HomeFragment;
import com.example.btl_android_nang_cao.util.LightSensorThemeManager;
import com.example.btl_android_nang_cao.util.RoleUiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private LightSensorThemeManager lightSensorThemeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lightSensorThemeManager = new LightSensorThemeManager(this);

        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.menu_home) {
                showFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.menu_nearby) {
                showFragment(new NearbyFragment());
                return true;
            } else if (itemId == R.id.menu_chat) {
                startActivity(new Intent(this, com.example.btl_android_nang_cao.ui.chat.ChatListActivity.class));
                return false;
            } else if (itemId == R.id.menu_profile) {
                showFragment(new ProfileFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.menu_home);
        }

        applyCurrentRoleBackground();
    }

    @Override
    protected void onResume() {
        super.onResume();
        lightSensorThemeManager.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        lightSensorThemeManager.stop();
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private void applyCurrentRoleBackground() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            RoleUiUtils.applyRoleBackground(findViewById(R.id.fragmentContainer), "");
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(snapshot -> {
                    String role = snapshot.getString("role");
                    if (role == null || role.isEmpty()) {
                        role = "";
                    }
                    RoleUiUtils.applyRoleBackground(findViewById(R.id.fragmentContainer), role);
                });
    }
}
