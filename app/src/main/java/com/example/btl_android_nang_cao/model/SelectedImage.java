package com.example.btl_android_nang_cao.model;

import android.net.Uri;

public class SelectedImage {

    private final Uri uri;
    private boolean panorama;

    public SelectedImage(Uri uri) {
        this.uri = uri;
    }

    public Uri getUri() {
        return uri;
    }

    public boolean isPanorama() {
        return panorama;
    }

    public void setPanorama(boolean panorama) {
        this.panorama = panorama;
    }
}
