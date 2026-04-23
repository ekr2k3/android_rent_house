package com.example.btl_android_nang_cao;

import android.app.Application;

import com.example.btl_android_nang_cao.util.CloudinaryConfig;

public class RentalHouseApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        CloudinaryConfig.ensureInitialized(this);
    }
}
