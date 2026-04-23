package com.example.btl_android_nang_cao.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.btl_android_nang_cao.R;

public class NearbyMapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nearby_map);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nearbyContainer, new NearbyFragment())
                    .commit();
        }
    }
}
