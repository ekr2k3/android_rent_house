package com.example.btl_android_nang_cao.repository;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.btl_android_nang_cao.model.SelectedImage;
import com.example.btl_android_nang_cao.util.CloudinaryConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CloudinaryRepository {

    public void uploadImages(@NonNull Context context,
                             @NonNull List<SelectedImage> selectedImages,
                             @NonNull MultiUploadCallback callback) {
        CloudinaryConfig.ensureInitialized(context);

        if (!CloudinaryConfig.isConfigured()) {
            callback.onError(CloudinaryConfig.getMissingConfigMessage());
            return;
        }

        if (selectedImages.isEmpty()) {
            callback.onSuccess(new ArrayList<>(), "");
            return;
        }

        uploadNext(selectedImages, 0, new ArrayList<>(), "", callback);
    }

    private void uploadNext(@NonNull List<SelectedImage> selectedImages,
                            int index,
                            @NonNull List<String> normalImageUrls,
                            @NonNull String panoramaUrl,
                            @NonNull MultiUploadCallback callback) {
        if (index >= selectedImages.size()) {
            callback.onSuccess(normalImageUrls, panoramaUrl);
            return;
        }

        SelectedImage selectedImage = selectedImages.get(index);
        Uri uri = selectedImage.getUri();

        callback.onProgress(index, selectedImages.size());

        MediaManager.get()
                .upload(uri)
                .unsigned(CloudinaryConfig.UPLOAD_PRESET)
                .option("folder", "rental_posts")
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        Object secureUrlObject = resultData.get("secure_url");
                        String secureUrl = secureUrlObject != null ? secureUrlObject.toString() : "";

                        if (TextUtils.isEmpty(secureUrl)) {
                            callback.onError("Cloudinary không trả về secure_url.");
                            return;
                        }

                        String nextPanoramaUrl = panoramaUrl;
                        if (selectedImage.isPanorama()) {
                            nextPanoramaUrl = secureUrl;
                        } else {
                            normalImageUrls.add(secureUrl);
                        }

                        callback.onProgress(index + 1, selectedImages.size());
                        uploadNext(selectedImages, index + 1, normalImageUrls, nextPanoramaUrl, callback);
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        String message = error != null ? error.getDescription() : "Upload Cloudinary thất bại.";
                        callback.onError(message);
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {
                    }
                })
                .dispatch();
    }

    public interface MultiUploadCallback {
        void onProgress(int uploadedCount, int totalCount);

        void onSuccess(@NonNull List<String> imageUrls, @NonNull String panorama360Url);

        void onError(@NonNull String message);
    }
}
